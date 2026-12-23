import { useState, useEffect, useRef, useCallback } from 'react'

// ERC 2025: 100–120 compressions/min, 30:2
const TARGET_BPM = 110
const MIN_BPM = 100
const MAX_BPM = 120
const COMPRESSIONS_PER_CYCLE = 30
const CYCLES = 2
const BREATH_PAUSE_SECONDS = 4
const GAUGE_MIN = 60
const GAUGE_MAX = 160

type Phase = 'intro' | 'countdown' | 'compressions' | 'breaths' | 'result'

type Props = {
  onXpEarned: (xp: number) => void
  onExit: () => void
}

function xpFor(inRangePct: number) {
  if (inRangePct >= 80) return 10
  if (inRangePct >= 50) return 5
  return 2
}

export default function CprTrainer({ onXpEarned, onExit }: Props) {
  const [phase, setPhase] = useState<Phase>('intro')
  const [countdown, setCountdown] = useState(3)
  const [cycle, setCycle] = useState(1)
  const [count, setCount] = useState(0)
  const [liveBpm, setLiveBpm] = useState<number | null>(null)
  const [breathLeft, setBreathLeft] = useState(BREATH_PAUSE_SECONDS)
  const [metronomeOn, setMetronomeOn] = useState(true)
  const [soundOn, setSoundOn] = useState(true)
  const [beat, setBeat] = useState(0)
  const [pressed, setPressed] = useState(false)
  const [result, setResult] = useState<{ avg: number; pct: number; xp: number } | null>(null)

  const lastTapRef = useRef<number | null>(null)
  const recentRef = useRef<number[]>([])   // last intervals (ms) for live BPM
  const allBpmsRef = useRef<number[]>([])  // every valid tap rate, for the result
  const audioRef = useRef<AudioContext | null>(null)

  const getAudio = () => {
    if (!audioRef.current) {
      const Ctx = window.AudioContext || (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext
      if (Ctx) audioRef.current = new Ctx()
    }
    if (audioRef.current?.state === 'suspended') audioRef.current.resume()
    return audioRef.current
  }

  const beep = useCallback((freq = 880, durationMs = 60) => {
    if (!soundOn) return
    const ctx = audioRef.current
    if (!ctx) return
    const osc = ctx.createOscillator()
    const gain = ctx.createGain()
    osc.frequency.value = freq
    gain.gain.setValueAtTime(0.15, ctx.currentTime)
    gain.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + durationMs / 1000)
    osc.connect(gain).connect(ctx.destination)
    osc.start()
    osc.stop(ctx.currentTime + durationMs / 1000)
  }, [soundOn])

  useEffect(() => () => { audioRef.current?.close() }, [])

  // Countdown 3-2-1
  useEffect(() => {
    if (phase !== 'countdown') return
    if (countdown <= 0) {
      setPhase('compressions')
      return
    }
    beep(660, 120)
    const id = setTimeout(() => setCountdown(c => c - 1), 1000)
    return () => clearTimeout(id)
  }, [phase, countdown, beep])

  // Metronome
  useEffect(() => {
    if (phase !== 'compressions' || !metronomeOn) return
    const id = setInterval(() => {
      setBeat(b => b + 1)
      beep()
    }, 60000 / TARGET_BPM)
    return () => clearInterval(id)
  }, [phase, metronomeOn, beep])

  // Rescue breaths pause
  useEffect(() => {
    if (phase !== 'breaths') return
    if (breathLeft <= 0) {
      setCycle(c => c + 1)
      setCount(0)
      lastTapRef.current = null
      recentRef.current = []
      setLiveBpm(null)
      setPhase('compressions')
      return
    }
    const id = setTimeout(() => setBreathLeft(b => b - 1), 1000)
    return () => clearTimeout(id)
  }, [phase, breathLeft])

  const finish = useCallback(() => {
    const bpms = allBpmsRef.current
    const avg = bpms.length ? Math.round(bpms.reduce((a, b) => a + b, 0) / bpms.length) : 0
    const inRange = bpms.filter(b => b >= MIN_BPM && b <= MAX_BPM).length
    const pct = bpms.length ? Math.round((inRange / bpms.length) * 100) : 0
    const xp = xpFor(pct)
    setResult({ avg, pct, xp })
    onXpEarned(xp)
    setPhase('result')
  }, [onXpEarned])

  const handleCompression = useCallback(() => {
    if (phase !== 'compressions') return
    const now = performance.now()
    const last = lastTapRef.current
    lastTapRef.current = now

    if (last !== null) {
      const interval = now - last
      // Ignore double taps and long pauses
      if (interval >= 250 && interval <= 2000) {
        recentRef.current = [...recentRef.current, interval].slice(-4)
        const avgInterval = recentRef.current.reduce((a, b) => a + b, 0) / recentRef.current.length
        setLiveBpm(Math.round(60000 / avgInterval))
        allBpmsRef.current.push(60000 / interval)
      }
    }

    if (navigator.vibrate) navigator.vibrate(25)
    setPressed(true)
    setTimeout(() => setPressed(false), 90)

    const nextCount = count + 1
    setCount(nextCount)
    if (nextCount >= COMPRESSIONS_PER_CYCLE) {
      if (cycle >= CYCLES) {
        finish()
      } else {
        setBreathLeft(BREATH_PAUSE_SECONDS)
        setPhase('breaths')
      }
    }
  }, [phase, count, cycle, finish])

  // Keyboard support: space / enter = compression
  useEffect(() => {
    if (phase !== 'compressions') return
    const onKey = (e: KeyboardEvent) => {
      if ((e.code === 'Space' || e.code === 'Enter') && !e.repeat) {
        e.preventDefault()
        handleCompression()
      }
    }
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [phase, handleCompression])

  const start = () => {
    getAudio() // must be created inside a user gesture (iOS)
    setCycle(1)
    setCount(0)
    setLiveBpm(null)
    setResult(null)
    lastTapRef.current = null
    recentRef.current = []
    allBpmsRef.current = []
    setCountdown(3)
    setPhase('countdown')
  }

  const feedback =
    liveBpm === null ? { text: 'Drück im Takt!', color: 'var(--text-muted)' } :
    liveBpm < MIN_BPM ? { text: 'Schneller! ⬆️', color: 'var(--warning-dark)' } :
    liveBpm > MAX_BPM ? { text: 'Langsamer! ⬇️', color: 'var(--primary)' } :
    { text: 'Perfekter Takt! ✅', color: 'var(--success)' }

  const topbar = (
    <div className="lesson-topbar">
      <button className="lesson-exit-btn" onClick={onExit} aria-label="Zurück">✕</button>
      <div style={{ flex: 1, textAlign: 'center', fontWeight: 800, fontSize: 18 }}>🫀 Herzdruckmassage</div>
      <div style={{ width: 40 }} />
    </div>
  )

  // ── INTRO ──
  if (phase === 'intro') {
    return (
      <div className="lesson-page">
        {topbar}
        <div className="cpr-body">
          <div style={{ fontSize: 64, textAlign: 'center' }}>🫀</div>
          <div className="intro-title" style={{ textAlign: 'center' }}>Drück im richtigen Takt</div>
          <div className="cpr-info-list">
            <div>⏱️ <strong>100–120</strong> Kompressionen pro Minute</div>
            <div>📏 Drucktiefe in echt: <strong>5–6 cm</strong></div>
            <div>🔁 <strong>30</strong> Kompressionen, dann <strong>2</strong> Beatmungen</div>
            <div>👆 Tippe auf den großen Knopf (oder drück die Leertaste)</div>
          </div>
          <label className="cpr-toggle">
            <input type="checkbox" checked={metronomeOn} onChange={e => setMetronomeOn(e.target.checked)} />
            Metronom anzeigen
          </label>
          <label className="cpr-toggle">
            <input type="checkbox" checked={soundOn} onChange={e => setSoundOn(e.target.checked)} />
            Ton an
          </label>
          <button className="main-btn red" style={{ width: '100%', marginTop: 'auto' }} onClick={start}>
            Starten 💪
          </button>
        </div>
      </div>
    )
  }

  // ── RESULT ──
  if (phase === 'result' && result) {
    const good = result.pct >= 80
    return (
      <div className="lesson-page">
        <div className="complete-screen" style={{ paddingTop: 32 }}>
          <div className="complete-trophy">{good ? '🏆' : result.pct >= 50 ? '👍' : '💪'}</div>
          <div className="complete-title">{good ? 'Super Rhythmus!' : result.pct >= 50 ? 'Gut gemacht!' : 'Übe weiter!'}</div>
          <div style={{ fontSize: 15, color: '#777', marginBottom: 24 }}>
            {CYCLES} × {COMPRESSIONS_PER_CYCLE} Kompressionen geschafft
          </div>
          <div className="complete-stats">
            <div className="complete-stat">
              <div className="complete-stat-icon">💓</div>
              <div className="complete-stat-val">{result.avg}</div>
              <div className="complete-stat-lbl">Ø pro Min.</div>
            </div>
            <div className="complete-stat">
              <div className="complete-stat-icon">🎯</div>
              <div className="complete-stat-val">{result.pct}%</div>
              <div className="complete-stat-lbl">im Zielbereich</div>
            </div>
            <div className="complete-stat">
              <div className="complete-stat-icon">⭐</div>
              <div className="complete-stat-val">+{result.xp}</div>
              <div className="complete-stat-lbl">XP verdient</div>
            </div>
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 12, width: '100%', marginTop: 8 }}>
            <button className="main-btn green" style={{ width: '100%' }} onClick={start}>Nochmal 🔄</button>
            <button className="main-btn blue" style={{ width: '100%' }} onClick={onExit}>Zurück</button>
          </div>
        </div>
      </div>
    )
  }

  // ── COUNTDOWN / COMPRESSIONS / BREATHS ──
  const clampedBpm = liveBpm === null ? null : Math.min(GAUGE_MAX, Math.max(GAUGE_MIN, liveBpm))
  const toPct = (v: number) => ((v - GAUGE_MIN) / (GAUGE_MAX - GAUGE_MIN)) * 100

  return (
    <div className="lesson-page">
      {topbar}
      <div className="cpr-body">
        <div className="cpr-status">
          <span>Zyklus {cycle}/{CYCLES}</span>
          <span><strong>{count}</strong>/{COMPRESSIONS_PER_CYCLE}</span>
        </div>

        <div className="cpr-gauge" aria-hidden="true">
          <div className="cpr-gauge-zone" style={{ left: `${toPct(MIN_BPM)}%`, width: `${toPct(MAX_BPM) - toPct(MIN_BPM)}%` }} />
          {clampedBpm !== null && <div className="cpr-gauge-needle" style={{ left: `${toPct(clampedBpm)}%` }} />}
          <span className="cpr-gauge-lbl" style={{ left: 0 }}>{GAUGE_MIN}</span>
          <span className="cpr-gauge-lbl" style={{ left: `${toPct(MIN_BPM)}%` }}>{MIN_BPM}</span>
          <span className="cpr-gauge-lbl" style={{ left: `${toPct(MAX_BPM)}%` }}>{MAX_BPM}</span>
          <span className="cpr-gauge-lbl" style={{ left: '100%' }}>{GAUGE_MAX}</span>
        </div>

        <div className="cpr-bpm">
          <div className="cpr-bpm-value">{liveBpm ?? '–'}</div>
          <div className="cpr-bpm-unit">pro Minute</div>
          <div className="cpr-feedback" style={{ color: feedback.color }}>
            {phase === 'compressions' ? feedback.text : '\u00A0'}
          </div>
        </div>

        <div className="cpr-pad-wrap">
          {phase === 'compressions' && metronomeOn && <div key={beat} className="cpr-pulse" />}
          {phase === 'countdown' && <div className="cpr-overlay-num">{countdown}</div>}
          {phase === 'breaths' && (
            <div className="cpr-overlay-text">
              🌬️ 2× beatmen
              <div style={{ fontSize: 40, marginTop: 6 }}>{breathLeft}</div>
            </div>
          )}
          <button
            type="button"
            className={`cpr-pad${pressed ? ' pressed' : ''}`}
            disabled={phase !== 'compressions'}
            onPointerDown={e => { e.preventDefault(); handleCompression() }}
            aria-label="Kompression"
          >
            🫀
          </button>
        </div>
      </div>
    </div>
  )
}
