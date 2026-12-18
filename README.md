# Discipline - Focus & Productivity App

> **Control your time. Control yourself.**

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android-green)](mobile/)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9+-purple)](https://kotlinlang.org/)

A comprehensive Android focus and productivity application built with Kotlin, Jetpack Compose, and Material 3, paired with a Node.js/Express backend stub (`backend/`).

**Status:** In Progress (Android module compiles and runs; backend is a minimal Express server stub)

## Architecture

```mermaid
flowchart TD
    UI["Android UI (Jetpack Compose + Material 3)"] --> Managers["Data & Policy Layer (31 Managers: Timer, Limits, BlockProfiles, CrashRecovery)"]
    Managers --> System["Android Services (AccessibilityService, Foreground Timer)"]
    Managers -.->|Planned Sync| Backend["backend/server.js (Express API Stub)"]
```

## Key Capabilities (Verified in Source)

- **Focus Timer & Ambient Sounds**: Countdown timer service (`TimerService.kt`), `AmbientSoundManager`, and `CrashRecoveryManager`.
- **App Limits & Blocking**: `AppLimitsManager`, `BlockProfilesManager`, `AccessibilityManager`, `EscalationRulesManager`, and `EmergencyBreakManager`.
- **Gamification & Coaching**: `DisciplineScoreManager`, `AchievementManager`, and `DisciplineCoachManager`.
- **CI & Quality**: Configured with `.github/workflows/ci.yml` and `detekt-config.yml`.

## Documentation

| Document | Description |
|----------|-------------|
| [FEATURES.md](FEATURES.md) | Complete feature list |
| [PROJECT_STATUS.md](PROJECT_STATUS.md) | Current build status & progress |
| [PROJECT_STRUCTURE.md](PROJECT_STRUCTURE.md) | Detailed code structure |
| [FILE_STRUCTURE.md](FILE_STRUCTURE.md) | Full file tree |
| [RESOURCES_REQUIRED.md](RESOURCES_REQUIRED.md) | Backend requirements |
| [docs/dev-setup.md](docs/dev-setup.md) | Developer setup guide |

## Quick Start

### Android App (`mobile/`)
```bash
./gradlew assembleDebug
```

### Backend Stub (`backend/`)
```bash
cd backend
npm install
npm start
```

## Tech Stack
- **Android**: Kotlin, Jetpack Compose, Material 3, Gradle (KTS), Detekt.
- **Backend**: Node.js, Express 4.18.

## License
Licensed under the [MIT License](LICENSE).