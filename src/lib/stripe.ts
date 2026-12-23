import { loadStripe, type Stripe } from '@stripe/stripe-js'
import type { ProPlanId } from '../data/pricing'
import { supabase } from './supabase'

// Authorization header with the current Supabase access token — the API verifies it
// server-side and takes the user id from it (never from the request body).
export async function authHeaders(): Promise<Record<string, string>> {
  const { data } = (await supabase?.auth.getSession()) ?? { data: { session: null } }
  const token = data.session?.access_token
  return token ? { Authorization: `Bearer ${token}` } : {}
}

const publishableKey = import.meta.env.VITE_STRIPE_PUBLISHABLE_KEY

export const isStripeConfigured = () => !!publishableKey

let stripePromise: Promise<Stripe | null> | null = null

function getStripe(): Promise<Stripe | null> {
  if (!publishableKey) return Promise.resolve(null)
  if (!stripePromise) stripePromise = loadStripe(publishableKey)
  return stripePromise
}

export async function startProCheckout(plan: ProPlanId): Promise<{ error: string | null }> {
  if (!isStripeConfigured()) {
    return { error: 'Stripe ist noch nicht konfiguriert.' }
  }

  try {
    const res = await fetch('/api/create-checkout-session', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', ...(await authHeaders()) },
      body: JSON.stringify({ plan, consent: true }),
    })

    if (!res.ok) {
      const body = await res.json().catch(() => null)
      return { error: body?.error || 'Checkout konnte nicht gestartet werden.' }
    }

    const { url, id } = await res.json()
    if (url) {
      window.location.href = url
      return { error: null }
    }

    const stripe = await getStripe()
    if (!stripe) return { error: 'Stripe konnte nicht geladen werden.' }
    const { error } = await stripe.redirectToCheckout({ sessionId: id })
    return { error: error?.message || null }
  } catch {
    return { error: 'Checkout konnte nicht gestartet werden.' }
  }
}

// Opens the Stripe customer portal (cancel, payment method, invoices)
export async function openBillingPortal(): Promise<{ error: string | null }> {
  try {
    const res = await fetch('/api/create-portal-session', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', ...(await authHeaders()) },
    })
    const body = await res.json().catch(() => null)
    if (!res.ok || !body?.url) {
      return { error: body?.error || 'Kundenportal konnte nicht geöffnet werden.' }
    }
    window.location.href = body.url
    return { error: null }
  } catch {
    return { error: 'Kundenportal konnte nicht geöffnet werden.' }
  }
}

// DSGVO: deletes the logged-in user's account (server cancels Stripe subscriptions first)
export async function deleteAccount(): Promise<{ error: string | null }> {
  try {
    const res = await fetch('/api/delete-account', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', ...(await authHeaders()) },
      body: JSON.stringify({ confirm: 'LÖSCHEN' }),
    })
    if (!res.ok) {
      const body = await res.json().catch(() => null)
      return { error: body?.error || 'Konto konnte nicht gelöscht werden.' }
    }
    return { error: null }
  } catch {
    return { error: 'Konto konnte nicht gelöscht werden. Bitte prüfe deine Verbindung.' }
  }
}
