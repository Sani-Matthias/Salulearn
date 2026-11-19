# SaluLearn (Android)

SaluLearn ist eine gamifizierte Erste-Hilfe-Lern-App nach österreichischen Erste-Hilfe-Leitlinien, entwickelt mit **Kotlin**, **Jetpack Compose**, **Material Design 3**, **Navigation Compose** und **Room**.

## Tech Stack

| Layer | Technology |
|---|---|
| UI | Jetpack Compose, Material 3, Adaptive Navigation (BottomBar / NavigationRail) |
| Architecture | MVVM + Repository Pattern (`SaluViewModel`, `SaluRepository`) |
| Navigation | Navigation Compose (`@Serializable` type-safe routes) |
| Local Persistence | Room Database + KSP (`ProgressEntity`, `UserProfileEntity`, `LeagueMemberEntity`) |
| Image Loading | Coil (`AsyncImage`) + Android Zero-Permission Photo Picker |
| Serialization | `kotlinx.serialization` |
| Fonts | Local `.ttf` Google Fonts (Nunito, Syne, DM Sans) |

## Features

- **10 Erste-Hilfe-Module / 30 Lektionen** mit interaktiven Lernschritten (Theorie-Folien, Multiple Choice, Richtig/Falsch, Reihenfolge-Aufgaben)
- **Gamification**: XP, Münzen (`xp / 5`), Herzen-System (max. 5 Herzen, automatische Regeneration 1 Herz/Stunde, `∞` für Pro), Tages-Streak und Konfetti-Abschlussbildschirm
- **Trainingscenter**: Unbegrenzte Quiz-Runden aus bereits abgeschlossenen Lektionen (+2 XP pro richtiger Antwort) mit Ergebnis-Ring und Fehleranalyse
- **Wöchentliche Ligen & Rangliste**: 6 Ligen (Bronze bis Diamant) mit Aufstiegs- (Top 10), Halte- (11–20) und Abstiegszonen (> 20)
- **Shop & Themes**: Avatar-Rahmen (`Bronze`, `Gold`, `Neon`, `Flamme`, animierter `Pro`-Rahmen) und dynamische Farb-Themes (`Waldgrün`, `Tiefblau`, `Sonnenuntergang`)
- **Konto & Onboarding**: 4-Schritte-Onboarding (Konto, Erfahrung, Lernpfad, Herkunft), Profilbild via Photo Picker, Namensänderung, 10 Erfolgs-Abzeichen und Offline-Blog-Artikel
- **Kategoriewechsler**: Erste Hilfe (aktiv) sowie Vorschau-Seiten für Ernährung, Fitness, Mental Health und Prävention

## Project Structure

```
app/src/main/java/com/example/
├── MainActivity.kt
├── model/                 # LessonModels, AppModels (UserProfile, ProgressState, League, Shop)
├── data/
│   ├── catalog/           # LessonCatalog (LessonsPart1, LessonsPart2), AppCatalog
│   ├── local/             # Room Entities, DAOs, SaluDatabase
│   └── repository/        # SaluRepository (Streaks, Herzen, XP, Shop, Liga)
├── viewmodel/             # SaluViewModel
└── ui/
    ├── theme/             # Color, Type, Theme (inkl. Waldgrün, Tiefblau, Sonnenuntergang)
    ├── components/        # SaluComponents, AuthAndOnboardingModals
    ├── screens/           # Home, Lesson, Training, Leaderboard, Shop, Profile, SecondaryScreens
    └── navigation/        # SaluNavHost
```

## Notes & Stubbed Integrations

- **Local Persistence & Auth**: Authentifizierung, Fortschritt und Liga-Daten werden lokal in Room gespeichert (ohne Supabase-Backend). Demo-Mitglieder in der wöchentlichen Liga werden lokal generiert.
- **SaluLearn Pro (Billing)**: Die Pro-Upgrade-Aktion enthält einen Platzhalter-TODO für die Integration von **Google Play Billing** (im Web-Original über Stripe).
- **Push Notifications**: Fordert `POST_NOTIFICATIONS` auf Android 13+ über den Runtime-Berechtigungsdialog an; serverseitiges Push-Scheduling (OneSignal) ist nicht angebunden.

## Build

```bash
gradle :app:assembleDebug
```
