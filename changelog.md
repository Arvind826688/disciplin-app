# Changelog

All notable changes to this project are documented in this file.
The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased] — verification planned

Documented in [roadmap.md](roadmap.md) §1–2; **no code changed** during the
documentation restoration. Summary of planned verification/hygiene items:

- Fix the CI trigger (workflow targets `main`/`develop`; default branch is
  `master` — the pipeline has never run).
- Alignment of `backend/` scope (health stub vs. removal) — ADR-DA-1.
- Manager-level unit tests; stray-asset cleanup (root ChatGPT PNG, copied
  snapzonelogo in `assets/`).
- Alignment of FEATURES/PROJECT_STATUS docs with the module split.

## [0.1.0-alpha] — 2026-12-18 (initial implementation, as committed)

### Added
- **Multi-module Android project** (Gradle Kotlin DSL): `mobile/app`,
  `mobile/core`, `mobile/timer`, `mobile/native` (C++ NDK CMake);
  compileSdk 34, minSdk 26, Java 17, versionName `0.1.0-alpha`.
- **Compose UI stack**: Material 3, navigation-compose, lifecycle-compose,
  splash screen, Google-fonts typography, material-icons-extended,
  Compose BOM 2023.10.01.
- **Core module**: models (TimerConfig, User, task/streak models), typed
  preferences (`UserPreferences`), unit tests (`ModelsTest`).
- **Timer module**: `TimerEngine` interface, `DefaultTimerEngine`,
  `PomodoroTimerEngine` (async-aware), `TimerState`, unit tests
  (`TimerEngineTest`).
- **Native module**: NDK CMake `native-lib.cpp` + `NativeLib.kt` JNI bridge.
- **App module** — services and components per the manifest:
  - `TimerService` (foreground service, `specialUse` type, persistent
    notification)
  - `DistractionBlockerService` (accessibility service)
  - `BootReceiver` (timer restore on boot) + `BlockedAppReceiver`
  - Splash theme + launcher activity (singleTop)
- **30+ data managers** under `data/`: screen-time tracker/goals,
  app-limits, block profiles, in-app section blocker, pomodoro, focus tags/
  themes/nudges/coach, discipline score, achievements, escalation rules,
  emergency break, leaderboard, live rooms, ambient sound, location schedule,
  notification filter, session automation/feedback, permission health, OEM
  compatibility, account, accessibility, crash recovery, phone buddy
  (RegaBuddy), and more.
- **Backend stub** (`backend/`): Express `/health` returning version 0.1.0.
- **Distribution configs**: detekt (`detekt-config.yml`), editorconfig,
  ktlint via the build, proguard rules (minification off).
- **CI workflow**: full pipeline defined (clean → assembleDebug → test →
  ktlint → detekt → artifact upload/download) — ⚠️ never triggered on the
  actual default branch ([roadmap.md](roadmap.md) §1.1).
- **Docs**: FEATURES.md, PROJECT_STATUS.md, PROJECT_STRUCTURE.md,
  FILE_STRUCTURE.md, RESOURCES_REQUIRED.md, `docs/` (architecture,
  navigation, feature plan, UI plan, branching, dev-setup, pr-checklist,
  Phase_0 implementation notes).
- **Hygiene**: MIT LICENSE, SECURITY.md, CONTRIBUTING.md, templates,
  dependabot config, generation scripts (`generate_structure*.py`).

### Known gaps (documented, not yet addressed)
- CI has never run (branch mismatch — the pipeline that would verify the
  above has zero pushed executions).
- Managers are untested; Compose UI verified only by build (not by
  instrumented tests).
- Stray root ChatGPT PNG (2 MB) and a copied snapzonelogo asset.

[0.1.0-alpha]: https://github.com/Arvind826688/disciplin-app/releases/tag/v0.1.0-alpha