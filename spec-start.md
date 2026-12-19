# Spec — Getting Started (spec-start)

Zero to a build, then zero to contributing.

## 1. Prerequisites

| Requirement | Version | Notes |
|---|---|---|
| Android SDK | 34 (target) / 26 (min) | `sdkmanager "platforms;android-34"` etc. |
| JDK | 17 | Temurin; Gradle toolchain |
| NDK | 25.2.9519653 | for `mobile/native` |
| CMake | 3.22.1 | same |
| Gradle | wrapper (`gradlew`) | properties pinned in `gradle/wrapper/` |

## 2. Build (CI parity)

```bash
./gradlew assembleDebug          # debug APK
./gradlew test                   # unit tests (core, timer)
./gradlew ktlintCheck            # formatting
./gradlew detekt                 # static analysis
./gradlew clean                  # clean (as CI does first)
```

Note the CI pipeline is ready but **not triggered on the default branch**
([roadmap.md](roadmap.md) §1.1) — run these locally to verify.

## 3. Run the app

Install `mobile/app/build/outputs/apk/debug/app-debug.apk` on an emulator/
device (minSdk 26). The app requests sensitive permissions at runtime
(usage-stats access, accessibility, overlay, notifications) — see
[security.md](security.md) §2 for the posture.

## 4. Backend stub

```bash
cd backend && npm install && npm start
curl http://localhost:3000/health   # {"status":"OK","version":"0.1.0"}
```

## 5. Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| CI badge shows no runs | workflow triggers on main/develop; default is master | roadmap §1.1 (owner action) |
| `assembleDebug` fails on native module | NDK/CMake mismatch | install NDK 25.2.9519653 + CMake 3.22.1 (SDK manager) |
| Detekt/ktlint failures | configs not yet calibrated against the codebase | address findings or adjust baseline per roadmap §2.3 |
| Gson missing | declared in app module | check module deps before using in others |
| Wrong assets | `assets/` contains a copied snapzonelogo | roadmap §1.4 cleanup |

## 6. Contributor quick-path

1. Read [plan.md](plan.md) §3 (status table) — the CI gap is the first thing
   to change.
2. `./gradlew test ktlintCheck detekt` green locally.
3. Follow [commits.md](commits.md); manager changes need tests (roadmap
   §1.3 pattern: pure logic first).
4. Sensitive-permission changes need a [security.md](security.md) review
   (§2).