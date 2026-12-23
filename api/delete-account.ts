import type { VercelRequest, VercelResponse } from '@vercel/node'
import Stripe from 'stripe'
import { getAdminClient, getUserFromRequest } from './_lib/auth.js'

// DSGVO Art. 17: deletes the logged-in user's account and data.
// Order: cancel Stripe subscriptions → delete app data → delete push user → delete auth user.
// Invoices/payments stay at Stripe (tax law, § 132 BAO), which the privacy policy states.
export default async function handler(req: VercelRequest, res: VercelResponse) {
  if (req.method !== 'POST') {
    res.status(405).json({ error: 'method_not_allowed' })
    return
  }

  const admin = getAdminClient()
  if (!admin) {
    res.status(503).json({ error: 'Server ist nicht konfiguriert.' })
    return
  }

  const user = await getUserFromRequest(admin, req.headers.authorization)
  if (!user) {
    res.status(401).json({ error: 'Bitte melde dich erneut an.' })
    return
  }

  // Extra safety: the client must send the confirmation word
  if ((req.body ?? {}).confirm !== 'LÖSCHEN') {
    res.status(400).json({ error: 'Bitte bestätige das Löschen.' })
    return
  }

  const userId = user.id

  // 1. Cancel Stripe subscriptions immediately, so nobody is charged after deleting
  const { data: profile } = await admin
    .from('profiles')
    .select('stripe_customer_id, stripe_subscription_id')
    .eq('id', userId)
    .single()

  const { STRIPE_SECRET_KEY } = process.env
  if (STRIPE_SECRET_KEY && (profile?.stripe_customer_id || profile?.stripe_subscription_id)) {
    const stripe = new Stripe(STRIPE_SECRET_KEY)
    try {
      const ids = new Set<string>()
      if (profile.stripe_subscription_id) ids.add(profile.stripe_subscription_id)
      if (profile.stripe_customer_id) {
        const subs = await stripe.subscriptions.list({ customer: profile.stripe_customer_id, status: 'all', limit: 100 })
        subs.data
          .filter(s => !['canceled', 'incomplete_expired'].includes(s.status))
          .forEach(s => ids.add(s.id))
      }
      for (const id of ids) {
        const sub = await stripe.subscriptions.retrieve(id)
        if (!['canceled', 'incomplete_expired'].includes(sub.status)) await stripe.subscriptions.cancel(id)
      }
    } catch (err) {
      // Don't delete the account if we couldn't stop the billing — the user would keep paying
      console.error('delete-account: cancelling Stripe subscription failed', userId, err)
      res.status(502).json({ error: 'Dein Abo konnte nicht gekündigt werden. Bitte versuche es später nochmal oder schreib uns.' })
      return
    }
  }

  // 2. App data (most tables also cascade from auth.users, but delete explicitly to be sure)
  const tables: Array<{ table: string; column: string }> = [
    { table: 'achievements', column: 'user_id' },
    { table: 'user_progress', column: 'user_id' },
    { table: 'profiles', column: 'id' },
  ]
  for (const { table, column } of tables) {
    const { error } = await admin.from(table).delete().eq(column, userId)
    // 42P01 = table doesn't exist in this project — fine
    if (error && error.code !== '42P01') console.error(`delete-account: deleting ${table} failed`, userId, error)
  }

  // Avatar files (bucket "avatars", folder = user id)
  try {
    const { data: files } = await admin.storage.from('avatars').list(userId)
    if (files?.length) await admin.storage.from('avatars').remove(files.map(f => `${userId}/${f.name}`))
  } catch (err) {
    console.error('delete-account: deleting avatar failed', userId, err)
  }

  // 3. Push subscriber at OneSignal (optional: needs ONESIGNAL_REST_API_KEY)
  const { ONESIGNAL_REST_API_KEY } = process.env
  const oneSignalAppId = process.env.ONESIGNAL_APP_ID || process.env.VITE_ONESIGNAL_APP_ID
  if (ONESIGNAL_REST_API_KEY && oneSignalAppId) {
    try {
      await fetch(`https://api.onesignal.com/apps/${oneSignalAppId}/users/by/external_id/${encodeURIComponent(userId)}`, {
        method: 'DELETE',
        headers: { Authorization: `Key ${ONESIGNAL_REST_API_KEY}` },
      })
    } catch (err) {
      console.error('delete-account: deleting OneSignal user failed', userId, err)
    }
  }

  // 4. The login itself
  const { error: authError } = await admin.auth.admin.deleteUser(userId)
  if (authError) {
    console.error('delete-account: deleting auth user failed', userId, authError)
    res.status(500).json({ error: 'Konto konnte nicht vollständig gelöscht werden. Bitte schreib uns.' })
    return
  }

  res.status(200).json({ deleted: true })
}
