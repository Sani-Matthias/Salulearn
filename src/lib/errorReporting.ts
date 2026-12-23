import { supabase } from './supabase'

// Sends uncaught errors to the Supabase table `client_errors` (see supabase/client_errors.sql),
// so problems during ad traffic show up. Deliberately small: rate-limited, deduplicated,
// never throws, never reports its own failures.

const MAX_PER_SESSION = 20
const APP_VERSION = import.meta.env.VITE_VERCEL_GIT_COMMIT_SHA?.slice(0, 7) ?? 'dev'

let sent = 0
const seen = new Set<string>()

// Noise from browser extensions, ad blockers or cancelled requests
const IGNORE = [
  /ResizeObserver loop/i,
  /^Script error\.?$/i,
  /chrome-extension:|moz-extension:|safari-extension:/i,
  /Load failed$/i,
  /AbortError/i,
]

export function reportError(err: unknown, source: 'error' | 'unhandledrejection' | 'react' | 'manual' = 'manual') {
  try {
    if (!supabase || sent >= MAX_PER_SESSION) return
    const e = err instanceof Error ? err : new Error(typeof err === 'string' ? err : JSON.stringify(err))
    const message = (e.message || String(err)).slice(0, 1000)
    const stack = e.stack?.slice(0, 4000) ?? null
    if (IGNORE.some(r => r.test(message) || (stack && r.test(stack)))) return

    const key = `${message}|${stack?.split('\n')[1] ?? ''}`
    if (seen.has(key)) return
    seen.add(key)
    sent++

    const client = supabase
    void client.auth.getSession().then(({ data }) =>
      client.from('client_errors').insert({
        user_id: data.session?.user.id ?? null,
        message,
        stack,
        source,
        page: window.location.pathname.slice(0, 200),
        user_agent: navigator.userAgent.slice(0, 300),
        app_version: APP_VERSION,
      })
    ).then(() => undefined, () => undefined)
  } catch {
    // never let error reporting cause errors
  }
}

export function initErrorReporting() {
  if (import.meta.env.DEV) return
  window.addEventListener('error', ev => {
    reportError(ev.error ?? ev.message, 'error')
  })
  window.addEventListener('unhandledrejection', ev => {
    reportError(ev.reason, 'unhandledrejection')
  })
}
