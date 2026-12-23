import { createContext, useContext, useEffect, useState, useCallback, type ReactNode } from 'react'
import { supabase, isSupabaseConfigured, type Profile, type ExperienceLevel, type LearningPath } from '../lib/supabase'
import { initOneSignal, loginOneSignalUser, logoutOneSignalUser } from '../lib/onesignal'
import { getAttribution, attributionLabel, type Attribution } from '../lib/attribution'
import { track } from '@vercel/analytics'
import type { User, Session } from '@supabase/supabase-js'

type AuthContextType = {
  user: User | null
  profile: Profile | null
  session: Session | null
  loading: boolean
  isOnlineMode: boolean
  signUp: (
    email: string,
    password: string,
    displayName: string,
    experienceLevel: ExperienceLevel,
    learningPath: LearningPath,
    signupSource?: string | null,
  ) => Promise<{ error: string | null }>
  signIn: (email: string, password: string) => Promise<{ error: string | null }>
  signInWithGoogle: () => Promise<{ error: string | null }>
  signOut: () => Promise<void>
  resetPassword: (email: string) => Promise<{ error: string | null }>
  updateProfile: (updates: Partial<Profile>) => Promise<{ error: string | null }>
  updatePassword: (newPassword: string) => Promise<{ error: string | null }>
  refreshProfile: () => Promise<void>
  resendConfirmationEmail: (email: string) => Promise<{ error: string | null }>
}

