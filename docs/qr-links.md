# QR- und Werbe-Links (Herkunft messen)

Hängst du an einen Link Kampagnen-Parameter an, merkt sich die App beim ersten Besuch, woher
jemand kam. Bei der Registrierung wird das im Profil gespeichert (Spalten `utm_source`,
`utm_medium`, `utm_campaign`, `ref_code`, `landing_page`).

**Einmalig vorher:** `supabase/utm_attribution.sql` im Supabase SQL Editor ausführen.

## Parameter

| Parameter      | Wofür                         | Beispiele                                  |
|----------------|-------------------------------|--------------------------------------------|
| `utm_source`   | Wo war der Link?              | `instagram`, `facebook`, `flyer`, `tiktok` |
| `utm_medium`   | Welche Art?                   | `paid` (bezahlt), `organic`, `qr`, `story` |
| `utm_campaign` | Welche Kampagne?              | `launch_jan27`, `fuehrerschein`            |
| `ref`          | Partner, z. B. eine Fahrschule | `fahrschule-huber`                        |

Nur Kleinbuchstaben, Zahlen, `-`, `_` und `.` verwenden. Andere Zeichen werden entfernt.
Es zählt der **erste** Link, über den jemand kommt.

## Fertige Beispiel-Links

**Instagram-Werbung (bezahlt)**
```
https://www.salulearn.com/?utm_source=instagram&utm_medium=paid&utm_campaign=launch_jan27
```

**Facebook-Werbung (bezahlt)**
```
https://www.salulearn.com/?utm_source=facebook&utm_medium=paid&utm_campaign=launch_jan27
```

**Instagram-Bio / Story (gratis)**
```
https://www.salulearn.com/?utm_source=instagram&utm_medium=organic&utm_campaign=bio
```

**QR-Code auf allgemeinen Flyern**
```
https://www.salulearn.com/?utm_source=flyer&utm_medium=qr&utm_campaign=flyer_jan27
```

**QR-Code für eine bestimmte Fahrschule** (pro Fahrschule ein eigener `ref`)
```
https://www.salulearn.com/?utm_source=fahrschule&utm_medium=qr&ref=fahrschule-huber
```
Dazu passt der Rabattcode `FAHRSCHULE-HUBER` aus `docs/rabattcodes.md`.

## QR-Code erstellen

Jeden kostenlosen QR-Generator nehmen (z. B. in Canva: Apps → „QR-Code“) und den
kompletten Link einfügen. Vorher einmal mit dem Handy scannen und prüfen.

**Tipp:** Lange Links ergeben dichte QR-Codes. Wenn er zu klein gedruckt wird, lieber
größer drucken statt einen Link-Kürzer zu nehmen. Kürzer-Dienste können die Parameter verlieren.

## Auswerten

**Supabase → SQL Editor:**
```sql
-- Anmeldungen pro Kanal und Kampagne
SELECT utm_source, utm_medium, utm_campaign, count(*)
FROM profiles GROUP BY 1, 2, 3 ORDER BY 4 DESC;

-- Anmeldungen pro Fahrschule
SELECT ref_code, count(*) FROM profiles
WHERE ref_code IS NOT NULL GROUP BY 1 ORDER BY 2 DESC;

-- Wie viele davon zahlen?
SELECT utm_source, count(*) FILTER (WHERE is_pro) AS pro, count(*) AS gesamt
FROM profiles GROUP BY 1 ORDER BY 3 DESC;
```

**Vercel Analytics:** Bei jeder Registrierung wird das Event `signup` mit `source`
(z. B. `instagram` oder `ref:fahrschule-huber`), `campaign` und `method` (email/google)
gesendet. Zu sehen unter Vercel → Analytics → Events. Hinweis: Custom Events gibt es
je nach Vercel-Plan nur eingeschränkt. Die Supabase-Abfragen funktionieren immer.
