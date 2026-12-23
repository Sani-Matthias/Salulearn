import { useState } from 'react'
import { Link } from 'react-router-dom'
import { PRO_PLANS, DEFAULT_PRO_PLAN, type ProPlanId } from '../data/pricing'

type Props = {
  loading: boolean
  onCheckout: (plan: ProPlanId) => void
  onClose: () => void
}

const PRO_FEATURES = [
  '❤️ Unendlich Herzen – lern ohne Pause',
  '⚡ +50 % XP bei jeder Lektion',
  '🖼️ Exklusiver Pro-Rahmen & Themes',
]

export default function ProCheckoutSheet({ loading, onCheckout, onClose }: Props) {
  const [plan, setPlan] = useState<ProPlanId>(DEFAULT_PRO_PLAN)
  const [consent, setConsent] = useState(false)
  const selected = PRO_PLANS.find(p => p.id === plan)!

  return (
    <div className="modal-overlay" onClick={e => e.target === e.currentTarget && !loading && onClose()}>
      <div className="modal-sheet" role="dialog" aria-modal="true" aria-labelledby="pro-sheet-title">
        <div className="modal-handle" />
        <div className="growth-modal-emoji">⭐</div>
        <div id="pro-sheet-title" className="growth-modal-title">SaluLearn Pro</div>

        <ul className="pro-feature-list">
          {PRO_FEATURES.map(f => <li key={f}>{f}</li>)}
        </ul>

        <div className="pro-plan-list" role="radiogroup" aria-label="Pro-Variante wählen">
          {PRO_PLANS.map(p => (
            <button
              key={p.id}
              type="button"
              role="radio"
              aria-checked={plan === p.id}
              className={`pro-plan${plan === p.id ? ' selected' : ''}`}
              onClick={() => setPlan(p.id)}
            >
              <span className="pro-plan-radio" />
              <span className="pro-plan-text">
                <span className="pro-plan-name">
                  {p.name}
                  {p.badge && <span className="pro-plan-badge">{p.badge}</span>}
                </span>
                <span className="pro-plan-desc">{p.description}</span>
              </span>
              <span className="pro-plan-price">
                <strong>{p.priceLabel}</strong>
                <span>{p.periodLabel}</span>
              </span>
            </button>
          ))}
        </div>

        <label className="pro-consent">
          <input type="checkbox" checked={consent} onChange={e => setConsent(e.target.checked)} />
          <span>
            Ich stimme ausdrücklich zu, dass SaluLearn Pro sofort beginnt, und weiß, dass ich damit mein
            Rücktrittsrecht verliere. Es gelten die <Link to="/agb" target="_blank">AGB</Link> und
            die <Link to="/datenschutz" target="_blank">Datenschutzerklärung</Link>.
          </span>
        </label>

        <div className="modal-actions">
          <button
            type="button"
            className="main-btn green"
            disabled={!consent || loading}
            onClick={() => onCheckout(plan)}
          >
            {loading ? 'Wird geladen…' : `Weiter zur Zahlung · ${selected.priceLabel}`}
          </button>
          <div className="pro-fineprint">
            {selected.recurring
              ? 'Verlängert sich automatisch, jederzeit im Profil kündbar.'
              : 'Einmalzahlung – endet automatisch nach 3 Monaten.'}
          </div>
          <button type="button" className="main-btn gray" disabled={loading} onClick={onClose}>
            Abbrechen
          </button>
        </div>
      </div>
    </div>
  )
}
