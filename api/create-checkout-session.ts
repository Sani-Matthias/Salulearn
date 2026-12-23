import type { VercelRequest, VercelResponse } from '@vercel/node'
import Stripe from 'stripe'
import { getAdminClient, getUserFromRequest, getOrigin } from './_lib/auth.js'

type Plan = 'monthly' | 'yearly' | 'pass3m'

export default async function handler(req: VercelRequest, res: VercelResponse) {
  if (req.method !== 'POST') {
    res.status(405).json({ error: 'method_not_allowed' })
    return
  }

  const {
    STRIPE_SECRET_KEY,
    STRIPE_PRICE_ID_PRO, // legacy name = monthly
    STRIPE_PRICE_ID_PRO_MONTHLY,
    STRIPE_PRICE_ID_PRO_YEARLY,
    STRIPE_PRICE_ID_PRO_PASS_3M,
  } = process.env
  const priceIds: Record<Plan, string | undefined> = {
    monthly: STRIPE_PRICE_ID_PRO_MONTHLY || STRIPE_PRICE_ID_PRO,
    yearly: STRIPE_PRICE_ID_PRO_YEARLY,
    pass3m: STRIPE_PRICE_ID_PRO_PASS_3M,
  }

  const admin = getAdminClient()
  if (!STRIPE_SECRET_KEY || !admin) {
    res.status(503).json({ error: 'Zahlung ist noch nicht eingerichtet.' })
    return
  }

  // The user comes from the verified Supabase token, never from the request body
  const user = await getUserFromRequest(admin, req.headers.authorization)
  if (!user) {
    res.status(401).json({ error: 'Bitte melde dich erneut an.' })
    return
  }

  const { plan = 'monthly', consent } = (req.body ?? {}) as { plan?: Plan; consent?: boolean }
  if (!['monthly', 'yearly', 'pass3m'].includes(plan)) {
    res.status(400).json({ error: 'Unbekannte Pro-Variante.' })
    return
  }
  const price = priceIds[plan]
  if (!price) {
    res.status(503).json({ error: 'Diese Pro-Variante ist noch nicht verfügbar.' })
    return
  }
  // FAGG § 18: explicit consent to immediate start + loss of withdrawal right
  if (consent !== true) {
    res.status(400).json({ error: 'Bitte bestätige zuerst die Zustimmung.' })
    return
  }

  const { data: profile } = await admin
    .from('profiles')
    .select('stripe_customer_id')
    .eq('id', user.id)
    .single()

  const origin = getOrigin(req.headers)
  const stripe = new Stripe(STRIPE_SECRET_KEY)
  const consentAt = new Date().toISOString()
  const metadata = { supabase_user_id: user.id, plan, fagg_consent_at: consentAt }
  const isSubscription = plan !== 'pass3m'

  try {
    const session = await stripe.checkout.sessions.create({
      mode: isSubscription ? 'subscription' : 'payment',
      line_items: [{ price, quantity: 1 }],
      client_reference_id: user.id,
      ...(profile?.stripe_customer_id
        ? { customer: profile.stripe_customer_id }
        : { customer_email: user.email || undefined }),
      // One-time passes also get a Stripe customer, so invoices show up in the customer portal
      ...(!isSubscription && !profile?.stripe_customer_id ? { customer_creation: 'always' as const } : {}),
      metadata,
      ...(isSubscription
        ? { subscription_data: { metadata } }
        : { payment_intent_data: { metadata } }),
      // Codes like FAHRSCHULE-XY are created in the Stripe dashboard (see docs/rabattcodes.md)
      allow_promotion_codes: true,
      locale: 'de',
      custom_text: {
        submit: {
          message: 'Du hast zugestimmt, dass SaluLearn Pro sofort beginnt, und weißt, dass du damit dein Rücktrittsrecht verlierst (§ 18 FAGG).',
        },
      },
      success_url: `${origin}/shop?checkout=success`,
      cancel_url: `${origin}/shop?checkout=cancelled`,
    })

    res.status(200).json({ id: session.id, url: session.url })
  } catch (err) {
    console.error('create-checkout-session failed:', err)
    res.status(500).json({ error: 'Checkout konnte nicht gestartet werden.' })
  }
}
