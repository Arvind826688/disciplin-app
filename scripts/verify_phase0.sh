#!/usr/bin/env bash

set -e

echo "================================================"
echo "    Phase 0 Verification Script"
echo "    Disciplin Android App"
echo "================================================"
echo ""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Check if gradlew exists
if [ ! -f "./gradlew" ]; then
    echo -e "${RED}[✗] gradlew not found${NC}"
    exit 1
fi

# Make gradlew executable
chmod +x ./gradlew

echo -e "${YELLOW}Step 1: Clean build${NC}"
./gradlew clean --no-daemon
echo -e "${GREEN}[✓] Clean completed${NC}"
echo ""

echo -e "${YELLOW}Step 2: Build debug APK${NC}"
./gradlew assembleDebug --no-daemon --stacktrace
echo -e "${GREEN}[✓] Debug APK built${NC}"
echo ""

echo -e "${YELLOW}Step 3: Verify APK exists${NC}"
APK_PATH="mobile/app/build/outputs/apk/debug/app-debug.apk"
if [ -f "$APK_PATH" ]; then
    APK_SIZE=$(du -h "$APK_PATH" | cut -f1)
    echo -e "${GREEN}[✓] APK found: $APK_PATH ($APK_SIZE)${NC}"
else
    echo -e "${RED}[✗] APK not found at $APK_PATH${NC}"
    exit 1
fi
echo ""

echo -e "${YELLOW}Step 4: Run unit tests${NC}"
./gradlew test --no-daemon --stacktrace
echo -e "${GREEN}[✓] All tests passed${NC}"
echo ""

echo -e "${YELLOW}Step 5: Check code formatting (ktlint)${NC}"
./gradlew ktlintCheck --no-daemon || {
    echo -e "${RED}[✗] ktlint check failed${NC}"
    echo -e "${YELLOW}Run './gradlew ktlintFormat' to auto-fix${NC}"
    exit 1
}
echo -e "${GREEN}[✓] Code formatting OK${NC}"
echo ""

echo -e "${YELLOW}Step 6: Run static analysis (detekt)${NC}"
./gradlew detekt --no-daemon || {
    echo -e "${RED}[✗] detekt analysis failed${NC}"
    exit 1
}
echo -e "${GREEN}[✓] Static analysis passed${NC}"
echo ""

echo "================================================"
echo -e "${GREEN}    ✓ VERIFICATION PASSED${NC}"
echo "================================================"
echo ""
echo "Next steps:"
echo "1. Install APK: adb install -r $APK_PATH"
echo "2. Run on emulator (API 26+)"
echo "3. Press 'Run Timer (demo)' and check logcat"
echo ""
echo "Test reports available at:"
echo "  - mobile/timer/build/reports/tests/testDebugUnitTest/index.html"
echo "  - mobile/core/build/reports/tests/testDebugUnitTest/index.html"
echo ""

exit 0
