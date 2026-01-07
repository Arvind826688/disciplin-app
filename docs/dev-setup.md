# Developer Setup Guide

Complete guide to setting up the Disciplin development environment.

## Prerequisites

### Required Software
- **Android Studio Otter 2025.2.1** or later
- **JDK 17** or later (Amazon Corretto or OpenJDK)
- **Android SDK** with the following components:
  - Android SDK Platform 34
  - Android SDK Platform 26
  - Android SDK Build-Tools 34.0.0
  - Android NDK 25.2.9519653
  - CMake 3.22.1
- **Git** for version control

### Verify Java Installation

```bash
java -version
# Should show Java 17 or later
```

## Initial Setup

### 1. Clone Repository

```bash
git clone https://github.com/venomunicorn/Disciplin.git
cd Disciplin
```

### 2. Install Android SDK Components

Using Android Studio SDK Manager or command line:

```bash
sdkmanager "platforms;android-34"
sdkmanager "platforms;android-26"
sdkmanager "build-tools;34.0.0"
sdkmanager "ndk;25.2.9519653"
sdkmanager "cmake;3.22.1"
sdkmanager --licenses
```

### 3. Configure Android Studio
1. Open Android Studio
2. **File → Open** and select the Disciplin project root
3. Wait for Gradle sync to complete
4. Verify NDK and CMake are configured:
   - **File → Project Structure → SDK Location**
   - Ensure NDK path points to version 25.2.9519653

## Building the Project

### Command Line Build

#### Clean Build

```bash
./gradlew clean
```

#### Build Debug APK

```bash
./gradlew assembleDebug
```

Output: `mobile/app/build/outputs/apk/debug/app-debug.apk`

#### Run Unit Tests

```bash
./gradlew test
```

#### Run Code Quality Checks

```bash
# Format code
./gradlew ktlintFormat

# Check formatting
./gradlew ktlintCheck

# Static analysis
./gradlew detekt
```

#### All Checks

```bash
./gradlew clean assembleDebug test ktlintCheck detekt
```

### Android Studio Build
1. **Build → Make Project** (Ctrl+F9 / Cmd+F9)
2. **Build → Build Bundle(s) / APK(s) → Build APK(s)**

## Running the App

### Create Emulator (API 26)

#### Via Android Studio
1. **Tools → Device Manager**
2. **Create Device**
3. Select **Pixel 5** or similar
4. Choose **API 26** system image (Oreo)
5. Finish and start emulator

#### Via Command Line

```bash
# List available system images
sdkmanager --list | grep system-images

# Download API 26 image
sdkmanager "system-images;android-26;google_apis;x86_64"

# Create AVD
avdmanager create avd \
  --name "Pixel_API_26" \
  --package "system-images;android-26;google_apis;x86_64" \
  --device "pixel"

# Launch emulator
emulator -avd Pixel_API_26
```

### Install and Run

#### Via Gradle

```bash
./gradlew installDebug
```

#### Via ADB

```bash
adb install -r mobile/app/build/outputs/apk/debug/app-debug.apk
```

#### Via Android Studio
1. Ensure emulator or device is connected
2. Click **Run** (Shift+F10 / Ctrl+R)
3. Select target device

### Verify App Functionality
1. Launch app on device/emulator
2. Main screen shows "Disciplin — Dev Build"
3. Native greeting appears: "Disciplin Native OK (C++17)"
4. Press **"Run Timer (demo)"** button
5. Check Logcat for timer state transitions:

```
=== Timer Demo Started ===
Timer started: state=RUNNING, remaining=10
After 5 sec tick: state=RUNNING, remaining=5
Timer paused: state=PAUSED
Timer resumed: state=RUNNING
After final tick: state=COMPLETE, remaining=0
=== Timer Demo Complete ===
```

## Running Tests

### Unit Tests

```bash
# All modules
./gradlew test

# Specific module
./gradlew :mobile:timer:test
./gradlew :mobile:core:test

# With detailed output
./gradlew test --info
```

### View Test Reports
After running tests, reports are available at:
- `mobile/timer/build/reports/tests/testDebugUnitTest/index.html`
- `mobile/core/build/reports/tests/testDebugUnitTest/index.html`

## Native Module Development

### Building Native Libraries
Native libraries are built automatically with `assembleDebug`, but you can build separately:

```bash
./gradlew :mobile:native:externalNativeBuildDebug
```

### Native Library Output
Located at: `mobile/native/build/intermediates/cmake/debug/obj/`

### Debugging Native Code
1. Set breakpoints in `.cpp` files
2. Run app in debug mode
3. Android Studio will attach LLDB debugger

## Code Quality Tools

### ktlint (Code Formatting)

```bash
# Check formatting
./gradlew ktlintCheck

# Auto-format
./gradlew ktlintFormat
```

### detekt (Static Analysis)

```bash
./gradlew detekt
```

Report: `build/reports/detekt/detekt.html`

## Verification Script

Run complete Phase 0 verification:

```bash
chmod +x scripts/verify_phase0.sh
./scripts/verify_phase0.sh
```

Expected output:

```
=== Phase 0 Verification ===
[✓] Clean build
[✓] Debug APK created
[✓] Unit tests passed
[✓] Code formatting OK
[✓] Static analysis passed
=== VERIFICATION PASSED ===
```

## Troubleshooting

### Gradle Build Fails

```bash
# Clear Gradle cache
./gradlew clean --refresh-dependencies

# Delete .gradle folder
rm -rf .gradle
./gradlew assembleDebug
```

### NDK Not Found

Ensure NDK is installed:

```bash
sdkmanager --list_installed | grep ndk
```

Set in `local.properties`:

```properties
ndk.dir=/path/to/Android/sdk/ndk/25.2.9519653
```

### CMake Errors

Verify CMake version:

```bash
cmake --version
```

Install via SDK Manager if missing.

### Emulator Won't Start

```bash
# Check available AVDs
emulator -list-avds

# Cold boot
emulator -avd Pixel_API_26 -no-snapshot-load
```

### Tests Fail

```bash
# Run with stack trace
./gradlew test --stacktrace

# Clean test cache
./gradlew cleanTest test
```

## Next Steps
- Review [Branching Strategy](branching.md)
- Read [PR Checklist](pr-checklist.md)
- Start implementing Phase 1 features
