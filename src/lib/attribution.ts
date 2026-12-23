// First-touch attribution for ads, QR flyers and Fahrschul-links.
// Example: https://www.salulearn.com/?utm_source=instagram&utm_medium=paid&utm_campaign=launch_jan27
//          https://www.salulearn.com/?ref=fahrschule-huber
// The first values seen on this device are kept (later visits don't overwrite them) and
// written to the profile when the account is created. See docs/qr-links.md.

export type Attribution = {
  utm_source: string | null
  utm_medium: string | null
  utm_campaign: string | null
  ref_code: string | null
  landing_page: string | null
  captured_at: string
}

const KEY = 'salulearn_attribution_v1'

const clean = (v: string | null, max = 100) => {
  if (!v) return null
  const t = v.trim().toLowerCase().replace(/[^a-z0-9_\-.]/g, '').slice(0, max)
  return t || null
}

export function captureAttribution() {
  try {
    if (localStorage.getItem(KEY)) return // first touch wins
    const params = new URLSearchParams(window.location.search)
    const data: Attribution = {
      utm_source: clean(params.get('utm_source')),
      utm_medium: clean(params.get('utm_medium')),
      utm_campaign: clean(params.get('utm_campaign')),
      ref_code: clean(params.get('ref')),
      landing_page: window.location.pathname.slice(0, 200),
      captured_at: new Date().toISOString(),
    }
    // Only store visits that actually came from a tracked link
    if (!data.utm_source && !data.utm_medium && !data.utm_campaign && !data.ref_code) return
    // A ref link without utm_source counts as source "ref" (e.g. Fahrschul-QR)
    if (!data.utm_source && data.ref_code) data.utm_source = 'ref'
    localStorage.setItem(KEY, JSON.stringify(data))
  } catch {
    // storage unavailable (private mode) — ignore
  }
}

export function getAttribution(): Attribution | null {
  try {
    const raw = localStorage.getItem(KEY)
    return raw ? (JSON.parse(raw) as Attribution) : null
  } catch {
    return null
  }
}

// Short label for analytics events, e.g. "instagram" or "ref:fahrschule-huber"
export function attributionLabel(a: Attribution | null): string {
  if (!a) return 'direct'
  if (a.ref_code) return `ref:${a.ref_code}`
  return a.utm_source || 'direct'
}
