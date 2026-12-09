#!/usr/bin/env bash
set -euo pipefail

app=com.lusanstudios.survivalatlas
runner="$app.test/androidx.test.runner.AndroidJUnitRunner"
adb_bin="${ADB_BIN:-adb}"
results="${1:-app/build/outputs/premium-evidence}"
mkdir -p "$results"

device() { "$adb_bin" "$@"; }
if [[ "$(device shell getprop ro.kernel.qemu | tr -d '\r')" != 1 ]]; then
    echo "La evaluación modifica la configuración de un emulador Android dedicado." >&2
    exit 1
fi

restore() {
    device shell cmd connectivity airplane-mode disable || true
    device shell wm size reset || true
    device shell wm density reset || true
    device shell settings put system font_scale 1 || true
    device shell cmd uimode night auto || true
}
trap restore EXIT

run_test() {
    local label="$1"
    shift
    device shell am instrument -w "$@" "$runner" | tee "$results/$label.txt" || return 1
    grep -Eq '^OK \([1-9][0-9]* tests?\)' "$results/$label.txt"
}

device install -r app/build/outputs/apk/debug/app-debug.apk
device install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
device shell wm size 720x1600
device shell wm density 320
device shell settings put system font_scale 1.0
device shell cmd connectivity airplane-mode enable
device shell settings get global airplane_mode_on | grep -q '^1'
failed=0

for profile in claro-360-normal oscuro-430-normal oscuro-360-grande claro-430-grande; do
    case "$profile" in
        *-360-*) device shell wm size 720x1600 ;;
        *-430-*) device shell wm size 860x1800 ;;
    esac
    case "$profile" in
        claro-*) device shell cmd uimode night no ;;
        oscuro-*) device shell cmd uimode night yes ;;
    esac
    case "$profile" in
        *-normal) device shell settings put system font_scale 1.0 ;;
        *-grande) device shell settings put system font_scale 2.0 ;;
    esac
    run_test "$profile" -e class "$app.PremiumCaptureTest" -e captureProfile "$profile" || failed=1
    device pull "/sdcard/Android/data/$app/files/m11/$profile" "$results/" || failed=1
done

device shell wm size 720x1600
device shell settings put system font_scale 1.0
run_test offline-navigation -e class "$app.AtlasTest,$app.LibraryTest" || failed=1
run_test offline-academy -e class "$app.AcademyPracticeTest" || failed=1
run_test offline-time -e class "$app.FieldTimeTest" || failed=1
run_test offline-calculators -e class "$app.ExpeditionCalculatorTest" || failed=1
run_test offline-field-night -e class "$app.FieldNightTest" || failed=1
run_test offline-expedition-planner -e class "$app.ExpeditionPlannerTest" || failed=1
run_test offline-expedition-journal -e class "$app.ExpeditionJournalTest" || failed=1
run_test offline-waypoints -e class "$app.WaypointsTest" || failed=1
run_test offline-trail-persistence -e class "$app.TrailPersistenceTest" || failed=1
run_test offline-gear -e class "$app.GearTest" || failed=1
run_test offline-gear-lists -e class "$app.GearListsTest,$app.GearStorageTest" || failed=1
run_test offline-notes -e class "$app.FieldNotesTest,$app.NotesMigrationTest" || failed=1
run_test permission-denied -e class "$app.FieldRuntimeTest#denyLocationInSystemDialog" || failed=1
run_test favorites-write -e class "$app.FieldRuntimeTest#storeFavoriteBeforeRestart" -e restartProbe true || failed=1
device shell am force-stop "$app"
run_test favorites-restart -e class "$app.FieldRuntimeTest#verifyFavoriteAfterRestart" -e restartProbe true || failed=1
exit "$failed"
