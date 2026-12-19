# Glossary

Terms as used in this project's documentation.

## Android

**Compose / Material 3** — Jetpack Compose UI toolkit with Material 3 design;
the app's UI stack.

**compileSdk / minSdk / targetSdk** — 34 / 26 / 34; the SDK version bounds.

**FGS (foreground service)** — a service with a persistent notification that
survives navigation away from the app; `TimerService` uses `specialUse`.

**specialUse FGS** — Android's designated type for apps whose foreground
service doesn't fit standard categories (declared with a subtype property).

**Accessibility service** — the OS-level service (`DistractionBlockerService`)
that can intercept events; required for blocking.

**PACKAGE_USAGE_STATS** — the usage-statistics permission; read-only, used
for screen-time tracking.

**SYSTEM_ALERT_WINDOW** — overlay permission (blocking overlays).

**QUERY_ALL_PACKAGES** — visibility of all installed packages for the block
list.

**Boot receiver** — `BootReceiver` restoring timer state on BOOT_COMPLETED.

## Modules

**mobile/app** — the Compose application + services.

**mobile/core** — shared models + typed preferences (`UserPreferences`).

**mobile/timer** — `TimerEngine` interface, `DefaultTimerEngine`,
`PomodoroTimerEngine`, `TimerState`.

**mobile/native** — C++ NDK module (`native-lib.cpp` + `NativeLib.kt`).

**backend/** — the Express `/health` stub (receives nothing from the app).

## Feature domain

**Manager** — one of the 30+ per-feature classes under `data/`
(ScreenTimeTracker, AppLimitsManager, PomodoroManager, DisciplineScore,
AchievementManager, LiveRoomManager, …).

**Distraction blocking** — usage-stats + accessibility enforcement of focus
sessions.

**Emergency break** — the gated session-pause escape hatch.

**Escalation rules** — re-commitment protocol when a user keeps exiting.

**Discipline score / achievements / leaderboard** — the local gamification
layer (in-memory today).

**Live rooms** — co-focus sessions (local today).

## Process

**ktlint / detekt** — formatting and static-analysis gates (configured;
unrun until CI is fixed).

**Gradle wrapper** — the pinned `gradlew` build entry point.

**Dependabot graph runs** — the only "runs" in history (not CI).

**CI trigger bug** — workflow targets `main`/`develop`; default branch is
`master` — the engine of the "CI never ran" finding.

**ADR** — architecture decision record ([decisions.md](decisions.md)).