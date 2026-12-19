# Spec — Errors (spec-errors)

Error handling across the app: crash recovery, service lifecycle, and
validation.

## 1. Error taxonomy

| Layer | Kind | Mechanism |
|---|---|---|
| Startup/Crash | process death mid-session | `CrashRecoveryManager` restores timer state; `BootReceiver` after reboot |
| Service | FGS killed by OEM | `OemCompatibilityManager` documents/works around vendor behavior |
| Blocking | usage-stats permission missing | `PermissionHealthManager` guides re-grant |
| Timer | engine state inconsistency | `TimerState` immutability + reset paths |
| Backend | stub down | app doesn't depend on it (local-first) |
| Build | detekt/ktlint findings | gates (once CI runs) |

## 2. Recovery contract (the engineered path)

```
focus session running (FGS)
  → process killed / device rebooted
  → BootReceiver / CrashRecoveryManager restore timer state where possible
  → user continues the session (or cleanly abandons via emergency break)
```

## 3. Permission error flows

| Permission | Failure UX |
|---|---|
| PACKAGE_USAGE_STATS | PermissionHealthManager → settings intent |
| Accessibility | re-enable prompt for DistractionBlockerService |
| SYSTEM_ALERT_WINDOW | overlay intent |
| POST_NOTIFICATIONS | rationale + settings intent |

## 4. Validation & state guards

- Timer engine tests pin state transitions (TimerEngineTest).
- Managers clamp/dedup inputs (traced; test coverage planned — roadmap §1.3).

## 5. Known gaps (documented, roadmap)

| Gap | Path |
|---|---|
| No instrumented service tests (FGS, boot restore) | roadmap §2.1 |
| Manager error paths untested | roadmap §1.3 |
| CrashRecoveryManager coverage unverified by CI | blocked on §1.1 |

## 6. Message change policy

User-facing strings live in Compose resources (to be extracted with i18n —
[spec-i18n.md](spec-i18n.md) §4); tests pin behavior, not strings, until
then.