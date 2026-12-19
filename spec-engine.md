# Spec — Engine (spec-engine)

The timer engines and the manager layer — the actual logic of the app.

## 1. Timer engines (`mobile/timer/`)

| Component | Role |
|---|---|
| `TimerEngine` (interface) | the contract: start/pause/resume/stop + state callbacks |
| `DefaultTimerEngine` | synchronous tick engine |
| `PomodoroTimerEngine` | async-aware engine (coroutines) with pomodoro phases |
| `TimerState` | immutable UI state (see [spec-data.md](spec-data.md) §3) |
| `TimerEngineTest` | unit suite exercising both engines' contracts |

The interface exists so UI and managers depend on behavior, not on a specific
engine — the seam for alternate timers (interval, task-based).

## 2. Service layer (`mobile/app/.../service/`)

| Component | Contract (from the manifest) |
|---|---|
| `TimerService` | foreground service (`specialUse`), persistent notification; the "survive navigation" guarantee |
| `DistractionBlockerService` | accessibility service; intercepts app-launch/draw-over events during sessions |
| `BootReceiver` | BOOT_COMPLETED/QUICKBOOT_POWERON → restore timer state |
| `BlockedAppReceiver` | reacts to `ACTION_APP_BLOCKED` intents |

## 3. Manager layer (`data/` — behavior modulation)

The managers are the product's behavioral engine:

```
Event (app open, session tick, session end)
  → Managers (ScreenTimeTracker, PomodoroManager, DisciplineScore, …)
  → Effects (block profile activation, nudge, achievement, escalation)
```

Representative flows (traced contracts):
- **Blocking**: `ScreenTimeTracker` consumes usage stats → `AppLimitsManager`
  enforces → `DistractionBlockerService` interrupts offending apps.
- **Sessions**: `PomodoroManager` drives `PomodoroTimerEngine` via the FGS →
  `SessionFeedbackManager` records the outcome → `DisciplineScoreManager`
  updates → `AchievementManager` evaluates.
- **Escapes**: `EmergencyBreakManager` allows pauses; `EscalationRulesManager`
  enforces re-commitment protocols.

## 4. Native module

`mobile/native`: CMake `native-lib.cpp` + `NativeLib.kt` — the JNI bridge
(platform-armored helpers; current surface minimal/traced).

## 5. Logic testability

- Timer engines: unit-tested (`TimerEngineTest`, `ModelsTest`).
- Managers: pure logic cores exist (e.g. clamping, state transitions) but
  are **untested** — the roadmap targets them next ([roadmap.md](roadmap.md)
  §1.3).
- UI: not instrumented (androidTest config exists; no tests written yet).

## 6. Complexity & limitations

| Path | Note |
|---|---|
| Timer ticks | engine-driven; FGS keeps process priority |
| Blocking | accessibility + usage-stats are OS-gated — OEM quirks surfaced via `OemCompatibilityManager` |
| Offline | all local today (leaderboard/rooms are memory managers) |