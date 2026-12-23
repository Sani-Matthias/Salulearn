import type { Profile } from './supabase'
import { isIOS, isStandalone } from '../hooks/useDeviceInfo'

const INSTALL_DISMISSED_KEY = 'salulearn_install_dismissed_at'
const INSTALL_COOLDOWN_DAYS = 7

export function markInstallDismissed() {
  localStorage.setItem(INSTALL_DISMISSED_KEY, String(Date.now()))
}

function isInstallDismissedRecently(): boolean {
  const raw = localStorage.getItem(INSTALL_DISMISSED_KEY)
  if (!raw) return false
  const dismissedAt = Number(raw)
  if (Number.isNaN(dismissedAt)) return false
  const days = (Date.now() - dismissedAt) / (1000 * 60 * 60 * 24)
  return days < INSTALL_COOLDOWN_DAYS
}

export type GrowthModalKind = 'push' | 'install-android' | 'install-ios'

// Decides which (if any) growth modal to show after a lesson completes. Called from a single
// effect in App.tsx so the two features never stack in the same session — see the plan for the
// full flow: iOS-not-installed gets the install hint instead of the push ask (push can't work
// there yet); everyone else gets the push ask first, the Android/Desktop install banner only
// once the push question is already settled for that session.
export function decideGrowthModal(
  lessonCount: number,
  profile: Profile | null,
  isInstallable: boolean,
): GrowthModalKind | null {
  if (lessonCount < 1) return null

  const ios = isIOS()
  const standalone = isStandalone()

  if (ios && !standalone) {
    if (lessonCount === 1 && !isInstallDismissedRecently()) return 'install-ios'
    return null
  }

  const pushStatus = profile?.push_permission_status ?? 'unasked'
  const lastPromptedAt = profile?.push_prompt_lesson_count ?? 0
  const pushEligible = pushStatus === 'unasked' || (pushStatus === 'later' && lessonCount - lastPromptedAt >= 3)

  if (pushEligible) return 'push'

  if (!ios && lessonCount >= 2 && isInstallable && !standalone && !isInstallDismissedRecently()) {
    return 'install-android'
  }

  return null
}
