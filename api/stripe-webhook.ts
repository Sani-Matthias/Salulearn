import Stripe from 'stripe'
import { createClient } from '@supabase/supabase-js'
import { processStripeEvent } from './_lib/stripeEvents.js'

// Uses the Web API (Request/Response) function signature instead of the
// classic Node (req, res) one: Vercel's Node handler auto-parses the body
// before the handler runs, which corrupts the exact raw bytes Stripe signed
// and makes constructEvent() always fail. Request.text() gives the raw body.
export default async function handler(request: Request): Promise<Response> {
  if (request.method !== 'POST') {
    return new Response(JSON.stringify({ error: 'method_not_allowed' }), { status: 405 })
  }

  const { STRIPE_SECRET_KEY, STRIPE_WEBHOOK_SECRET, SUPABASE_URL, SUPABASE_SERVICE_ROLE_KEY } = process.env
  if (!STRIPE_SECRET_KEY || !STRIPE_WEBHOOK_SECRET || !SUPABASE_URL || !SUPABASE_SERVICE_ROLE_KEY) {
    return new Response(JSON.stringify({ error: 'stripe_not_configured' }), { status: 503 })
  }

  const stripe = new Stripe(STRIPE_SECRET_KEY)
  const rawBody = await request.text()
  const signature = request.headers.get('stripe-signature')

  let event: Stripe.Event
  try {
    event = stripe.webhooks.constructEvent(rawBody, signature ?? '', STRIPE_WEBHOOK_SECRET)
  } catch (err) {
    return new Response(
      JSON.stringify({ error: `invalid_signature: ${err instanceof Error ? err.message : 'unknown'}` }),
      { status: 400 }
    )
  }

  const supabase = createClient(SUPABASE_URL, SUPABASE_SERVICE_ROLE_KEY, {
    auth: { persistSession: false },
  })

  try {
    await processStripeEvent(event, {
      retrieveSubscription: id => stripe.subscriptions.retrieve(id),
      getProfile: async userId => {
        const { data } = await supabase.from('profiles').select('is_pro, pro_expires_at').eq('id', userId).single()
        return data
      },
      updateProfile: async (userId, updates) => {
        const { error } = await supabase.from('profiles').update(updates).eq('id', userId)
        if (error) throw new Error(`profile update failed for ${userId}: ${error.message}`)
      },
    })
  } catch (err) {
    // 500 → Stripe retries the event later instead of silently losing a Pro activation
    console.error('stripe-webhook: processing failed', event.type, event.id, err)
    return new Response(JSON.stringify({ error: 'processing_failed' }), { status: 500 })
  }

  return new Response(JSON.stringify({ received: true }), { status: 200 })
}
