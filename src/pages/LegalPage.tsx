import { useEffect, type ReactNode } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { PRO_PLANS } from '../data/pricing'
import LegalFooter from '../components/LegalFooter'

// ─────────────────────────────────────────────────────────────
// TODO (Matt): Diese Angaben ausfüllen. Alles, was hier "TODO" enthält,
// wird auf den Seiten gelb markiert, damit nichts vergessen wird.
// Hinweis: Die Texte sind eine solide Vorlage, aber keine Rechtsberatung –
// vor dem Start bitte kurz prüfen lassen (z. B. WKO-Gründerservice).
// ─────────────────────────────────────────────────────────────
const OWNER = {
  name: 'TODO: Vor- und Nachname',
  street: 'TODO: Straße und Hausnummer',
  city: 'TODO: PLZ Ort',
  country: 'Österreich',
  email: 'TODO: kontakt@salulearn.com',
  business: 'TODO: Unternehmensgegenstand, z. B. „Dienstleistungen in der automatischen Datenverarbeitung und Informationstechnik“',
  gisa: 'TODO: GISA-Zahl',
  chamber: 'TODO: Wirtschaftskammer Bundesland',
  authority: 'TODO: Bezirkshauptmannschaft / Magistrat',
  vat: 'TODO: UID-Nummer (falls vorhanden, sonst Zeile löschen)',
}

const STAND = 'Dezember 2026'

function V({ children }: { children: string }) {
  return children.startsWith('TODO') ? <mark className="legal-todo">{children}</mark> : <>{children}</>
}

function LegalLayout({ title, children }: { title: string; children: ReactNode }) {
  const navigate = useNavigate()
  useEffect(() => {
    const prev = document.title
    document.title = `${title} – SaluLearn`
    window.scrollTo(0, 0)
    return () => { document.title = prev }
  }, [title])

  return (
    <div className="blog-page legal-page">
      <div className="blog-header">
        <button
          className="blog-back-btn"
          onClick={() => (window.history.length > 1 ? navigate(-1) : navigate('/'))}
          aria-label="Zurück"
        >
          ←
        </button>
        <div className="blog-header-text">
          <h1 className="blog-title">{title}</h1>
          <p className="blog-subtitle">Stand: {STAND}</p>
        </div>
      </div>
      <div className="legal-content">{children}</div>
      <LegalFooter />
    </div>
  )
}

// ── IMPRESSUM ────────────────────────────────────────────────
export function ImpressumPage() {
  return (
    <LegalLayout title="Impressum">
      <p className="legal-note">Informationspflicht laut § 5 E-Commerce-Gesetz (ECG), § 14 Unternehmensgesetzbuch und Offenlegungspflicht laut § 25 Mediengesetz.</p>

      <h2>Medieninhaber &amp; Betreiber</h2>
      <p>
        <V>{OWNER.name}</V><br />
        <V>{OWNER.street}</V><br />
        <V>{OWNER.city}</V><br />
        {OWNER.country}
      </p>

      <h2>Kontakt</h2>
      <p>E-Mail: <V>{OWNER.email}</V></p>

      <h2>Unternehmensangaben</h2>
      <p>
        Unternehmensgegenstand: <V>{OWNER.business}</V><br />
        GISA-Zahl: <V>{OWNER.gisa}</V><br />
        UID-Nummer: <V>{OWNER.vat}</V><br />
        Mitglied der: <V>{OWNER.chamber}</V><br />
        Gewerbebehörde / Aufsichtsbehörde: <V>{OWNER.authority}</V><br />
        Anwendbare Rechtsvorschriften: Gewerbeordnung (GewO), abrufbar unter <a href="https://www.ris.bka.gv.at" target="_blank" rel="noreferrer">www.ris.bka.gv.at</a>
      </p>

      <h2>Blattlinie (§ 25 Abs. 4 MedienG)</h2>
      <p>SaluLearn vermittelt Wissen über Erste Hilfe in spielerischer Form. Die Inhalte orientieren sich an den aktuellen Leitlinien des European Resuscitation Council (ERC) und an österreichischen Erste-Hilfe-Standards.</p>

      <h2>Wichtiger Hinweis</h2>
      <p><strong>SaluLearn ersetzt keinen Erste-Hilfe-Kurs</strong> und keine medizinische Beratung. Im Notfall immer sofort den Notruf <strong>144</strong> (Rettung) bzw. <strong>112</strong> (Euronotruf) wählen.</p>

      <h2>Online-Streitbeilegung</h2>
      <p>Verbraucher können sich mit Beschwerden an die Online-Streitbeilegungsplattform der EU wenden: <a href="https://ec.europa.eu/consumers/odr" target="_blank" rel="noreferrer">ec.europa.eu/consumers/odr</a>. Wir sind nicht verpflichtet und nicht bereit, an einem Streitbeilegungsverfahren vor einer Verbraucherschlichtungsstelle teilzunehmen.</p>

      <h2>Haftung für Inhalte und Links</h2>
      <p>Die Inhalte wurden mit großer Sorgfalt erstellt. Für die Richtigkeit, Vollständigkeit und Aktualität können wir jedoch keine Gewähr übernehmen. Für Inhalte externer Links sind ausschließlich deren Betreiber verantwortlich.</p>
    </LegalLayout>
  )
}

