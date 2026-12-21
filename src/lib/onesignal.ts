import OneSignal from 'react-onesignal'

const appId = import.meta.env.VITE_ONESIGNAL_APP_ID as string | undefined

export const isOneSignalConfigured = () => !!appId

let initPromise: Promise<void> | null = null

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
    }).catch(err => {
      console.error('OneSignal init failed:', err)
    })
  }
  return initPromise
}

// Triggers the native browser permission dialog — only call this from an explicit user action
// (the "Ja, erinnere mich" button), never automatically.
export async function requestPushPermission(): Promise<boolean> {
  if (!appId) return false
  await initOneSignal()
  if (!OneSignal.Notifications.isPushSupported()) return false
  await OneSignal.Notifications.requestPermission()
  return OneSignal.Notifications.permission
}

// Links the OneSignal subscriber to our Supabase user id (External ID) so we can segment
// ("inaktiv seit 3 Tagen" etc.) from the OneSignal dashboard/API later.
export async function loginOneSignalUser(userId: string): Promise<void> {
  if (!appId) return
  await initOneSignal()
  await OneSignal.login(userId)
}

export async function logoutOneSignalUser(): Promise<void> {
  if (!appId) return
  await initOneSignal()
  await OneSignal.logout()
}
