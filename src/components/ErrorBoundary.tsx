import { Component, type ErrorInfo, type ReactNode } from 'react'
import { reportError } from '../lib/errorReporting'

type State = { hasError: boolean }

// Catches render crashes, reports them and shows a friendly screen instead of a blank page.
export default class ErrorBoundary extends Component<{ children: ReactNode }, State> {
  state: State = { hasError: false }

  static getDerivedStateFromError(): State {
    return { hasError: true }
  }

  componentDidCatch(error: Error, info: ErrorInfo) {
    // After a new deploy, an old tab may try to load JS chunks that no longer exist.
    // Reload once to get the new version instead of showing an error.
    if (/dynamically imported module|Importing a module script failed|Failed to fetch dynamically/i.test(error.message)) {
      const key = 'salulearn_chunk_reload'
      if (!sessionStorage.getItem(key)) {
        sessionStorage.setItem(key, '1')
        window.location.reload()
        return
      }
    }
    const withStack = new Error(error.message)
    withStack.stack = `${error.stack ?? ''}\n\nComponent stack:${info.componentStack ?? ''}`
    reportError(withStack, 'react')
  }

  render() {
    if (!this.state.hasError) return this.props.children
    return (
      <div style={{ minHeight: '100vh', display: 'grid', placeItems: 'center', padding: 24, textAlign: 'center' }}>
        <div style={{ maxWidth: 360 }}>
          <div style={{ fontSize: 56, marginBottom: 12 }}>🩹</div>
          <div style={{ fontSize: 22, fontWeight: 900, marginBottom: 8 }}>Ups, da ist etwas schiefgelaufen</div>
          <div style={{ fontSize: 15, color: '#777', marginBottom: 20 }}>
            Wir wurden automatisch benachrichtigt. Dein Fortschritt ist gespeichert.
          </div>
          <button className="main-btn red" style={{ width: '100%' }} onClick={() => window.location.assign('/')}>
            Neu laden
          </button>
        </div>
      </div>
    )
  }
}
