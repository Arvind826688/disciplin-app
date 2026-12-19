# Spec — CI (spec-ci)

The pipeline exists; its trigger has a bug; the honest state follows.

## 1. Pipeline (`.github/workflows/ci.yml`)

```yaml
triggers:  push/PR — branches: [main, develop]   ⚠️ (default branch is master)
jobs:
  build (ubuntu-latest, timeout 30m)
    - checkout
    - JDK 17 (temurin, gradle cache)
    - Setup Android SDK
    - Accept licenses
    - Install: platforms 34+26, build-tools 34.0.0, ndk 25.2.9519653, cmake 3.22.1
    - chmod gradlew, gradle cache
    - ./gradlew clean --no-daemon
    - ./gradlew assembleDebug --no-daemon --stacktrace
    - ./gradlew test --no-daemon --stacktrace
    - ./gradlew ktlintCheck --no-daemon
    - ./gradlew detekt --no-daemon
    - Upload build reports (on failure) / APK (on success)
    - Build summary to step summary
```

## 2. The trigger bug (root finding)

- Default branch: **`master`** (verified via API).
- Workflow triggers: **`main`/`develop`**.
- Consequence: **no push/PR has ever triggered the workflow.** The run history
  (Dependabot "gradle in /." graph updates) is not CI.
- Fix (roadmap §1.1): retarget to `master` (or rename the branch).

## 3. Gate design (once triggered)

| Gate | Catches |
|---|---|
| clean + assembleDebug | compile/XAML-free Kotlin errors, NDK wiring |
| test | ModelsTest + TimerEngineTest regressions |
| ktlintCheck | formatting drift |
| detekt | static-analysis findings |
| artifact upload | APK + reports for iteration |

## 4. What's missing (honest)

| Gap | Plan |
|---|---|
| No executed CI run yet | roadmap §1.1 |
| No instrumented tests | androidTest infra configured; roadmap §2.1 |
| No release signing | out of scope until §4 gates |

## 5. Hygiene rules

1. Fix the trigger before anything else; main stays green thereafter.
2. Manager changes land with unit tests (roadmap §1.3).
3. Reports upload on failure makes debugging cheap.