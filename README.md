# LightCode

LightCode is a native Android learning and gamification app for developer Foxxy Offc.
It ships as a single-activity Kotlin + Jetpack Compose application with a local-first,
offline-capable data layer.

- Package: `com.foxxy.lightcode`
- Version: `1.0.0` debug build
- Minimum Android: 8.0 (API 26)
- Target: Android 15 (API 35), compiled with API 36
- Default language: Indonesian, with full English UI switch
- Themes: Default navy/electric blue/cyan and Liquid Glass

## Build

```bash
cd ~/LightCode
./gradlew :app:assembleDebug --console=plain
```

The debug APK is copied by the Gradle task to `/sdcard/Download/LightCode.apk`.
Unit tests:

```bash
./gradlew :app:testDebugUnitTest --console=plain
```

### Termux note

`gradle.properties` intentionally keeps:

```properties
android.aapt2FromMavenOverride=/data/data/com.termux/files/usr/bin/aapt2
```

The SDK AAPT2 binaries are x86-64 and cannot run on this ARM64 Termux host. Remove
that line only when building on a conventional x86-64/ARM SDK setup.

## Debug developer demo

Debug builds seed one local demo account:

| Field | Value |
| --- | --- |
| Username | `foxxy.dev` |
| Password | `LightCode#Demo2026` |
| Recovery code | `LC-DEMO-DEV1-LOCAL` |
| Role | `DEVELOPER` (local demo only) |

The login screen labels this account as a local, debug-only demo whose role is not
backend-verified. Release builds do not seed the account. Destructive developer actions
require a backend verification result; local role data alone is never treated as
production proof.

## What is implemented locally

- Splash, onboarding, registration, login, recovery-code password reset, persisted
  sessions, profile editing, password changes, and account logout.
- 10 learning tracks x 30 levels, split into Foundation, Basic, Medium, Pro, and Master
  tiers. Every track supports its configured language set and persists the selected
  language per track.
- Interactive lesson checks, hints, rubric-scored projects, academic exams (15
  questions), and practical exams with transparent keyword rubrics.
- Coding playground using the bundled sandboxed MiniScript interpreter (no device
  filesystem, network, reflection, or native shell access).
- Five simulated Cyber Security Labs with terminal commands, hints, flags, scoring, and
  no real network access.
- 15-question Logic Challenge drawn from a local bank, with attempts, best score, review,
  and XP.
- Daily/weekly/learning/challenge/master quests, 23 achievements, and per-track titles
  with equip/unequip support.
- Local-device leaderboard, honest "device-only" labeling, in-app notifications, and
  optional daily local reminders.
- Developer panel with local diagnostics, database stats, role verification status, and
  verification-gated destructive actions.
- Light and dark system handling through the app's fixed brand palettes, animation and
  sound toggles, Android 13 notification permission flow, and phone/tablet-friendly
  centered content width.

## Architecture

```
app/src/main/java/com/foxxy/lightcode/
  core/          design system, localization, security, notifications, utilities
  data/          Room, DataStore, content catalogs, repositories, optional remote gateway
  domain/        models, validation, progression, XP, rubric scoring, MiniScript
  di/            AppContainer and Compose composition locals
  presentation/  screens, view models, navigation, reusable Compose components
  MainActivity.kt, LightCodeApplication.kt
```

- MVVM with unidirectional state flows.
- Room for users, progress, exams, quests, achievements, titles, lab attempts, logic
  attempts, notifications, and activity events.
- DataStore for settings, session, language, and per-track language preferences.
- Debug-only seeding is explicit and labeled; no service-role or secret keys are embedded.

## Backend status

This delivered build is **local-first** and does not claim remote authentication,
cross-device sync, or a global leaderboard. `SUPABASE_URL` and `SUPABASE_ANON_KEY` can
be supplied through `local.properties` or environment variables. If they are configured,
the optional gateway can verify a developer role through a Supabase Edge Function; the
global leaderboard and sync methods are implemented against documented contracts but are
not wired into the local-only UI yet.

See [docs/backend.md](docs/backend.md) and [docs/supabase-schema.sql](docs/supabase-schema.sql)
for the exact backend contract and deployment checklist.

## Assets and licenses

Manrope and JetBrains Mono are bundled under the SIL Open Font License. License texts
are in `licenses/`. Branding and curriculum content were produced for this project.
