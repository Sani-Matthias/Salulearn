import { useState, useEffect, useRef, lazy, Suspense } from 'react'
import { Routes, Route, useLocation, useNavigate } from 'react-router-dom'
import { Analytics } from '@vercel/analytics/react'
import { SpeedInsights } from '@vercel/speed-insights/react'
import { AuthProvider, useAuth } from './contexts/AuthContext'
import type { ProgressState } from './services/progressService'
import {
  getDefaultProgress,
  loadLocalProgress,
  saveLocalProgress,
  calculateStreak,
  saveCloudProgress,
  syncProgress,
  completeLesson,
  addTrainingXp,
  applyHeartRegen,
  secondsUntilNextHeart,
  purchaseItem,
  equipItem,
  loseHeart,
  buyHeartRefill,
  clearLocalProgress,
  MAX_HEARTS,
  HEART_REFILL_PRICE,
} from './services/progressService'
import { addLeagueXp } from './services/leagueService'
import type { ShopItem } from './data/shopCatalog'
import AvatarFrame from './components/AvatarFrame'
import AuthModal from './components/AuthModal'
import OnboardingModal from './components/OnboardingModal'
import CategorySwitcher from './components/CategorySwitcher'
import PushPermissionModal from './components/PushPermissionModal'
import InstallPromptModal from './components/InstallPromptModal'
import NoHeartsModal from './components/NoHeartsModal'
import { useInstallPrompt } from './hooks/useDeviceInfo'
import { decideGrowthModal, markInstallDismissed, type GrowthModalKind } from './lib/growthPrompts'

const HomePage = lazy(() => import('./pages/HomePage'))
const LessonPage = lazy(() => import('./pages/LessonPage'))
const TrainingPage = lazy(() => import('./pages/TrainingPage'))
const ProfilePage = lazy(() => import('./pages/ProfilePage'))
const LeaderboardPage = lazy(() => import('./pages/LeaderboardPage'))
const ShopPage = lazy(() => import('./pages/ShopPage'))
const BlogPage = lazy(() => import('./pages/BlogPage'))
const ComingSoonPage = lazy(() => import('./pages/ComingSoonPage'))
const ImpressumPage = lazy(() => import('./pages/LegalPage').then(m => ({ default: m.ImpressumPage })))
const DatenschutzPage = lazy(() => import('./pages/LegalPage').then(m => ({ default: m.DatenschutzPage })))
const AgbPage = lazy(() => import('./pages/LegalPage').then(m => ({ default: m.AgbPage })))

// Cold visitors (ads, QR flyers) may try the first lesson without an account; their local
// progress is merged into the account after signup (syncProgress).
const GUEST_LESSON_ID = 'l1'

const FULLSCREEN_PREFIXES = ['/lesson/', '/training', '/blog', '/impressum', '/datenschutz', '/agb']

