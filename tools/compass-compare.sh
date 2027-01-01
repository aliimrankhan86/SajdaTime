#!/bin/bash
# Live 1.8.2 (main) against this checkout, the same compass readings for both, on an EMULATOR (Ali, 31 Dec 2026).
# Runs CompassNoticeCompareDeviceTest (read its comment first) once on a build of origin/main and once on this checkout,
# and prints one line per case. Never on a phone: it installs debug builds of com.sajdatime.app and refuses any serial
# that is not an emulator. The emulator needs the app past first-run setup.
#   tools/compass-compare.sh [emulator-serial]                     (default emulator-5554; about 35 minutes per version)
#   TEST=everyCase|recovery|briefDisturbance|noiseAndPickUp|theCompassHearsOnlyThisTest   (default everyCase)
#   EXTRA="-e fields 49,79 -e accuracies 3,0 -e motions turn"      (fewer cases)
#   MAGNET_US=20000                                                 (both versions' magnet at 50 a second)
set -eu
SERIAL="${1:-emulator-5554}"
case "$SERIAL" in emulator-*) ;; *) echo "Refusing $SERIAL: this script is for an emulator only."; exit 2 ;; esac
export ANDROID_SERIAL=$SERIAL JAVA_HOME=$(/usr/libexec/java_home -v 21)
ROOT=$(cd "$(dirname "$0")/.." && pwd)
TMP=$(mktemp -d)
MAIN=$TMP/main
TEST_FILE=app/src/androidTest/java/com/sajdatime/app/CompassNoticeCompareDeviceTest.kt
git -C "$ROOT" fetch -q origin main
git -C "$ROOT" worktree add -q --detach "$MAIN" origin/main
trap 'git -C "$ROOT" worktree remove --force "$MAIN"; rm -rf "$TMP"' EXIT
cp "$ROOT/local.properties" "$MAIN/"
cp "$ROOT/$TEST_FILE" "$MAIN/$TEST_FILE"
adb shell input keyevent KEYCODE_WAKEUP # the test keeps the screen on once its activity is up
for side in "$MAIN" "$ROOT"; do
  (cd "$side" && ./gradlew -q :app:assembleDebug :app:assembleDebugAndroidTest)
  # The magnet rate the version asks for (CompassRepository): SENSOR_DELAY_NORMAL is 200000 us, SENSOR_DELAY_UI 66667.
  asked=$(grep -o "magnetometer?.let { manager.registerListener(listener, it, SensorManager.SENSOR_DELAY_[A-Z]*" \
    "$side/app/src/main/java/com/sajdatime/app/data/CompassRepository.kt" | grep -o "[A-Z]*$")
  case "$asked" in NORMAL) us=200000 ;; UI) us=66667 ;; *) echo "unknown magnet rate: $asked"; exit 1 ;; esac
  adb install -r -d "$side/app/build/outputs/apk/debug/app-debug.apk" >/dev/null
  adb install -r "$side/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk" >/dev/null
  adb shell pm grant com.sajdatime.app android.permission.ACCESS_COARSE_LOCATION
  # 1.8.2 does not ask for precise location at all, so only 1.8.3 can be granted it.
  adb shell pm grant com.sajdatime.app android.permission.ACCESS_FINE_LOCATION 2>/dev/null || true
  # shellcheck disable=SC2086
  adb shell am instrument -w --no-hidden-api-checks -e compare true -e magnetUs "${MAGNET_US:-$us}" ${EXTRA:-} \
    -e class "com.sajdatime.app.CompassNoticeCompareDeviceTest#${TEST:-everyCase}" \
    com.sajdatime.app.test/androidx.test.runner.AndroidJUnitRunner | grep -E "^(case|recovery|disturb|noise|hook)\||^OK|FAIL|Tests run|Error in|waited|never"
done
