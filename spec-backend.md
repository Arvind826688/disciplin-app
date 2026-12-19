# Spec — Backend Services & Interfaces (spec-backend)

Modules, services, build, and the backend stub.

## 1. Gradle structure

| Module | Role | Key config |
|---|---|---|
| `mobile/app` | Compose app + services | compileSdk 34, minSdk 26, Java 17, Compose, versionName 0.1.0-alpha |
| `mobile/core` | models + preferences | library module, unit tests |
| `mobile/timer` | timer engines | library module, unit tests |
| `mobile/native` | NDK JNI | CMakeLists + `native-lib.cpp` |
| `backend/` | Express stub | node, `/health` only |

Root `build.gradle.kts`/`settings.gradle.kts` wire the multi-project layout.

## 2. App manifest surface

| Element | Detail |
|---|---|
| Application class | `.DisciplineApp` |
| Launcher | `MainActivity` (singleTop, splash theme) |
| FGS | `TimerService` (`specialUse`, PROPERTY_SPECIAL_USE_FGS_SUBTYPE) |
| Accessibility | `DistractionBlockerService` (BIND_ACCESSIBILITY_SERVICE) |
| Receivers | `BootReceiver`, `BlockedAppReceiver` |
| Permissions | FGS, WAKE_LOCK, BOOT_COMPLETED, POST_NOTIFICATIONS, VIBRATE, PACKAGE_USAGE_STATS, SYSTEM_ALERT_WINDOW, QUERY_ALL_PACKAGES |
| Backup | `allowBackup=true` |

## 3. Dependency highlights (`mobile/app`)

Compose BOM 2023.10.01, Material 3, navigation-compose 2.7.5,
lifecycle 2.6.2, activity-compose 1.8.1, work-runtime 2.9.0,
coroutines 1.7.3, core-splashscreen 1.0.1, Gson 2.10.1, compose-google-fonts.

## 4. Libraries/module boundaries

- `core` and `timer` units are Android-library modules with test source sets.
- The app depends on all three ([build.gradle.kts] `project(":mobile:…")`).

## 5. Backend (`backend/`)

| Route | Response |
|---|---|
| `GET /health` | `{"status":"OK","timestamp":iso,"version":"0.1.0"}` |

Express on PORT (default 3000). No DB, no auth, no other routes — the
declared stub ([decisions.md](decisions.md) ADR-DA-1).

## 6. Build tooling

| Tool | Role |
|---|---|
| Gradle wrapper | pinned distribution |
| ktlint | formatting gate |
| detekt | static analysis (detekt-config.yml) |
| Proguard | configured; minification off in release |
| AndroidJUnitRunner | configured for instrumented tests |

## 7. Observability

No analytics; crash-recovery manager handles errors locally; CI uploads
build reports on failure ([spec-ci.md](spec-ci.md) §1).