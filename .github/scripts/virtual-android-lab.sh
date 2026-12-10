#!/usr/bin/env bash
set -euo pipefail
app=com.lusanstudios.survivalatlas
runner="$app.test/androidx.test.runner.AndroidJUnitRunner"
out=app/build/outputs/virtual-lab
mkdir -p "$out"
adb wait-for-device
test "$(adb shell getprop sys.boot_completed | tr -d '\r')" = 1
test "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" = 1
adb shell getprop ro.build.version.release | tee "$out/android-version.txt"
adb shell wm size 720x1600
adb shell wm density 320
adb shell settings put system font_scale 1.0
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
sha256sum app/build/outputs/apk/debug/app-debug.apk | tee "$out/apk-sha256.txt"
adb shell cmd connectivity airplane-mode enable
adb shell settings get global airplane_mode_on | grep -q '^1'
cleanup() {
  adb logcat -d -t 2000 > "$out/logcat.txt" 2>/dev/null || true
  adb pull "/sdcard/Android/data/$app/files/editorial" "$out/" || true
  adb shell cmd connectivity airplane-mode disable || true
}
trap cleanup EXIT
run_test() {
  local label="$1"
  shift
  adb shell am instrument -w "$@" "$runner" 2>&1 | tee "$out/$label.txt"
  grep -Eq '^OK \([1-9][0-9]* tests?\)' "$out/$label.txt"
}
adb shell am start -W -n "$app/.MainActivity" | tee "$out/launch.txt"
sleep 3
adb exec-out screencap -p > "$out/home.png"
failed=0
run_test photos -e class "$app.EditorialDeliveryTest#photographGuides" -e editorialCapture true || failed=1
if run_test gpx-store -e class "$app.EditorialDeliveryTest#externalGpxAfterReopening" -e gpxCapture store; then
  adb shell am force-stop "$app"
  run_test gpx-reopen -e class "$app.EditorialDeliveryTest#externalGpxAfterReopening" -e gpxCapture reopen || failed=1
else
  failed=1
fi
run_test navigation -e class "$app.AtlasTest" || failed=1
exit "$failed"
