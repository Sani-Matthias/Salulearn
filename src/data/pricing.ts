// Single source of truth for Pro prices shown in the app (Shop, AGB, checkout).
// The amounts actually charged come from the Stripe prices configured via env vars
// (STRIPE_PRICE_ID_PRO_MONTHLY / _YEARLY / _PASS_3M) — keep both in sync!

export type ProPlanId = 'monthly' | 'yearly' | 'pass3m'

export type ProPlan = {
  id: ProPlanId
  name: string
  priceLabel: string   // shown big
  periodLabel: string  // shown next to the price
  description: string
  badge?: string
  recurring: boolean
}

export const PRO_PLANS: ProPlan[] = [
  {
    id: 'yearly',
    name: 'Jahresabo',
    priceLabel: '29,99 €',
    periodLabel: '/ Jahr',
    description: 'Nur 2,50 € pro Monat – jährlich kündbar',
    badge: '−50 %',
    recurring: true,
  },
  {
    id: 'monthly',
    name: 'Monatsabo',
    priceLabel: '4,99 €',
    periodLabel: '/ Monat',
    description: 'Monatlich kündbar',
    recurring: true,
  },
  {
    id: 'pass3m',
    name: '3-Monats-Pass',
    priceLabel: '9,99 €',
    periodLabel: 'einmalig',
    description: 'Perfekt für den Führerschein – kein Abo, endet automatisch',
    recurring: false,
  },
]

export const PRO_PRICE_LABEL = '4,99 € / Monat'
export const DEFAULT_PRO_PLAN: ProPlanId = 'yearly'