const getLocalToday = () => {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

type Tab = 'home' | 'training' | 'leaderboard' | 'shop' | 'profile'

function AppContent() {
  const { user, profile, isOnlineMode, loading: authLoading } = useAuth()
  const [progress, setProgress] = useState<ProgressState>(getDefaultProgress())
  const [showAuth, setShowAuth] = useState(false)
  const [onboarding, setOnboarding] = useState<'register' | 'complete' | null>(null)
  const [growthModal, setGrowthModal] = useState<GrowthModalKind | null>(null)
  const [synced, setSynced] = useState(false)
  const [heartCountdown, setHeartCountdown] = useState<number | null>(null)
  const [showNoHearts, setShowNoHearts] = useState(false)
  const [toast, setToast] = useState<string | null>(null)
  const progressRef = useRef(progress)
  progressRef.current = progress
  const location = useLocation()
  const navigate = useNavigate()
  const { isInstallable, promptInstall } = useInstallPrompt()

  const isLessonPage = FULLSCREEN_PREFIXES.some(p => location.pathname.startsWith(p))

  const activeTab: Tab =
    location.pathname.startsWith('/leaderboard') ? 'leaderboard' :
    location.pathname.startsWith('/training')    ? 'training'    :
    location.pathname.startsWith('/shop')        ? 'shop'        :
    location.pathname.startsWith('/profile')     ? 'profile'     :
    'home'

  const isPro = !!profile?.is_pro && (!profile.pro_expires_at || new Date(profile.pro_expires_at) > new Date())

  // Load local progress on mount
  useEffect(() => {
    const local = loadLocalProgress()
    if (local) {
      const { streak, isNewDay } = calculateStreak(local.lastActive, local.streak)
      const withStreak = { ...local, streak, lastActive: isNewDay ? getLocalToday() : local.lastActive }
      const updated = applyHeartRegen(withStreak)
      setProgress(updated)
      if (isNewDay) saveLocalProgress(updated)
    }
  }, [])

  // Heart regeneration tick: +1 heart per hour, updates countdown display every second
  useEffect(() => {
    const id = setInterval(() => {
      setProgress(prev => applyHeartRegen(prev))
      setHeartCountdown(secs => (secs !== null && secs > 0 ? secs - 1 : secs))
    }, 1000)
    return () => clearInterval(id)
  }, [])

  // Recalculate countdown whenever hearts or regen timestamp changes
  useEffect(() => {
    setHeartCountdown(secondsUntilNextHeart(progress))
  }, [progress.hearts, progress.lastHeartRegenAt])

  // Sync with cloud on login
  useEffect(() => {
    if (!user || !isOnlineMode || synced) return
    const doSync = async () => {
      const merged = await syncProgress(user.id, progress)
      const { streak, isNewDay } = calculateStreak(merged.lastActive, merged.streak)
      const updated = { ...merged, streak, lastActive: isNewDay ? getLocalToday() : merged.lastActive }
      setProgress(updated)
      if (isNewDay) {
        await saveCloudProgress(user.id, updated)
        saveLocalProgress(updated)
      }
      setSynced(true)
    }
    doSync()
  }, [user, isOnlineMode, synced, progress])

  useEffect(() => {
    if (!user) setSynced(false)
  }, [user])

  // Close the "no hearts" sheet automatically once a heart is back
  useEffect(() => {
    if (showNoHearts && progress.hearts > 0) setShowNoHearts(false)
  }, [showNoHearts, progress.hearts])

  useEffect(() => {
    if (!toast) return
    const id = setTimeout(() => setToast(null), 3000)
    return () => clearTimeout(id)
  }, [toast])

  // Apply equipped theme as a data attribute so CSS can override accent colors
  useEffect(() => {
    document.documentElement.setAttribute('data-theme', progress.equippedTheme ?? '')
  }, [progress.equippedTheme])

  // Force the short onboarding flow for logged-in users with an incomplete
  // profile (e.g. signed up via Google, which skips the full onboarding wizard)
  useEffect(() => {
    if (user && profile && !profile.onboarding_completed) {
      setOnboarding('complete')
    }
  }, [user, profile])

  // After each completed lesson, decide whether to show the push-permission ask or an
  // install prompt — never both in the same session (see decideGrowthModal for the flow).
  useEffect(() => {
    if (!user || !profile || onboarding || showAuth || growthModal) return
    const decision = decideGrowthModal(progress.completedLessons.length, profile, isInstallable)
    if (decision) setGrowthModal(decision)
  }, [progress.completedLessons.length, user, profile, onboarding, showAuth, growthModal, isInstallable])

  // Lessons and training require an account — bounce unauthenticated direct
  // navigation (deep links, back button) back home and open the account flow
  useEffect(() => {
    if (authLoading) return
    const isGuestLesson = location.pathname === `/lesson/${GUEST_LESSON_ID}`
    const needsAuth = (location.pathname.startsWith('/lesson/') && !isGuestLesson) || location.pathname.startsWith('/training')
    if (needsAuth && !user) {
      navigate('/', { replace: true })
      setOnboarding('register')
    }
  }, [location.pathname, user, authLoading, navigate])

  const requireAuth = (fn: () => void) => {
    if (!user) { setOnboarding('register'); return }
    fn()
  }

  const handleCompleteLesson = (lessonId: string, xpReward: number) => {
    // Guest finished the trial lesson → ask them to create an account to keep the progress
    if (!user) setTimeout(() => setOnboarding('register'), 400)
    setProgress(prev => {
      const next = completeLesson(prev, lessonId, xpReward, isPro)
      if (user && isOnlineMode) {
        saveCloudProgress(user.id, next)
        addLeagueXp(user.id, xpReward)
      }
      return next
    })
  }

  // Called on every wrong answer — the heart is saved immediately (local + cloud),
  // so leaving the lesson early can't bring it back.
  const handleHeartLost = () => {
    if (isPro) return
    const next = loseHeart(progressRef.current)
    progressRef.current = next
    setProgress(next)
    if (user && isOnlineMode) saveCloudProgress(user.id, next)
    if (next.hearts <= 0) setShowNoHearts(true)
  }

  const handleBuyRefill = () => {
    const prev = progressRef.current
    const next = buyHeartRefill(prev)
    if (next === prev) {
      setToast(prev.hearts >= MAX_HEARTS ? 'Deine Herzen sind schon voll!' : `Du brauchst ${HEART_REFILL_PRICE} 🪙`)
      return
    }
    progressRef.current = next
    setProgress(next)
    if (user && isOnlineMode) saveCloudProgress(user.id, next)
    setShowNoHearts(false)
    setToast('❤️ Herzen aufgefüllt!')
  }

  const closeNoHearts = () => {
    setShowNoHearts(false)
    // Inside a lesson without hearts there's nothing left to do — go back home
    if (location.pathname.startsWith('/lesson/') && progressRef.current.hearts <= 0) navigate('/')
  }

  const handleStartLesson = (lessonId: string) => {
    const start = () => {
      const p = progressRef.current
      // Repeating an already completed lesson costs no hearts, so it's always allowed
      if (isPro || p.hearts > 0 || p.completedLessons.includes(lessonId)) {
        navigate(`/lesson/${lessonId}`)
      } else {
        setShowNoHearts(true)
      }
    }
    if (!user && lessonId === GUEST_LESSON_ID) start()
    else requireAuth(start)
  }

  const handleLogout = () => {
    // Wipe the previous user's progress from this device, so it can't be
    // merged into the next account that logs in here.
    clearLocalProgress()
    setProgress(getDefaultProgress())
    setSynced(false)
    setShowNoHearts(false)
  }

  const handleTrainingXp = (xp: number) => {
    setProgress(prev => {
      const next = addTrainingXp(prev, xp, isPro)
      if (user && isOnlineMode) {
        saveCloudProgress(user.id, next)
        addLeagueXp(user.id, xp)
      }
      return next
    })
  }

  const handlePurchase = (item: ShopItem) => {
    setProgress(prev => {
      const next = purchaseItem(prev, item)
      if (user && isOnlineMode) saveCloudProgress(user.id, next)
      return next
    })
  }

  const handleEquip = (type: 'frame' | 'theme', itemId: string | null) => {
    setProgress(prev => {
      const owned = itemId ? prev.inventory.includes(itemId) || (itemId === 'frame_pro' && isPro) : true
      const next = equipItem(prev, type, itemId, owned)
      if (user && isOnlineMode) saveCloudProgress(user.id, next)
      return next
    })
  }

  const navTo = (tab: Tab) => {
    if (tab === 'home') navigate('/')
    else if (tab === 'training') requireAuth(() => navigate('/training'))
    else if (tab === 'leaderboard') navigate('/leaderboard')
    else if (tab === 'shop') navigate('/shop')
    else navigate('/profile')
  }

  const displayName = profile?.display_name || user?.email?.split('@')[0] || null
  const avatarUrl = profile?.avatar_url || null
  const avatarLetter = (displayName || 'U')[0].toUpperCase()

  const pageFallback = (
    <div style={{ minHeight: 220, display: 'grid', placeItems: 'center', color: '#777', fontWeight: 700 }}>
      Lädt…
    </div>
  )

  return (
    <div className="app-root">
      {/* Top bar – hidden during lessons */}
      {!isLessonPage && (
        <div className="top-bar">
          <img src="/logo.png" alt="SaluLearn" className="logo-mark" width={36} height={36} fetchPriority="high" />

          {activeTab === 'home' && <CategorySwitcher />}

          <div className="stat-pill streak">
            <span className={`stat-icon${progress.streak > 0 ? ' fire' : ''}`}>🔥</span>
            <span>{progress.streak}</span>
          </div>
          <div
            className="stat-pill hearts"
            title={!isPro && heartCountdown !== null ? `Nächstes Herz in ${Math.floor(heartCountdown / 60)}:${String(heartCountdown % 60).padStart(2, '0')}` : undefined}
          >
            <span className="stat-icon">❤️</span>
            {isPro ? (
              <span>∞</span>
            ) : (
              <>
                <span>{progress.hearts}{progress.hearts < MAX_HEARTS ? `/${MAX_HEARTS}` : ''}</span>
                {heartCountdown !== null && (
                  <span className="heart-regen-timer">
                    {Math.floor(heartCountdown / 60)}:{String(heartCountdown % 60).padStart(2, '0')}
                  </span>
                )}
              </>
            )}
          </div>
          <div className="stat-pill coins">
            <span className="stat-icon">🪙</span>
            <span>{progress.coins}</span>
          </div>

          <div className="top-bar-spacer" />

          {user ? (
            <button className="top-bar-account" onClick={() => navigate('/profile')} aria-label="Profil">
              <AvatarFrame frameId={progress.equippedFrame} size="sm">
                <div className="top-bar-avatar">
                  {avatarUrl ? <img src={avatarUrl} alt={displayName || ''} width={30} height={30} /> : avatarLetter}
                </div>
              </AvatarFrame>
              {displayName && <span className="top-bar-account-name">{displayName}</span>}
            </button>
          ) : (
            <button className="top-bar-login" onClick={() => setShowAuth(true)}>
              Einloggen
            </button>
          )}
        </div>
      )}

      {/* Page content */}
      <Suspense fallback={pageFallback}>
        <Routes>
          <Route path="/" element={<HomePage progress={progress} isGuest={!user && !authLoading} onStartLesson={handleStartLesson} />} />
          <Route path="/notfall" element={<ComingSoonPage category="notfall" />} />
          <Route path="/szenarios" element={<ComingSoonPage category="szenarios" />} />
          <Route path="/spezielles" element={<ComingSoonPage category="spezielles" />} />
          <Route path="/lesson/:lessonId" element={user || location.pathname === `/lesson/${GUEST_LESSON_ID}` ? <LessonPage progress={progress} isPro={isPro} onComplete={handleCompleteLesson} onHeartLost={handleHeartLost} onExit={() => navigate('/')} /> : null} />
          <Route path="/training" element={user ? <TrainingPage progress={progress} onXpEarned={handleTrainingXp} onExit={() => navigate('/')} /> : null} />
          <Route path="/leaderboard" element={<LeaderboardPage progress={progress} />} />
          <Route path="/shop" element={<ShopPage progress={progress} isPro={isPro} onShowAuth={() => setShowAuth(true)} onPurchase={handlePurchase} onEquip={handleEquip} />} />
          <Route path="/profile" element={<ProfilePage progress={progress} isPro={isPro} onShowAuth={() => setShowAuth(true)} onLogout={handleLogout} />} />
          <Route path="/blog" element={<BlogPage />} />
          <Route path="/impressum" element={<ImpressumPage />} />
          <Route path="/datenschutz" element={<DatenschutzPage />} />
          <Route path="/agb" element={<AgbPage />} />
        </Routes>
      </Suspense>

      {/* Bottom nav – hidden during lessons */}
      {!isLessonPage && (
        <nav className="bottom-nav">
          <button className={`nav-btn${activeTab === 'home' ? ' active' : ''}`} onClick={() => navTo('home')}>
            <span className="nav-icon">🏠</span>
            <span className="nav-label">Lernen</span>
          </button>
          <button className={`nav-btn${activeTab === 'training' ? ' active' : ''}`} onClick={() => navTo('training')}>
            <span className="nav-icon">🎯</span>
            <span className="nav-label">Training</span>
          </button>
          <button className={`nav-btn${activeTab === 'leaderboard' ? ' active' : ''}`} onClick={() => navTo('leaderboard')}>
            <span className="nav-icon">🏆</span>
            <span className="nav-label">Rangliste</span>
          </button>
          <button className={`nav-btn${activeTab === 'shop' ? ' active' : ''}`} onClick={() => navTo('shop')}>
            <span className="nav-icon">🛒</span>
            <span className="nav-label">Shop</span>
          </button>
          <button className={`nav-btn${activeTab === 'profile' ? ' active' : ''}`} onClick={() => navTo('profile')}>
            <span className="nav-icon">👤</span>
            <span className="nav-label">Profil</span>
          </button>
        </nav>
      )}

      {showNoHearts && !isPro && (
        <NoHeartsModal
          secondsUntilNextHeart={heartCountdown}
          coins={progress.coins}
          onBuyRefill={handleBuyRefill}
          onGoPro={() => { setShowNoHearts(false); navigate('/shop?pro=1') }}
          onClose={closeNoHearts}
        />
      )}
      {toast && <div className="app-toast" role="status">{toast}</div>}

      {showAuth && (
        <AuthModal
          onClose={() => setShowAuth(false)}
          onRegister={() => { setShowAuth(false); setOnboarding('register') }}
        />
      )}
      {onboarding && (
        <OnboardingModal
          mode={onboarding}
          onClose={onboarding === 'register' ? () => setOnboarding(null) : undefined}
          onDone={() => setOnboarding(null)}
        />
      )}
      {growthModal === 'push' && (
        <PushPermissionModal
          lessonCount={progress.completedLessons.length}
          onDone={() => setGrowthModal(null)}
        />
      )}
      {(growthModal === 'install-android' || growthModal === 'install-ios') && (
        <InstallPromptModal
          variant={growthModal === 'install-android' ? 'android' : 'ios'}
          onInstall={growthModal === 'install-android' ? () => {
            promptInstall().finally(() => {
              markInstallDismissed()
              setGrowthModal(null)
            })
          } : undefined}
          onDismiss={() => {
            markInstallDismissed()
            setGrowthModal(null)
          }}
        />
      )}
    </div>
  )
}

export default function App() {
  return (
    <AuthProvider>
      <AppContent />
      <Analytics />
      <SpeedInsights />
    </AuthProvider>
  )
}
