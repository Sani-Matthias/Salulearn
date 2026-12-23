import React from 'react'
import ReactDOM from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'
import App from './App'
import './styles.css'
import { captureAttribution } from './lib/attribution'
import { initErrorReporting } from './lib/errorReporting'
import ErrorBoundary from './components/ErrorBoundary'

// Must run before the router strips/changes the URL
captureAttribution()
initErrorReporting()

ReactDOM.createRoot(document.getElementById('app') as HTMLElement).render(
  <React.StrictMode>
    <ErrorBoundary>
      <BrowserRouter>
        <App />
      </BrowserRouter>
    </ErrorBoundary>
  </React.StrictMode>,
)