// ── DATENSCHUTZ ──────────────────────────────────────────────
export function DatenschutzPage() {
  return (
    <LegalLayout title="Datenschutzerklärung">
      <p>Der Schutz deiner Daten ist uns wichtig. Wir verarbeiten personenbezogene Daten ausschließlich auf Grundlage der Datenschutz-Grundverordnung (DSGVO) und des österreichischen Datenschutzgesetzes (DSG). Hier erfährst du, welche Daten wir wofür verarbeiten.</p>

      <h2>1. Verantwortlicher</h2>
      <p>
        <V>{OWNER.name}</V>, <V>{OWNER.street}</V>, <V>{OWNER.city}</V>, {OWNER.country}<br />
        E-Mail: <V>{OWNER.email}</V>
      </p>

      <h2>2. Welche Daten wir verarbeiten und warum</h2>
      <h3>Benutzerkonto</h3>
      <p>Bei der Registrierung speichern wir E-Mail-Adresse, Nutzername, Passwort (nur verschlüsselt als Hash), optional ein Profilbild, deine Angaben zu Erfahrung und Lernpfad sowie – freiwillig – wie du von SaluLearn erfahren hast. Bei Anmeldung mit Google erhalten wir Name, E-Mail-Adresse und Profilbild von Google.<br />
        <em>Rechtsgrundlage:</em> Vertragserfüllung (Art. 6 Abs. 1 lit. b DSGVO).</p>

      <h3>Lernfortschritt</h3>
      <p>Abgeschlossene Lektionen, XP, Münzen, Herzen, Streak, Abzeichen, Shop-Gegenstände und Liga-Platzierung. Diese Daten werden auf deinem Gerät (localStorage) und in deinem Konto gespeichert. In der Rangliste sind dein Nutzername, Profilbild und deine Wochen-XP für andere Nutzer sichtbar.<br />
        <em>Rechtsgrundlage:</em> Vertragserfüllung (Art. 6 Abs. 1 lit. b DSGVO).</p>

      <h3>Zahlungen (SaluLearn Pro)</h3>
      <p>Zahlungen werden über Stripe abgewickelt. Deine Zahlungsdaten (z. B. Kartennummer) gibst du direkt bei Stripe ein; wir erhalten sie nicht. Wir speichern nur deine Stripe-Kunden-ID, die Abo-ID und das Ablaufdatum deines Pro-Zugangs.<br />
        <em>Rechtsgrundlage:</em> Vertragserfüllung (Art. 6 Abs. 1 lit. b DSGVO) und gesetzliche Aufbewahrungspflichten (Art. 6 Abs. 1 lit. c DSGVO, § 132 BAO).</p>

      <h3>Push-Benachrichtigungen</h3>
      <p>Nur wenn du ausdrücklich zustimmst, senden wir dir Erinnerungen (z. B. zum Streak). Dafür wird eine Geräte-Kennung bei OneSignal mit deiner Nutzer-ID verknüpft. Du kannst die Zustimmung jederzeit in den Browser- bzw. Geräteeinstellungen widerrufen.<br />
        <em>Rechtsgrundlage:</em> Einwilligung (Art. 6 Abs. 1 lit. a DSGVO).</p>

      <h3>Herkunft der Besucher (Kampagnen)</h3>
      <p>Wenn du über einen Werbe- oder QR-Link kommst, speichern wir die im Link enthaltene Kampagnen-Kennung (z. B. „instagram“ oder den Namen einer Fahrschule) mit deinem Konto. So sehen wir, welche Werbung funktioniert. Es werden dabei keine Cookies von Werbenetzwerken gesetzt.<br />
        <em>Rechtsgrundlage:</em> berechtigtes Interesse (Art. 6 Abs. 1 lit. f DSGVO).</p>

      <h3>Reichweitenmessung &amp; Ladezeiten</h3>
      <p>Wir nutzen Vercel Web Analytics und Vercel Speed Insights. Diese arbeiten ohne Cookies und ohne geräteübergreifendes Tracking; es werden aggregierte Daten wie aufgerufene Seiten, Herkunftsland, Gerätetyp und Ladezeiten erfasst.<br />
        <em>Rechtsgrundlage:</em> berechtigtes Interesse an einem stabilen, schnellen Angebot (Art. 6 Abs. 1 lit. f DSGVO).</p>

      <h3>Fehlerprotokolle</h3>
      <p>Tritt in der App ein technischer Fehler auf, speichern wir eine Fehlermeldung mit Seite, Browser-Typ und – falls eingeloggt – deiner Nutzer-ID, um den Fehler beheben zu können. Diese Protokolle werden nach 90 Tagen gelöscht.<br />
        <em>Rechtsgrundlage:</em> berechtigtes Interesse (Art. 6 Abs. 1 lit. f DSGVO).</p>

      <h3>E-Mails</h3>
      <p>Wir senden dir nur Mails, die für dein Konto nötig sind (Bestätigung, Passwort zurücksetzen). Der Versand erfolgt über Resend.</p>

      <h2>3. Auftragsverarbeiter und Empfänger</h2>
      <ul>
        <li><strong>Supabase Inc.</strong> – Benutzerkonten, Datenbank, Speicherung von Profilbildern</li>
        <li><strong>Vercel Inc.</strong> – Hosting der Website, Web Analytics, Speed Insights</li>
        <li><strong>Stripe Payments Europe Ltd.</strong> – Zahlungsabwicklung</li>
        <li><strong>OneSignal Inc.</strong> – Push-Benachrichtigungen (nur mit Einwilligung)</li>
        <li><strong>Resend Inc.</strong> – Versand von System-E-Mails</li>
        <li><strong>Google Ireland Ltd.</strong> – nur wenn du „Mit Google anmelden“ verwendest</li>
      </ul>
      <p>Mit allen Dienstleistern bestehen Auftragsverarbeitungsverträge. Einige Anbieter haben ihren Sitz in den USA. Die Übermittlung erfolgt auf Grundlage des EU-US Data Privacy Framework bzw. der EU-Standardvertragsklauseln (Art. 46 DSGVO).</p>

      <h2>4. Speicherdauer</h2>
      <p>Konto- und Lerndaten speichern wir, solange dein Konto besteht. Wenn du dein Konto löschst, werden diese Daten sofort gelöscht. Rechnungs- und Zahlungsdaten müssen wir aus steuerrechtlichen Gründen 7 Jahre aufbewahren (§ 132 BAO); diese liegen bei Stripe.</p>

      <h2>5. Deine Rechte</h2>
      <p>Du hast das Recht auf Auskunft, Berichtigung, Löschung, Einschränkung der Verarbeitung, Datenübertragbarkeit und Widerspruch sowie das Recht, eine Einwilligung jederzeit zu widerrufen. Dein Konto kannst du jederzeit selbst im Profil unter „Konto löschen“ entfernen. Für alle anderen Anliegen schreib uns an <V>{OWNER.email}</V>.</p>
      <p>Wenn du glaubst, dass die Verarbeitung deiner Daten gegen das Datenschutzrecht verstößt, kannst du dich bei der <strong>Österreichischen Datenschutzbehörde</strong>, Barichgasse 40–42, 1030 Wien, <a href="https://www.dsb.gv.at" target="_blank" rel="noreferrer">www.dsb.gv.at</a>, beschweren.</p>

      <h2>6. Kinder und Jugendliche</h2>
      <p>SaluLearn richtet sich an Personen ab 14 Jahren. In Österreich können Jugendliche ab 14 Jahren selbst in die Verarbeitung ihrer Daten einwilligen (§ 4 Abs. 4 DSG). Ein kostenpflichtiges Abo dürfen Minderjährige nur mit Zustimmung der Erziehungsberechtigten abschließen.</p>
    </LegalLayout>
  )
}

