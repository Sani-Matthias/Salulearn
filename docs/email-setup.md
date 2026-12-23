# E-Mails über Resend mit eigener Domain

Ziel: Bestätigungs- und Passwort-Mails von Supabase kommen von **SaluLearn <hallo@salulearn.com>**,
landen nicht im Spam und sind auf Deutsch.

## 1. Domain in Resend verifizieren

1. Resend → **Domains → Add Domain** → `salulearn.com`, Region **EU (Frankfurt)**
2. Resend zeigt DNS-Einträge an. Diese beim Domain-Anbieter eintragen:
   - **MX** + **TXT (SPF)** für `send.salulearn.com`, z. B. `v=spf1 include:amazonses.com ~all`
   - **TXT (DKIM)** `resend._domainkey` mit dem langen Schlüssel
3. Zusätzlich einen **DMARC**-Eintrag anlegen (falls noch keiner existiert):
   - Typ `TXT`, Name `_dmarc`, Wert: `v=DMARC1; p=none; rua=mailto:hallo@salulearn.com`
   - Nach 2–4 Wochen ohne Probleme auf `p=quarantine` erhöhen.
4. In Resend auf **Verify** klicken. Alle Einträge müssen grün sein (kann bis zu einige Stunden dauern).

## 2. Supabase auf Resend umstellen

1. Resend → **API Keys** → neuen Key mit „Sending access“ nur für `salulearn.com` anlegen
2. Supabase → **Authentication → Emails → SMTP Settings** → „Enable Custom SMTP“
   - Sender email: `hallo@salulearn.com`
   - Sender name: `SaluLearn`
   - Host: `smtp.resend.com` · Port: `465` · Username: `resend` · Password: *der API-Key*
3. Speichern. Danach ist auch das Limit von Supabase (nur wenige Mails pro Stunde) weg.
   Unter **Authentication → Rate Limits** „Rate limit for sending emails“ auf z. B. 100/h setzen.

## 3. Deutsche Vorlagen einfügen

Supabase → **Authentication → Emails → Templates**. Für jede Vorlage Betreff + Inhalt aus
`docs/email-templates/` übernehmen:

| Supabase-Vorlage   | Betreff                                   | Datei                    |
|--------------------|-------------------------------------------|--------------------------|
| Confirm signup     | Bestätige deine E-Mail für SaluLearn ✅    | `confirm-signup.html`    |
| Reset password     | Dein neues Passwort für SaluLearn         | `reset-password.html`    |
| Magic link         | Dein Login-Link für SaluLearn             | `magic-link.html`        |
| Change email       | Bestätige deine neue E-Mail-Adresse       | `change-email.html`      |

## 4. URLs prüfen

Supabase → **Authentication → URL Configuration**
- Site URL: `https://www.salulearn.com`
- Redirect URLs: `https://www.salulearn.com/**` und `https://salulearn.com/**`
  (für Vorschau-Deployments optional `https://*-sani-matthias-projects.vercel.app/**`)

## 5. Testen

1. Mit einer Gmail- und einer GMX/Outlook-Adresse registrieren
2. Kommt die Mail an? Im **Posteingang**, nicht im Spam?
3. In Gmail: Mail öffnen → ⋮ → „Original anzeigen“ → SPF, DKIM und DMARC müssen **PASS** zeigen
4. Optional: [mail-tester.com](https://www.mail-tester.com) – Ziel ist 9/10 oder besser
