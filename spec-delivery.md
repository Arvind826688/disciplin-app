# Spec — Delivery (spec-delivery)

Build, release, and distribution for the Android app + backend stub.

## 1. Packaging shape

| Aspect | Value |
|---|---|
| Android app | Gradle APK (`mobile/app`) |
| Backend | Node/Express source (stub) |
| Versioning | `versionName 0.1.0-alpha`, `versionCode 1` |
| minSdk / targetSdk | 26 / 34 |
| Architectures | NDK-built via CMake (armeabi-v7a/arm64-v8a/x86_64 from `native` module) |

## 2. Build recipes

```bash
./gradlew assembleDebug        # debug APK (CI does clean first)
./gradlew assembleRelease      # release (minification off today)
./gradlew test ktlintCheck detekt
```

## 3. Release process (checklist — proposed to start)

1. CI actually green (roadmap §1.1 first — the gate hasn't run).
2. [changelog.md](changelog.md) updated; version bumped in
   `mobile/app/build.gradle.kts`.
3. Assemble signed release APK; tag `vX.Y.Z`; attach the APK to a GitHub
   release (Play Store publishing is out of scope).
4. Docs cross-links intact.

## 4. Sensitive-permission release gates

Play Store (and responsible distribution) requires documented, user-facing
justification for usage-stats/accessibility/QUERY_ALL_PACKAGES. The
permission-audit UX is roadmap §2.2; until then distribution is
sideload/emulator only ([security.md](security.md) §2).

## 5. Rollback

APK rollback = install a previous APK (versionCode ordering). Backend: git
checkout of the stub.

## 6. Dependencies

Compose BOM 2023.10.01 + explicit pins (navigation 2.7.5, lifecycle 2.6.2,
coroutines 1.7.3, work 2.9.0, Gson 2.10.1); ktlint/detekt configured;
Dependabot watches gradle + npm ecosystems.