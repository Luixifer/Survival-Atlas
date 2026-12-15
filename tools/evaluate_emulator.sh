#!/usr/bin/env bash
set -euo pipefail

app=com.lusanstudios.survivalatlas
runner="$app.test/androidx.test.runner.AndroidJUnitRunner"
adb_bin="${ADB_BIN:-adb}"
results="${1:-app/build/outputs/premium-evidence}"
mkdir -p "$results"
suite="${ATLAS_SUITE:-all}"
case "$suite" in all|visual|navigation|equipment|editorial|gpx) ;; *) echo "Unknown suite: $suite" >&2; exit 2 ;; esac
selected() { [[ "$suite" == all || "$suite" == "$1" ]]; }

device() { "$adb_bin" "$@"; }
# The dedicated CI emulator can briefly report offline during startup.
# Recover only before a test starts; never retry a failed assertion or
# an interrupted instrumentation run (which may already have written data).
ensure_device() {
    local state boot attempt
    for attempt in {1..8}; do
        state="$(timeout 5s "$adb_bin" get-state 2>/dev/null || true)"
        if [[ "$state" == device ]]; then
            boot="$(timeout 5s "$adb_bin" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)"
            if [[ "$boot" == 1 ]]; then
                return 0
            fi
        fi
        echo "ADB not ready (attempt $attempt/8, state: ${state:-unavailable})" >&2
        if [[ "$state" != device ]]; then
            timeout 5s "$adb_bin" reconnect offline >/dev/null 2>&1 || true
        fi
        sleep 2
    done
    echo "ADB transport unavailable before instrumentation; not an app assertion." >&2
    timeout 5s "$adb_bin" devices -l >&2 || true
    return 1
}

ensure_device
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
    if ! ensure_device; then
        printf '%s\n' 'INFRASTRUCTURE: ADB unavailable before test' > "$results/$label.txt"
        exit 75
    fi
    if ! device shell am instrument -w "$@" "$runner" 2>&1 | tee "$results/$label.txt"; then
        echo "Instrumentation command interrupted or failed: $label" >&2
        timeout 5s "$adb_bin" devices -l >&2 || true
        if ! ensure_device; then
            printf '%s\n' 'INFRASTRUCTURE: ADB lost during instrumentation' >> "$results/$label.txt"
            exit 75
        fi
        return 1
    fi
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

if selected visual; then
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
fi

device shell wm size 720x1600
device shell settings put system font_scale 1.0
if selected navigation; then
run_test offline-navigation -e class "$app.AtlasTest,$app.LibraryTest" || failed=1
run_test offline-academy -e class "$app.AcademyPracticeTest" || failed=1
run_test offline-time -e class "$app.FieldTimeTest" || failed=1
run_test offline-calculators -e class "$app.ExpeditionCalculatorTest" || failed=1
run_test offline-field-night -e class "$app.FieldNightTest" || failed=1
run_test offline-expedition-planner -e class "$app.ExpeditionPlannerTest" || failed=1
run_test offline-expedition-journal -e class "$app.ExpeditionJournalTest" || failed=1
run_test offline-waypoints -e class "$app.WaypointsTest" || failed=1
run_test offline-trail-persistence -e class "$app.TrailPersistenceTest" || failed=1
fi

if selected equipment; then
run_test offline-gear -e class "$app.GearTest" || failed=1

# Isolate the default-list fixture from edits made by the preceding gear test.
# This script only runs on a disposable test emulator.
device shell pm clear "$app" | grep -q Success || exit 1
run_test offline-gear-lists -e class "$app.GearListsTest,$app.GearStorageTest" || failed=1
run_test offline-notes -e class "$app.FieldNotesTest,$app.NotesMigrationTest" || failed=1
run_test permission-denied -e class "$app.FieldRuntimeTest#denyLocationInSystemDialog" || failed=1
run_test favorites-write -e class "$app.FieldRuntimeTest#storeFavoriteBeforeRestart" -e restartProbe true || failed=1
device shell am force-stop "$app"
run_test favorites-restart -e class "$app.FieldRuntimeTest#verifyFavoriteAfterRestart" -e restartProbe true || failed=1
fi

if selected editorial; then
run_test native-field-reader -e class "$app.FieldReaderTest" -e readerCapture true || failed=1
device pull "/sdcard/Android/data/$app/files/reader" "$results/" || failed=1
run_test editorial-photos -e class "$app.EditorialDeliveryTest#photographGuides" -e editorialCapture true || failed=1
run_test editorial-shelter-vectors -e class "$app.EditorialDeliveryTest#shelterVectorGuides" -e editorialCapture true || failed=1
device pull "/sdcard/Android/data/$app/files/editorial" "$results/" || failed=1
fi
if selected gpx; then
# A dedicated fresh emulator exercises a real stop/reopen boundary and local persistence.
# In the all-suite local mode isolate the fixture only on the already-verified disposable emulator.
device shell pm clear "$app" | grep -q Success || exit 1
if run_test gpx-store -e class "$app.EditorialDeliveryTest#externalGpxAfterReopening" -e gpxCapture store; then
    device shell am force-stop "$app"
    run_test gpx-reopen -e class "$app.EditorialDeliveryTest#externalGpxAfterReopening" -e gpxCapture reopen || failed=1
    device pull "/sdcard/Android/data/$app/files/editorial" "$results/gpx-evidence" || failed=1
else
    failed=1
fi
fi
exit "$failed"
