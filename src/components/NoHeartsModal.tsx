import { HEART_REFILL_PRICE } from '../services/progressService'

type Props = {
  secondsUntilNextHeart: number | null
  coins: number
  onBuyRefill: () => void
  onGoPro: () => void
  onClose: () => void
}

function formatCountdown(totalSeconds: number) {
  const h = Math.floor(totalSeconds / 3600)
  const m = Math.floor((totalSeconds % 3600) / 60)
  const s = totalSeconds % 60
  const mm = String(m).padStart(2, '0')
  const ss = String(s).padStart(2, '0')
  return h > 0 ? `${h}:${mm}:${ss}` : `${mm}:${ss}`
}

export default function NoHeartsModal({ secondsUntilNextHeart, coins, onBuyRefill, onGoPro, onClose }: Props) {
  const canAfford = coins >= HEART_REFILL_PRICE

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-sheet" onClick={e => e.stopPropagation()} role="dialog" aria-modal="true" aria-labelledby="no-hearts-title">
        <div className="modal-handle" />
        <div className="growth-modal-emoji">💔</div>
        <div id="no-hearts-title" className="growth-modal-title">Leider keine Herzen mehr</div>

        <div className="no-hearts-timer">
          <div className="no-hearts-timer-label">Nächstes Herz in</div>
          <div className="no-hearts-timer-value">
            {secondsUntilNextHeart !== null ? formatCountdown(secondsUntilNextHeart) : '--:--'}
          </div>
        </div>

        <div className="modal-actions">
          <button type="button" className="main-btn blue" onClick={onGoPro}>
            ⭐ SaluLearn Pro – unendlich Herzen
          </button>
          <button type="button" className="main-btn red" disabled={!canAfford} onClick={onBuyRefill}>
            ❤️ Herzen auffüllen – {HEART_REFILL_PRICE} 🪙
          </button>
          <div className="no-hearts-balance">
            {canAfford
              ? <>Du hast <strong>{coins} 🪙</strong></>
              : <>Du hast nur <strong>{coins} 🪙</strong> – sammle Münzen im Training!</>}
          </div>
          <button type="button" className="main-btn gray" onClick={onClose}>
            Warten
          </button>
        </div>
      </div>
    </div>
  )
}