// ── AGB ──────────────────────────────────────────────────────
export function AgbPage() {
  const monthly = PRO_PLANS.find(p => p.id === 'monthly')!
  const yearly = PRO_PLANS.find(p => p.id === 'yearly')!
  const pass = PRO_PLANS.find(p => p.id === 'pass3m')!

  return (
    <LegalLayout title="AGB">
      <p>Allgemeine Geschäftsbedingungen für die Nutzung von SaluLearn und den Kauf von SaluLearn Pro.</p>

      <h2>1. Anbieter und Geltungsbereich</h2>
      <p>Anbieter ist <V>{OWNER.name}</V>, <V>{OWNER.street}</V>, <V>{OWNER.city}</V> (siehe <Link to="/impressum">Impressum</Link>). Diese AGB gelten für alle Nutzer der Web-App SaluLearn unter salulearn.com.</p>

      <h2>2. Leistungen</h2>
      <p>Die Grundversion von SaluLearn ist kostenlos. Mit <strong>SaluLearn Pro</strong> erhältst du zusätzlich unter anderem unendlich Herzen, mehr XP pro Lektion und exklusive Shop-Gegenstände. Der genaue Umfang ist im Shop der App beschrieben.</p>

      <h2>3. Wichtiger Hinweis: kein Ersatz für einen Erste-Hilfe-Kurs</h2>
      <p>SaluLearn ist ein Lern- und Wiederholungs-Angebot. <strong>Es ersetzt keinen Erste-Hilfe-Kurs</strong> (z. B. den für den Führerschein vorgeschriebenen 16-Stunden-Kurs), keine praktische Übung und keine medizinische Beratung. Im Notfall immer den Notruf 144 bzw. 112 wählen.</p>

      <h2>4. Preise und Laufzeit</h2>
      <ul>
        <li><strong>{monthly.name}:</strong> {monthly.priceLabel} pro Monat. Verlängert sich automatisch um jeweils einen Monat, wenn du nicht vor Ablauf kündigst.</li>
        <li><strong>{yearly.name}:</strong> {yearly.priceLabel} pro Jahr. Verlängert sich automatisch um jeweils ein Jahr, wenn du nicht vor Ablauf kündigst.</li>
        <li><strong>{pass.name}:</strong> {pass.priceLabel} einmalig. Pro-Zugang für 3 Monate ab Kauf, <strong>endet automatisch</strong> – keine Verlängerung, keine Kündigung nötig.</li>
      </ul>
      <p>Alle Preise sind Endpreise inklusive gesetzlicher Umsatzsteuer. Die Zahlung erfolgt im Voraus über Stripe (z. B. Karte, Apple Pay, Google Pay, Revolut Pay – je nach Verfügbarkeit).</p>

      <h2>5. Kündigung</h2>
      <p>Abos kannst du jederzeit zum Ende des laufenden Abrechnungszeitraums kündigen – im Profil unter „Abo verwalten / kündigen“ oder per E-Mail an <V>{OWNER.email}</V>. Bis zum Ende des bezahlten Zeitraums bleibt Pro aktiv. Bereits bezahlte Zeiträume werden nicht anteilig erstattet.</p>

      <h2>6. Rücktrittsrecht bei digitalen Inhalten</h2>
      <p>Als Verbraucher hast du grundsätzlich ein 14-tägiges Rücktrittsrecht nach dem Fern- und Auswärtsgeschäfte-Gesetz (FAGG). Da SaluLearn Pro sofort nach dem Kauf freigeschaltet wird, beginnen wir mit der Leistung vor Ablauf der Rücktrittsfrist. Beim Kauf stimmst du deshalb <strong>ausdrücklich zu</strong>, dass wir sofort mit der Leistung beginnen, und bestätigst, dass du dadurch <strong>dein Rücktrittsrecht verlierst</strong> (§ 18 Abs. 1 Z 11 FAGG). Diese Bestätigung erhältst du zusätzlich per E-Mail mit der Kaufbestätigung.</p>

      <h2>7. Pflichten der Nutzer</h2>
      <p>Bitte gib bei der Registrierung wahre Angaben an, halte dein Passwort geheim und nutze SaluLearn nicht missbräuchlich (z. B. durch Manipulation von Punkten, Ranglisten oder Zahlungen). Bei Verstößen können wir das Konto sperren.</p>

      <h2>8. Haftung</h2>
      <p>Wir erstellen die Inhalte sorgfältig nach den aktuellen Leitlinien, übernehmen aber keine Gewähr für Vollständigkeit und Aktualität. Wir haften nicht für Schäden, die aus der Anwendung der Inhalte in einer Notsituation entstehen, außer bei Vorsatz oder grober Fahrlässigkeit. Die Haftung für Personenschäden bleibt unberührt. Wir bemühen uns um eine ständige Verfügbarkeit, können diese aber nicht garantieren.</p>

      <h2>9. Änderungen</h2>
      <p>Wir können diese AGB ändern, wenn sachliche Gründe vorliegen (z. B. neue Funktionen oder geänderte Gesetze). Über Änderungen, die ein laufendes Abo betreffen, informieren wir dich mindestens 30 Tage vorher per E-Mail. Widersprichst du nicht, gelten die neuen AGB; auf dieses Recht weisen wir dich in der Mitteilung hin.</p>

      <h2>10. Recht und Gerichtsstand</h2>
      <p>Es gilt österreichisches Recht unter Ausschluss des UN-Kaufrechts. Für Verbraucher gelten zusätzlich die zwingenden Bestimmungen ihres Wohnsitzstaates. Siehe auch die <Link to="/datenschutz">Datenschutzerklärung</Link>.</p>
    </LegalLayout>
  )
}
