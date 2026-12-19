# Play Listing — Hands-on Scenarios

Guided, self-verifying scenarios for disciplin-app. Each play: goal, steps,
expected outcome. (CI has never run — Play 1 is the verification gap to
close; Plays 2–4 map to committed unit tests.)

## Play 1 — Get CI to actually run (the honesty play)

- **Goal:** make the pipeline execute at least once.
- **Steps:** change `.github/workflows/ci.yml` triggers from
  `main, develop` to `master` → push.
- **Expected:** the job runs clean → assembleDebug → test → ktlintCheck →
  detekt; the badge turns truthful.
- **Why this is Play 1:** it's the documented top roadmap item
  ([roadmap.md](roadmap.md) §1.1) and unblocks every other verification.

## Play 2 — Timer engine unit suite

- **Goal:** verify the engines without a device.
- **Steps:** `./gradlew test` (once the workflow is fixed, CI does this).
- **Expected:** `ModelsTest` + `TimerEngineTest` pass — state transitions,
  pomodoro phases, defaults.
- **Covers:** [spec-engine.md](spec-engine.md) §1.

## Play 3 — Build the debug APK

- **Goal:** the artifact exists.
- **Steps:** `./gradlew assembleDebug`.
- **Expected:** `mobile/app/build/outputs/apk/debug/app-debug.apk`; installable
  on a minSdk-26+ device.

## Play 4 — Backend stub health

- **Goal:** the only server surface.
- **Steps:** `cd backend && npm install && npm start` →
  `curl http://localhost:3000/health`.
- **Expected:** `{"status":"OK","timestamp":…,"version":"0.1.0"}`.

## Play 5 — Focus session on device

- **Goal:** the core loop end-to-end.
- **Steps:** install the APK → grant usage-stats + accessibility + overlay →
  start a pomodoro → switch apps.
- **Expected:** FGS notification persists; blocked apps are interrupted
  during the session; boot re-registers the timer after reboot.

## Play 6 — Permission health audit

- **Goal:** understand the permission matrix (from settings).
- **Steps:** open the permission-health surface → revoke one permission →
  return.
- **Expected:** the manager surfaces guidance for each revoked grant
  ([spec-errors.md](spec-errors.md) §3).

## Play 7 — Emergency break + escalation

- **Goal:** the escape and re-commit protocol.
- **Steps:** during a session, trigger emergency break → try to exit again.
- **Expected:** the gated pause works; repeated exits trip escalation rules.

## Play 8 — Score & achievements after a session

- **Goal:** the feedback loop.
- **Steps:** complete a full pomodoro → check Discipline Score and
  Achievements.
- **Expected:** score delta + achievement evaluation occur
  ([spec-engine.md](spec-engine.md) §3).

## Play 9 — ktlint + detekt locally

- **Goal:** the quality gates without CI.
- **Steps:** `./gradlew ktlintCheck detekt`.
- **Expected:** findings surface (the baseline is uncalibrated — roadmap
  §2.3); fix or baseline deliberately.

## Play 10 — Contributor onboarding path

- **Goal:** clone → first meaningful change.
- **Steps:**
  1. Play 1 (fix the trigger) — the highest-value first PR.
  2. Read [plan.md](plan.md) §3 status table + [security.md](security.md)
     before touching permissions.
  3. Take a [roadmap.md](roadmap.md) §1.3 manager-test item; follow
     [commits.md](commits.md).
- **Exit:** CI green on your branch ([spec-ci.md](spec-ci.md)).