import OneSignal from 'react-onesignal'

const appId = import.meta.env.VITE_ONESIGNAL_APP_ID as string | undefined

export const isOneSignalConfigured = () => !!appId

let initPromise: Promise<void> | null = null
let initOk = false

// The OneSignal SDK queues calls until init succeeded. If init fails (e.g. on a domain that
// isn't configured in OneSignal, like Vercel preview URLs) or never finishes, those calls
// never resolve — so every await on the SDK is wrapped in a timeout.
function withTimeout<T>(promise: Promise<T>, ms: number, fallback: T): Promise<T> {
  return new Promise(resolve => {
    const timer = setTimeout(() => resolve(fallback), ms)
    promise.then(
      value => { clearTimeout(timer); resolve(value) },
      err => { clearTimeout(timer); console.error('OneSignal call failed:', err); resolve(fallback) },
    )
  })
}

const browserPermissionGranted = () =>
  typeof Notification !== 'undefined' && Notification.permission === 'granted'

// Registers OneSignal's own service worker at /onesignal/ (its own scope), separate from the
// app's PWA service worker at "/" (vite-plugin-pwa) — see public/onesignal/OneSignalSDKWorker.js.
// autoPrompt stays off everywhere: we only ever call requestPushPermission() from our own
// "Streak schützen?" screen, never OneSignal's default slidedown/native prompt on page load.
export function initOneSignal(): Promise<void> {
  if (!appId) {
    return Promise.resolve()
  }
  if (!initPromise) {
    initPromise = OneSignal.init({
      appId,
      serviceWorkerPath: 'onesignal/OneSignalSDKWorker.js',
      serviceWorkerParam: { scope: '/onesignal/' },
      allowLocalhostAsSecureOrigin: import.meta.env.DEV,
      promptOptions: { slidedown: { prompts: [{ type: 'push', autoPrompt: false } as never] } },
    }).then(() => {
      initOk = true
    }).catch(err => {
      console.error('OneSignal init failed:', err)
    })
  }
  return initPromise
}

// Triggers the native browser permission dialog — only call this from an explicit user action
// (the "Ja, erinnere mich" button), never automatically.
// 'unavailable' = OneSignal couldn't start (or no push support) — not the user's decision,
// so callers shouldn't store it as a refusal.
export type PushResult = 'granted' | 'denied' | 'unavailable'

export async function requestPushPermission(): Promise<PushResult> {
  if (!appId) return 'unavailable'
  await withTimeout(initOneSignal(), 8000, undefined)
  if (!initOk) return 'unavailable'
  try {
    if (!OneSignal.Notifications.isPushSupported()) return 'unavailable'
  } catch {
    return 'unavailable'
  }
  // Give the user time to answer the native dialog, but never wait forever
  await withTimeout(OneSignal.Notifications.requestPermission(), 60000, undefined)
  let granted = browserPermissionGranted()
  try {
    granted = OneSignal.Notifications.permission || granted
  } catch {
    // keep browser value
  }
  return granted ? 'granted' : 'denied'
}

// Links the OneSignal subscriber to our Supabase user id (External ID) so we can segment
// ("inaktiv seit 3 Tagen" etc.) from the OneSignal dashboard/API later.
export async function loginOneSignalUser(userId: string): Promise<void> {
  if (!appId) return
  await withTimeout(initOneSignal(), 8000, undefined)
  if (!initOk) return
  await withTimeout(OneSignal.login(userId), 8000, undefined)
}

export async function logoutOneSignalUser(): Promise<void> {
  if (!appId) return
  await withTimeout(initOneSignal(), 8000, undefined)
  if (!initOk) return
  await withTimeout(OneSignal.logout(), 8000, undefined)
}
