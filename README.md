# README — disciplin-app

An Android focus and productivity app built with Kotlin, Jetpack Compose,
and Material 3.

[![CI](https://github.com/Arvind826688/disciplin-app/actions/workflows/ci.yml/badge.svg)](https://github.com/Arvind826688/disciplin-app/actions/workflows/ci.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-Compose-blue)
![License](https://img.shields.io/badge/License-MIT-green)

**Status:** Implemented (alpha, v0.1.0-alpha). The CI workflow exists but
has **never run** — it triggers on `main`/`develop` while the default branch
is `master` ([roadmap.md](roadmap.md) §1.1). Unit tests, ktlint, and detekt
are configured and awaiting their first execution.

> Note: the CI badge above reflects the workflow's configured triggers; the
> honest status table lives in [plan.md](plan.md) §3.

## Key Capabilities (Verified in Source)

- **Focus Timer** (`mobile/timer/`): pluggable `TimerEngine`s with an
  async-capable Pomodoro engine; foreground service keeps sessions alive
  away from the app; boot receiver restores state.
- **Distraction Blocker** (`service/DistractionBlockerService`): accessibility
  service + usage-stats integration to interrupt app-switching during
  sessions.
- **Behavior layer** (`data/`): 30+ managers — discipline score,
  achievements, streaks, escalation rules, emergency break, focus nudges,
  live rooms, leaderboard, screen-time goals, ambient sound, and more.
- **Modules**: `app` (Compose UI), `core` (models + preferences), `timer`
  (engines), `native` (C++ NDK JNI).
- **Backend stub** (`backend/`): Express `/health` (v0.1.0).

## Architecture

```mermaid
flowchart TD
    App["mobile/app (Compose UI, services)"] --> Core["mobile/core (models, preferences)"]
    App --> Timer["mobile/timer (engines)"]
    App --> Native["mobile/native (NDK JNI)"]
    App --> Backend["backend/ (Express health stub)"]
```

## Quick Start

### Prerequisites
- Android Studio (or Android SDK 34 + JDK 17), NDK 25.2 + CMake 3.22.1

### Build
```bash
./gradlew assembleDebug
./gradlew test                 # unit tests (core, timer)
./gradlew ktlintCheck          # formatting
./gradlew detekt               # static analysis
```

## Project Documentation

| Document | Purpose |
|---|---|
| [plan.md](plan.md) | Objectives, scope, architecture status, milestones |
| [roadmap.md](roadmap.md) | Verification-first plan (CI, tests, hygiene) |
| [changelog.md](changelog.md) | Version history (Keep a Changelog) |
| [spec-engine.md](spec-engine.md) | Timer engines & managers |
| [spec-backend.md](spec-backend.md) | Modules, services, build |
| [spec-data.md](spec-data.md) | Models, preferences, persistence |
| [spec-ux.md](spec-ux.md) | Compose UI flows |
| [spec-delivery.md](spec-delivery.md) | Build & release process |
| [spec-ci.md](spec-ci.md) | CI pipeline (and its trigger bug) |
| [spec-errors.md](spec-errors.md) | Error handling (crash recovery) |
| [spec-i18n.md](spec-i18n.md) | Localization posture |
| [spec-visual.md](spec-visual.md) | Material 3 presentation |
| [spec-start.md](spec-start.md) | Getting-started guide |
| [security.md](security.md) | Sensitive-permission threat model |
| [privacy-policy.md](privacy-policy.md) | Data handling (usage stats!) |
| [terms-of-service.md](terms-of-service.md) | Usage terms |
| [research-log.md](research-log.md) | Research sources & findings |
| [glossary.md](glossary.md) | Terminology |
| [decisions.md](decisions.md) | Architecture decision records |
| [commits.md](commits.md) | Commit conventions & history |
| [play-listing.md](play-listing.md) | Hands-on scenarios |

Pre-existing docs: [FEATURES.md](FEATURES.md), [PROJECT_STATUS.md](PROJECT_STATUS.md),
[PROJECT_STRUCTURE.md](PROJECT_STRUCTURE.md), [docs/](docs/).

## Tech Stack
Kotlin, Jetpack Compose + Material 3, Coroutines, Navigation, WorkManager,
Gson, NDK C++, Express (backend stub).

## License
MIT — see [LICENSE](LICENSE).