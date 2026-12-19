# Roadmap

Future work for **disciplin-app**, strictly within the declared scope: an
Android focus/productivity app with distraction blocking and structured
sessions. The first block is **making CI real**; feature work follows.

Legend: 🔎 researched (see [research-log.md](research-log.md)) · 🧪 test strategy known · 📄 spec exists

## Next (v0.2.0) — verification first

### 1.1 Fix the CI trigger (the inactive workflow) 🧪
`.github/workflows/ci.yml` triggers on `main`/`develop`, but the default
branch is `master` — **no push has ever run it** (run history is Dependabot
graph updates only). Retarget to `master` (or rename the branch), then let
the existing pipeline run: clean build → assembleDebug → unit tests →
ktlintCheck → detekt. The JDK 17 / SDK 34 / NDK 25.2 setup steps already
exist.
- Tests: `ModelsTest`, `TimerEngineTest` become CI-verified.

### 1.2 Backend alignment 🧪
`backend/` is an Express `/health` stub (v0.1.0). Decide: (a) remove until
real endpoints are built, or (b) keep as the health-check baseline with an
integration test. Documented choice per [decisions.md](decisions.md) ADR-DA-1.

### 1.3 Manager-level tests 🧪
30+ data managers are untested. Prioritize: `PomodoroManager`,
`ScreenTimeTracker`, `AppLimitsManager`, `AchievementManager` — pure-logic
cores first (the pattern used by `TimerEngineTest`).

### 1.4 Repo hygiene 📄
- Remove stray root `ChatGPT Image Dec 26, 2025…png` (2 MB) — keep
  `discipline.png`/`.ico` as brand assets.
- `assets/` contains a copied `snapzonelogo.png` — remove (wrong-project
  asset).
- Align the FEATURES/PROJECT_STATUS/STRUCTURE docs with the implementation
  (they predate the module split).

## Then (v0.3.0) — reliability & platform

### 2.1 Foreground-service lifecycle tests 🧪
TimerService FGS + BootReceiver restore paths deserve instrumented tests
(AndroidJUnitRunner is already configured).

### 2.2 Sensitive-permission UX 📄
Usage-stats + accessibility + QUERY_ALL_PACKAGES flow through
`PermissionHealthManager` — add a guided onboarding/audit screen and Play
policy documentation ([security.md](security.md) §2).

### 2.3 Detekt/ktlint baseline 📄
The configs exist; once CI runs, address the failure baseline rather than
silencing rules.

## Later (v1.0.0) — product completion

### 3.1 Backend: leaderboard + live rooms
The managers exist locally; wire them to real endpoints (out of scope today
— the stub is the placeholder).

### 3.2 Release build
Minification off; Play-store signing + policy review.

### 3.3 Feature densification
The FEATURES.md inventory (documented) becomes the tracking source of truth
once aligned.

## Explicitly out of scope (do not add without a plan revision)

iOS/desktop ports · cloud sync of local data · ads · social features beyond
local leaderboards.

## Release checklist (every version)

1. CI green (`assembleDebug`, `test`, `ktlintCheck`, `detekt`) — [spec-ci.md](spec-ci.md)
2. [changelog.md](changelog.md) updated (Keep a Changelog)
3. Version bumped in `mobile/app/build.gradle.kts`
4. [commits.md](commits.md) convention respected; docs cross-links intact