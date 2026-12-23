# Launch-Setup: Was manuell eingestellt werden muss

Diese Schritte kann der Code nicht selbst erledigen. Reihenfolge einhalten.

## 1. Supabase: SQL-Migrationen ausführen

Supabase → **SQL Editor** → jede Datei einzeln einfügen und „Run“:

1. `supabase/protect_pro_columns.sql`: **wichtig**, schließt die Pro-Sicherheitslücke
2. `supabase/utm_attribution.sql`: Herkunft der Anmeldungen
3. `supabase/client_errors.sql`: Fehler-Monitoring

**Test der Sicherheitslücke:** Eingeloggt auf salulearn.com die Browser-Konsole öffnen (F12).
Dort darf das Setzen von `is_pro` nicht mehr funktionieren (siehe Kommentar am Ende von
`protect_pro_columns.sql`).

## 2. Stripe: Produkte und Preise

Stripe → **Produktkatalog** → Produkt „SaluLearn Pro“ → drei Preise in **EUR**:

| Preis           | Betrag  | Typ                           | Vercel-Variable               |
|-----------------|---------|-------------------------------|-------------------------------|
| Monatsabo       | 4,99 €  | Wiederkehrend, monatlich      | `STRIPE_PRICE_ID_PRO_MONTHLY` |
| Jahresabo       | 29,99 € | Wiederkehrend, jährlich       | `STRIPE_PRICE_ID_PRO_YEARLY`  |
| 3-Monats-Pass   | 9,99 €  | **Einmalig**                  | `STRIPE_PRICE_ID_PRO_PASS_3M` |

Die Preis-ID (`price_…`) jeweils kopieren. Gibt es schon einen Monatspreis in
`STRIPE_PRICE_ID_PRO`, funktioniert der weiter. Die neue Variable ist dann optional.

**Weitere Stripe-Einstellungen:**
- **Kundenportal:** Settings → Billing → **Customer portal** → aktivieren
  - „Kunden können Abos kündigen“: an, „am Ende des Abrechnungszeitraums“
  - „Zahlungsmethode aktualisieren“ und „Rechnungsverlauf“: an
  - Links zu AGB (`https://www.salulearn.com/agb`) und Datenschutz eintragen
- **Webhook:** Developers → Webhooks → bestehenden Endpoint `…/api/stripe-webhook` prüfen.
  Events: `checkout.session.completed`, `customer.subscription.updated`,
  `customer.subscription.deleted`, `invoice.paid`
- **Revolut Pay / Apple Pay / Google Pay:** Settings → Payment methods → aktivieren
- **Rechnungen:** Settings → Billing → Invoices → „E-Mail-Rechnungen an Kunden senden“ an
- Rabattcodes für Fahrschulen: siehe `docs/rabattcodes.md`

## 3. Vercel: Umgebungsvariablen

Vercel → Project → **Settings → Environment Variables** (Production + Preview):

| Variable                      | Pflicht? | Wert                                            |
|-------------------------------|----------|-------------------------------------------------|
| `STRIPE_PRICE_ID_PRO_MONTHLY` | ja*      | `price_…` Monatsabo (*oder altes `STRIPE_PRICE_ID_PRO`) |
| `STRIPE_PRICE_ID_PRO_YEARLY`  | ja       | `price_…` Jahresabo                              |
| `STRIPE_PRICE_ID_PRO_PASS_3M` | ja       | `price_…` 3-Monats-Pass                          |
| `SUPABASE_URL`                | ja       | sollte schon da sein (Webhook)                   |
| `SUPABASE_SERVICE_ROLE_KEY`   | ja       | sollte schon da sein (Webhook)                   |
| `PUBLIC_SITE_URL`             | empfohlen| `https://www.salulearn.com`                      |
| `ONESIGNAL_REST_API_KEY`      | optional | OneSignal → Settings → Keys & IDs. Damit werden beim Konto-Löschen auch Push-Daten gelöscht |

Danach **Redeploy**, denn neue Variablen gelten erst ab dem nächsten Deployment.

## 4. Rechtliches ausfüllen

In `src/pages/LegalPage.tsx` ganz oben die `TODO`-Werte (Name, Adresse, GISA-Zahl …) eintragen.
Solange etwas fehlt, ist es auf den Seiten **gelb markiert**.
Die Texte sind eine Vorlage und keine Rechtsberatung. Vor dem Start kurz prüfen lassen
(z. B. WKO-Gründerservice, ist für Mitglieder kostenlos).

## 5. E-Mails

Siehe `docs/email-setup.md` (Resend + deutsche Vorlagen).

## 6. Abschluss-Test vor der ersten Werbung

- [ ] Als Gast „Jetzt kostenlos starten“ → Lektion 1 → danach kommt die Registrierung
- [ ] Registrieren über einen Testlink `/?utm_source=test&utm_medium=qr` → in Supabase steht `utm_source = test`
- [ ] Pro im **Testmodus** kaufen (Karte `4242 4242 4242 4242`): Monat, Jahr und Pass
- [ ] Im Profil „Abo verwalten / kündigen“ → Stripe-Portal öffnet sich
- [ ] Rabattcode im Checkout eingeben
- [ ] Test-Konto über „Konto löschen“ entfernen → Abo in Stripe gekündigt, User in Supabase weg
- [ ] Link in WhatsApp teilen → Vorschaubild erscheint
