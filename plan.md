# disciplin-app — Project Plan

**disciplin-app** — an Android focus and productivity app built with Kotlin,
Jetpack Compose, and Material 3.

> Status: **Implemented (alpha), build toolchain configured** — unit tests,
> ktlint and detekt configs exist; **the GitHub Actions workflow targets
> `main`/`develop` while the default branch is `master`, so CI has never run**
> ([roadmap.md](roadmap.md) §1.1). The `backend/` is a health-check stub.
> See [plan.md](plan.md) §3 status table.

---

## 1. Objectives

1. **Focus enforcement**: a distraction blocker (usage-stats + accessibility
   services) that actually stops app-switching during focus sessions.
2. **Structured focus sessions**: Pomodoro-style timers with a foreground
   service that survives navigation away from the app.
3. **Behavior science layer**: discipline score, achievements, streaks,
   escalation rules, focus nudges, live rooms, leaderboard.

## 2. Scope

### In scope
- **Android app** (`mobile/app`): Compose + Material 3 UI, splash theme,
  navigation, foreground timer service, accessibility-based distraction
  blocker, boot-completed timer restore.
- **Modules** (`mobile/core`, `mobile/timer`, `mobile/native`): shared data
  models/preferences, timer engines, C++ NDK native library.
- **Managers** (`data/`): 30+ feature managers (screen-time, app limits,
  block profiles, pomodoro, achievements, leaderboard, live rooms, ambient
  sound, focus tags/themes/nudges, emergency break, escalation rules,
  account, phone-buddy, location schedule, notification filter, session
  automation/feedback, permission health, OEM compatibility, crash recovery,
  etc.).
- **Testing**: unit tests (`core`, `timer`), ktlint, detekt configs.

### Out of scope (explicitly)
- **Backend** beyond the health stub (leaderboard/rooms are local today).
- **iOS / desktop** — Android-only.
- **Play Store distribution** (alpha, versionName 0.1.0-alpha).

## 3. Architecture status (honest table)

| Area | State |
|---|---|
| `mobile/` Gradle multi-module build | Configured (app/core/timer/native) |
| Compose UI | Implemented (traced) |
| Data managers | Implemented (traced; 30+ files) |
| Native module (NDK CMake) | Implemented (traced) |
| Unit tests | Written (`ModelsTest`, `TimerEngineTest`) |
| ktlint/detekt | Configured |
| CI workflow | ⚠️ targets `main`/`develop`; default branch is `master` → never triggered on pushes |
| `backend/` | Health stub only (Express `/health`, version 0.1.0) |
| LICENSE | MIT present |

## 4. Functional surface (as traced in the manifest)

| Permission | Purpose |
|---|---|
| FOREGROUND_SERVICE / SPECIAL_USE | persistent focus timer |
| POST_NOTIFICATIONS, VIBRATE | timer alerts |
| RECEIVE_BOOT_COMPLETED | restore timer state after reboot |
| PACKAGE_USAGE_STATS | app-usage tracking for blocking |
| SYSTEM_ALERT_WINDOW | overlay UI (block screens) |
| QUERY_ALL_PACKAGES | enumerate apps for blocking |

Components: `TimerService` (FGS), `DistractionBlockerService`
(accessibility), `BootReceiver`, `BlockedAppReceiver`.

## 5. Milestones

| Milestone | Status |
|---|---|
| M1 — Multi-module Gradle project | Implemented (traced) |
| M2 — Core models + timer engines + tests | Implemented (traced) |
| M3 — Compose UI + navigation | Implemented (traced) |
| M4 — Services (timer FGS, blocker, receivers) | Implemented (traced) |
| M5 — 30+ data managers | Implemented (traced) |
| M6 — CI actually running (branch fix) | **Planned** — [roadmap.md](roadmap.md) §1 |
| M7 — Backend real endpoints | **Planned** — [roadmap.md](roadmap.md) §2 |

## 6. Risks & mitigations

| Risk | Mitigation |
|---|---|
| CI never ran (branch mismatch) | roadmap §1.1 — retarget to `master` |
| Sensitive permissions (usage-stats, accessibility, QUERY_ALL_PACKAGES) | documented posture ([security.md](security.md) §2) + Play policy review needed before store |
| 30+ managers without integration tests | roadmap §1.3 — manager-level unit tests |
| Stray 2 MB ChatGPT PNG at root | roadmap §1.4 — remove; keep real brand assets |