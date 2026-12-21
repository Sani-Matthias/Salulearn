type Props = {
  variant: 'android' | 'ios'
  onInstall?: () => void
  onDismiss: () => void
}

export default function InstallPromptModal({ variant, onInstall, onDismiss }: Props) {
  return (
    <div className="modal-overlay" onClick={e => e.target === e.currentTarget && onDismiss()}>
      <div className="modal-sheet">
        <div className="modal-handle" />
        <div className="growth-modal-emoji">📲</div>
        <div className="growth-modal-title">Hol dir SaluLearn auf deinen Homescreen</div>

        {variant === 'android' ? (
          <>
            <div className="growth-modal-text">
              Ein Tap und die App ist installiert — schneller Start, auch offline nutzbar.
            </div>
            <div className="modal-actions">
              <button type="button" className="main-btn red" onClick={onInstall}>Installieren</button>
              <button type="button" className="main-btn gray" onClick={onDismiss}>Nicht jetzt</button>
            </div>
          </>
        ) : (
          <>
            <div className="growth-modal-text">
              So geht's in ein paar Sekunden:
            </div>
            <div className="install-steps">
              <div className="install-step">
                <span className="install-step-num">1</span>
                <span className="install-step-text">Tippe unten auf <span className="install-step-icon">⬆️</span> „Teilen"</span>
              </div>
              <div className="install-step">
                <span className="install-step-num">2</span>
                <span className="install-step-text">Wähle „Zum Home-Bildschirm"</span>
              </div>
            </div>
            <div className="modal-actions">
              <button type="button" className="main-btn red" onClick={onDismiss}>Alles klar</button>
            </div>
          </>
        )}
      </div>
    </div>
  )
}
