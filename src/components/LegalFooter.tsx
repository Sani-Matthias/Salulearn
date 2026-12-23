import { Link } from 'react-router-dom'

export default function LegalFooter() {
  return (
    <footer className="legal-footer">
      <Link to="/impressum">Impressum</Link>
      <span>·</span>
      <Link to="/datenschutz">Datenschutz</Link>
      <span>·</span>
      <Link to="/agb">AGB</Link>
    </footer>
  )
}