const AuthContext = createContext<AuthContextType | undefined>(undefined)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null)
  const [profile, setProfile] = useState<Profile | null>(null)
  const [session, setSession] = useState<Session | null>(null)
  const [loading, setLoading] = useState(true)
  const isOnlineMode = isSupabaseConfigured()

  // Fetch user profile from database
  const fetchProfile = useCallback(async (userId: string) => {
    if (!supabase) return null

    const { data, error } = await supabase
      .from('profiles')
      .select('*')
      .eq('id', userId)
      .single()

    if (error) {
      console.error('Error fetching profile:', error)
      return null
    }

    return data as Profile
  }, [])

  // Create profile for new user
  const createProfile = useCallback(async (user: User, displayName?: string) => {
    if (!supabase) return null

    // experience_level / learning_path are only present in user_metadata when the
    // account was created through the full onboarding wizard (email/password signup).
    // OAuth signups (e.g. Google) skip that wizard, so onboarding_completed stays
    // false and the app prompts a shorter completion flow after first login.
    const metaExperience = user.user_metadata?.experience_level as ExperienceLevel | undefined
    const metaPath = user.user_metadata?.learning_path as LearningPath | undefined
    const metaSource = user.user_metadata?.signup_source as string | undefined

    const newProfile = {
      id: user.id,
      email: user.email || '',
      display_name: displayName || user.user_metadata?.full_name || user.email?.split('@')[0] || 'User',
      avatar_url: user.user_metadata?.avatar_url || null,
      experience_level: metaExperience || 'none',
      learning_path: metaPath || 'standard',
      onboarding_completed: !!(metaExperience && metaPath),
      signup_source: metaSource || null,
    }

    const { data, error } = await supabase
      .from('profiles')
      .upsert(newProfile)
      .select()
      .single()

    if (error) {
      console.error('Error creating profile:', error)
      return null
    }

    return data as Profile
  }, [])

  // Attribution (UTM / QR ref): written once to NEW profiles, no matter whether the profile
  // was created by the DB trigger (handle_new_user) or by createProfile above. Prefers what was
  // stored at signup in user_metadata (works if the confirmation mail is opened on another
  // device), else this device. Best effort: if the utm_* columns don't exist yet, nothing breaks.
  const applyAttributionIfNew = useCallback(async (user: User, profile: Profile): Promise<Profile> => {
    if (!supabase) return profile
    if (profile.utm_source || profile.ref_code) return profile
    const ageMs = Date.now() - new Date(profile.created_at).getTime()
    if (!(ageMs >= 0 && ageMs < 24 * 3600 * 1000)) return profile // only brand-new accounts

    const doneKey = `salulearn_signup_tracked_${user.id}`
    const attribution = (user.user_metadata?.attribution as Attribution | null | undefined) ?? getAttribution()

    if (attribution) {
      const { data, error } = await supabase
        .from('profiles')
        .update({
          utm_source: attribution.utm_source,
          utm_medium: attribution.utm_medium,
          utm_campaign: attribution.utm_campaign,
          ref_code: attribution.ref_code,
          landing_page: attribution.landing_page,
        })
        .eq('id', user.id)
        .select()
        .single()
      if (error) console.warn('Saving attribution failed:', error.message)
      else if (data) profile = data as Profile
    }

    try {
      if (!localStorage.getItem(doneKey)) {
        localStorage.setItem(doneKey, '1')
        track('signup', {
          source: attributionLabel(attribution),
          campaign: attribution?.utm_campaign ?? null,
          method: user.app_metadata?.provider ?? 'email',
        })
      }
    } catch {
      // ignore storage errors
    }
    return profile
  }, [])

  // Load the OneSignal Web SDK once, regardless of auth state (needed before we can
  // link/unlink the External ID below or request push permission later on).
  useEffect(() => {
    initOneSignal()
  }, [])

  // Initialize auth state
  useEffect(() => {
    if (!supabase) {
      setLoading(false)
      return
    }

    // Listen for auth changes.
    // IMPORTANT: this callback must stay synchronous. supabase-js holds an auth lock
    // while it runs, and awaiting other Supabase calls in here (like fetchProfile)
    // can deadlock — that's what made signOut() hang "sometimes". The profile is
    // loaded in a separate task via setTimeout instead.
    let latestUserId: string | null = null
    const { data: { subscription } } = supabase.auth.onAuthStateChange((event, session) => {
      const nextUser = session?.user ?? null
      latestUserId = nextUser?.id ?? null
      setSession(session)
      setUser(nextUser)

      if (!nextUser) {
        setProfile(null)
        logoutOneSignalUser().catch(() => {})
        setLoading(false)
        return
      }

      // Token refreshes don't change the user — no need to refetch the profile
      if (event === 'TOKEN_REFRESHED') return

      setLoading(true)
      setTimeout(async () => {
        let userProfile = await fetchProfile(nextUser.id)
        if (!userProfile && (event === 'SIGNED_IN' || event === 'INITIAL_SESSION')) {
          userProfile = await createProfile(nextUser)
        }
        if (userProfile) userProfile = await applyAttributionIfNew(nextUser, userProfile)
        // Ignore stale results if the user logged out/switched in the meantime
        if (latestUserId !== nextUser.id) return
        setProfile(userProfile)
        loginOneSignalUser(nextUser.id)
        setLoading(false)
      }, 0)
    })

    return () => subscription.unsubscribe()
  }, [fetchProfile, createProfile, applyAttributionIfNew])

  // Sign up with email and password
  const signUp = async (
    email: string,
    password: string,
    displayName: string,
    experienceLevel: ExperienceLevel,
    learningPath: LearningPath,
    signupSource?: string | null,
  ) => {
    if (!supabase) {
      return { error: 'Supabase nicht konfiguriert. Bitte .env Datei pruefen.' }
    }

    const { error } = await supabase.auth.signUp({
      email,
      password,
      options: {
        data: {
          full_name: displayName,
          experience_level: experienceLevel,
          learning_path: learningPath,
          signup_source: signupSource || null,
          attribution: getAttribution(),
        },
      },
    })

    if (error) {
      return { error: translateError(error.message) }
    }

    return { error: null }
  }

  // Sign in with email and password
  const signIn = async (email: string, password: string) => {
    if (!supabase) {
      return { error: 'Supabase nicht konfiguriert. Bitte .env Datei pruefen.' }
    }

    const { error } = await supabase.auth.signInWithPassword({
      email,
      password,
    })

    if (error) {
      return { error: translateError(error.message) }
    }

    return { error: null }
  }

  // Sign in with Google
  const signInWithGoogle = async () => {
    if (!supabase) {
      return { error: 'Supabase nicht konfiguriert. Bitte .env Datei pruefen.' }
    }
    console.log("Attempting Google Sign in")
    const { error } = await supabase.auth.signInWithOAuth({
      provider: 'google'
    })

    if (error) {
      console.error("Google Sign in Error:", error)
      return { error: translateError(error.message) }
    }

    return { error: null }
  }

  // Sign out
  const signOut = async () => {
    if (!supabase) return
    try {
      // scope 'local' ends the session on this device without depending on a
      // network round-trip, so logout also works offline or with an expired token.
      const { error } = await supabase.auth.signOut({ scope: 'local' })
      if (error) console.error('signOut failed:', error)
    } catch (err) {
      console.error('signOut failed:', err)
    } finally {
      // Always clear local state, even if the call above failed —
      // the user clicked logout and expects the UI to reflect that regardless.
      setUser(null)
      setProfile(null)
      setSession(null)
      logoutOneSignalUser().catch(() => {})
    }
  }

  // Reset password
  const resetPassword = async (email: string) => {
    if (!supabase) {
      return { error: 'Supabase nicht konfiguriert. Bitte .env Datei pruefen.' }
    }

    const { error } = await supabase.auth.resetPasswordForEmail(email, {
      redirectTo: `${window.location.origin}/reset-password`,
    })

    if (error) {
      return { error: translateError(error.message) }
    }

    return { error: null }
  }
  
  // Resend confirmation email
  const resendConfirmationEmail = async (email: string) => {
    if (!supabase) {
      return { error: 'Supabase nicht konfiguriert. Bitte .env Datei pruefen.' };
    }

    const { error } = await supabase.auth.resend({
      type: 'signup',
      email: email,
    });

    if (error) {
      return { error: translateError(error.message) };
    }

    return { error: null };
  };

  // Update profile
  const updateProfile = async (updates: Partial<Profile>) => {
    if (!supabase || !user) {
      return { error: 'Nicht angemeldet.' }
    }

    try {
      const { error } = await supabase
        .from('profiles')
        .update({ ...updates, updated_at: new Date().toISOString() })
        .eq('id', user.id)

      if (error) {
        return { error: translateError(error.message) }
      }

      // Refresh profile
      const updatedProfile = await fetchProfile(user.id)
      setProfile(updatedProfile)

      return { error: null }
    } catch (err) {
      console.error('updateProfile failed:', err)
      return { error: err instanceof Error ? err.message : 'Netzwerkfehler beim Speichern.' }
    }
  }

  // Update password
  const updatePassword = async (newPassword: string) => {
    if (!supabase) {
      return { error: 'Supabase nicht konfiguriert.' }
    }

    const { error } = await supabase.auth.updateUser({
      password: newPassword,
    })

    if (error) {
      return { error: translateError(error.message) }
    }

    return { error: null }
  }

  // Refresh profile data
  const refreshProfile = async () => {
    if (user) {
      const updatedProfile = await fetchProfile(user.id)
      setProfile(updatedProfile)
    }
  }

  const value = {
    user,
    profile,
    session,
    loading,
    isOnlineMode,
    signUp,
    signIn,
    signInWithGoogle,
    signOut,
    resetPassword,
    updateProfile,
    updatePassword,
    refreshProfile,
    resendConfirmationEmail,
  }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider')
  }
  return context
}

// Translate common Supabase errors to German
function translateError(message: string): string {
  const translations: Record<string, string> = {
    'Invalid login credentials': 'Ungueltige Anmeldedaten. Bitte ueberpruefen.',
    'Email not confirmed': 'E-Mail noch nicht bestaetigt. Bitte pruefe dein Postfach.',
    'User already registered': 'Diese E-Mail ist bereits registriert.',
    'Password should be at least 6 characters': 'Passwort muss mindestens 6 Zeichen haben.',
    'Unable to validate email address: invalid format': 'Ungueltige E-Mail-Adresse.',
    'Email rate limit exceeded': 'Zu viele Anfragen. Bitte warte einen Moment.',
  }

  return translations[message] || message
}
