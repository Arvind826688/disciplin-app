# Spec — Data (spec-data)

Models, preferences, and persistence in the mobile modules.

## 1. Core models (`mobile/core/.../models/`)

| Model | Purpose |
|---|---|
| `User` | identity fields (local account manager) |
| `TimerConfig` | focus/duration configuration |
| task/streak models | discipline-score inputs |

Verified present: `ModelsTest.kt` covers serialization/behavior
([spec-engine.md](spec-engine.md) §2).

## 2. Preferences (`core/.../preferences/UserPreferences.kt`)

Typed preferences layer (8.5 KB source) encapsulating app settings —
the persistence seam for settings that must survive restarts.

## 3. Timer state (`timer/.../TimerState.kt`)

Immutable state holder for the timer UI (remaining time, phase, running/
paused) — the single rendering contract.

## 4. Data managers (`app/.../data/`, 30+ files)

Managers are the app's feature layer. Representative catalog:

| Manager | Domain |
|---|---|
| ScreenTimeTracker / ScreenTimeGoalsManager | usage tracking + goals |
| AppLimitsManager / BlockProfilesManager / InAppSectionBlocker | blocking config + runtime enforcement |
| PomodoroManager | session orchestration around `PomodoroTimerEngine` |
| DisciplineScoreManager | scoring model |
| AchievementManager / LeaderboardManager | gamification (local) |
| LiveRoomManager | co-focus rooms (local today) |
| FocusTagsManager / FocusThemesManager / FocusNudgeManager / DisciplineCoachManager | personalization + nudges |
| EmergencyBreakManager / EscalationRulesManager | protocol overrides |
| NotificationFilterManager / AmbientSoundManager | permissions/audio |
| LocationScheduleManager | location-triggered focus |
| PermissionHealthManager / OemCompatibilityManager | device support |
| AccountManager / RegaBuddyManager | identity + phone buddy |
| SessionFeedbackManager / SessionAutomationManager | post-session flows |
| CrashRecoveryManager | error recovery |
| AccessibilityManager | accessibility-service bridge |

Managers are dependency-injected into the app layer; none are wired to a
database (persistence is preferences + Gson files where used) — the
persistence story beyond preferences is thin and documented as such.

## 5. Persistence summary

| Kind | Mechanism |
|---|---|
| App settings | `UserPreferences` (typed) |
| Timer state restore | FGS + `BootReceiver` intent state |
| Achievements/score/rooms | in-memory manager state (not yet persisted) |

**Known gap (documented):** most manager state is in-memory — persistence for
achievements/score/live rooms is unscheduled ([roadmap.md](roadmap.md) §3
product-completion note).

## 6. Data-sensitivity posture

Usage stats (PACKAGE_USAGE_STATS) are collected **locally only** — they are
Android app-usage data used by the blocker. No transmission exists
([privacy-policy.md](privacy-policy.md) §3); the backend stub never receives
them.