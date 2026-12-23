import type { VercelRequest, VercelResponse } from '@vercel/node'
import Stripe from 'stripe'
import { getAdminClient, getUserFromRequest, getOrigin } from './_lib/auth.js'

// Opens the Stripe customer portal (cancel subscription, change payment method, invoices).
// The Stripe customer id is read server-side from the user's profile — never from the request.
export default async function handler(req: VercelRequest, res: VercelResponse) {
  if (req.method !== 'POST') {
    res.status(405).json({ error: 'method_not_allowed' })
    return
  }

  const { STRIPE_SECRET_KEY } = process.env
  const admin = getAdminClient()
  if (!STRIPE_SECRET_KEY || !admin) {
    res.status(503).json({ error: 'Zahlung ist noch nicht eingerichtet.' })
    return
  }

  const user = await getUserFromRequest(admin, req.headers.authorization)
  if (!user) {
    res.status(401).json({ error: 'Bitte melde dich erneut an.' })
    return
  }

  const { data: profile } = await admin
    .from('profiles')
    .select('stripe_customer_id')
    .eq('id', user.id)
    .single()

  if (!profile?.stripe_customer_id) {
    res.status(404).json({ error: 'Kein Abo gefunden. Bei Fragen schreib uns gerne.' })
    return
  }

  try {
    const stripe = new Stripe(STRIPE_SECRET_KEY)
    const session = await stripe.billingPortal.sessions.create({
      customer: profile.stripe_customer_id,
      return_url: `${getOrigin(req.headers)}/profile`,
      locale: 'de',
    })
    res.status(200).json({ url: session.url })
  } catch (err) {
    console.error('create-portal-session failed:', err)
    res.status(500).json({ error: 'Kundenportal konnte nicht geöffnet werden.' })
  }
}
