# Rabattcodes für Fahrschulen (Stripe)

Im Checkout gibt es ein Feld **„Aktionscode hinzufügen“**. Dort können Kunden einen Code wie
`FAHRSCHULE-MUSTER` eingeben. Jede Fahrschule bekommt einen eigenen Code. So siehst du in Stripe
genau, wie viele Käufe über welche Fahrschule kamen.

## 1. Einmalig: Gutschein (Coupon) anlegen

Der Gutschein legt fest, **wie viel** Rabatt es gibt. Du brauchst meist nur einen oder zwei davon.

1. Stripe-Dashboard → **Produktkatalog → Gutscheine** (Product catalogue → Coupons) → **+ Neu**
2. Beispiel „Fahrschule 20 %“:
   - Typ: **Prozentualer Rabatt**, 20 %
   - Laufzeit: **Einmalig** (gilt für die erste Zahlung bzw. den Pass)
     - oder „Mehrere Monate“, wenn z. B. die ersten 3 Monate des Monatsabos günstiger sein sollen
   - Optional unter „Auf bestimmte Produkte anwenden“ nur SaluLearn Pro auswählen
3. Speichern

## 2. Pro Fahrschule: Aktionscode anlegen

Der Aktionscode ist das, was die Kunden **eintippen**.

1. Den Gutschein öffnen → **Aktionscode hinzufügen** (Add promotion code)
2. Code: `FAHRSCHULE-<NAME>`, z. B. `FAHRSCHULE-HUBER` (nur Großbuchstaben, Zahlen und Bindestriche)
3. Optional:
   - **Nur für Erstkunden** (First-time order only) anhaken
   - **Ablaufdatum** setzen, z. B. Ende der Kooperation
   - **Max. Einlösungen** begrenzen
4. Unter **Metadaten** `fahrschule = Fahrschule Huber, 1010 Wien` eintragen (hilft später beim Auswerten)
5. Speichern

## 3. Auswerten

- Stripe → Gutschein öffnen → bei jedem Aktionscode steht, **wie oft er eingelöst** wurde.
- Bei einzelnen Zahlungen steht der verwendete Code unter „Rabatt“.
- Zusätzlich messen die QR-/UTM-Links (siehe `docs/qr-links.md`), wie viele **Registrierungen**
  über eine Fahrschule kamen. Code = Käufe, QR-Link = Anmeldungen.

## Tipp: Code direkt im QR-Link

Für Flyer ist es am einfachsten, wenn Kunden gar nichts eintippen müssen. Der QR-Link mit
`ref=fahrschule-huber` (siehe `docs/qr-links.md`) ordnet die Anmeldung der Fahrschule zu. Den
Rabattcode druckst du zusätzlich groß auf den Flyer.
