import type Stripe from 'stripe'

// Event handling for api/stripe-webhook.ts, separated from HTTP/signature handling so it can be
// tested with fake dependencies.
//
// API version note: the webhook endpoint sends events in a newer API format (e.g.
// 2026-03-25.dahlia) than the pinned SDK (stripe 17.x / 2025-02-24.acacia). In newer versions:
//   - Subscription.current_period_end moved to subscription.items.data[].current_period_end
//   - Invoice.subscription moved to invoice.parent.subscription_details.subscription
// So we never trust the shape of event.data.object for those fields: subscriptions are re-loaded
// via the API (SDK version), and all period/ID lookups accept both shapes.

export type ProfileUpdate = Record<string, unknown>

export type WebhookDeps = {
  retrieveSubscription: (id: string) => Promise<unknown>
  getProfile: (userId: string) => Promise<{ is_pro?: boolean | null; pro_expires_at?: string | null } | null>
  updateProfile: (userId: string, updates: ProfileUpdate) => Promise<void>
}

type LooseSubscription = {
  id?: string
  status?: string
  metadata?: Record<string, string> | null
  current_period_end?: number | null
  items?: { data?: Array<{ current_period_end?: number | null }> }
}

type LooseInvoice = {
  subscription?: string | { id?: string } | null
  parent?: {
    subscription_details?: { subscription?: string | { id?: string } | null } | null
  } | null
}

const idOf = (v: string | { id?: string } | null | undefined): string | null =>
  typeof v === 'string' ? v : v?.id ?? null

// Period end of a subscription in either API shape; null if neither is a usable timestamp
export function periodEndIso(sub: LooseSubscription): string | null {
  const candidates = [sub.current_period_end, sub.items?.data?.[0]?.current_period_end]
  for (const c of candidates) {
    if (typeof c === 'number' && Number.isFinite(c) && c > 0) return new Date(c * 1000).toISOString()
  }
  return null
}

// invoice.parent.subscription_details.subscription (new) with fallback invoice.subscription (old)
export function invoiceSubscriptionId(invoice: LooseInvoice): string | null {
  return idOf(invoice.parent?.subscription_details?.subscription) ?? idOf(invoice.subscription)
}

const isActive = (status?: string) => status === 'active' || status === 'trialing'

// is_pro + pro_expires_at from a subscription; pro_expires_at is left out (not overwritten)
// when no valid period end is available, instead of writing new Date(NaN).
function subscriptionUpdates(sub: LooseSubscription): ProfileUpdate {
  const updates: ProfileUpdate = { is_pro: isActive(sub.status) }
  const end = periodEndIso(sub)
  if (end) updates.pro_expires_at = end
  else console.warn('stripe-webhook: no current_period_end on subscription', sub.id)
  return updates
}

export async function processStripeEvent(event: Stripe.Event, deps: WebhookDeps): Promise<void> {
  switch (event.type) {
    case 'checkout.session.completed': {
      const session = event.data.object as Stripe.Checkout.Session
      const userId = session.client_reference_id || session.metadata?.supabase_user_id
      if (!userId) return
      const customerId = idOf(session.customer as string | { id?: string } | null)

      // 3-Monats-Pass: one-time payment, no subscription — Pro until now (or the current
      // expiry, if still active) + 3 months, then it simply runs out.
      if (session.mode === 'payment') {
        if (session.payment_status !== 'paid') return
        const current = await deps.getProfile(userId)
        const currentEnd = current?.is_pro && current.pro_expires_at ? new Date(current.pro_expires_at) : null
        const base = currentEnd && !Number.isNaN(currentEnd.getTime()) && currentEnd > new Date() ? currentEnd : new Date()
        const expires = new Date(base)
        expires.setMonth(expires.getMonth() + 3)
        await deps.updateProfile(userId, {
          is_pro: true,
          pro_expires_at: expires.toISOString(),
          ...(customerId ? { stripe_customer_id: customerId } : {}),
        })
        return
      }

      const subscriptionId = idOf(session.subscription as string | { id?: string } | null)
      const updates: ProfileUpdate = {
        is_pro: true,
        stripe_customer_id: customerId,
        stripe_subscription_id: subscriptionId,
      }
      if (subscriptionId) {
        const sub = (await deps.retrieveSubscription(subscriptionId)) as LooseSubscription
        const end = periodEndIso(sub)
        if (end) updates.pro_expires_at = end
      }
      await deps.updateProfile(userId, updates)
      return
    }

    case 'customer.subscription.updated': {
      // Re-load instead of trusting the event payload's (possibly newer) shape
      const eventSub = event.data.object as LooseSubscription
      if (!eventSub.id) return
      const sub = (await deps.retrieveSubscription(eventSub.id)) as LooseSubscription
      const userId = sub.metadata?.supabase_user_id ?? eventSub.metadata?.supabase_user_id
      if (!userId) return
      await deps.updateProfile(userId, subscriptionUpdates(sub))
      return
    }

    case 'invoice.paid': {
      const subscriptionId = invoiceSubscriptionId(event.data.object as LooseInvoice)
      if (!subscriptionId) return
      const sub = (await deps.retrieveSubscription(subscriptionId)) as LooseSubscription
      const userId = sub.metadata?.supabase_user_id
      if (!userId) return
      await deps.updateProfile(userId, subscriptionUpdates(sub))
      return
    }

    case 'customer.subscription.deleted': {
      const sub = event.data.object as LooseSubscription
      const userId = sub.metadata?.supabase_user_id
      if (!userId) return
      await deps.updateProfile(userId, { is_pro: false, stripe_subscription_id: null })
      return
    }

    default:
      return
  }
}
