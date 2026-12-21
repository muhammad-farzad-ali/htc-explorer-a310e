#!/usr/bin/env bash
# Configures the HTC Explorer (rooted, adb shell runs as root) as a
# dedicated bedside clock. Reboots the phone at the end.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
ADB="$SDK/platform-tools/adb"
APK="$ROOT/build/BedsideClock.apk"

if [ ! -f "$APK" ]; then
    echo "Missing $APK - run ./build.sh first" >&2
    exit 1
fi

SERIAL="$("$ADB" devices | awk 'NR > 1 && $2 == "device" { print $1; exit }')"
if [ -z "$SERIAL" ]; then
    echo "No adb device found" >&2
    exit 1
fi

a() { "$ADB" -s "$SERIAL" "$@"; }

echo "Installing BedsideClock on $SERIAL..."
a install -r "$APK"

echo "Syncing phone clock from this laptop and writing it to the RTC..."
EPOCH="$(date +%s)"
a shell "busybox date -u -s '@$EPOCH' && busybox hwclock -w"

echo "Applying bedside settings..."
DB=/data/data/com.android.providers.settings/databases/settings.db
set_system() {
    a shell "sqlite3 $DB \"update system set value='$2' where name='$1';\""
}
set_secure() {
    a shell "sqlite3 $DB \"update secure set value='$2' where name='$1';\""
}
set_system screen_brightness 25
set_system screen_brightness_mode 0
set_system stay_on_while_plugged_in 1
set_system airplane_mode_on 1
set_secure wifi_on 0

echo "Rebooting..."
a reboot || true
sleep 5
for _ in $(seq 1 60); do
    if "$ADB" devices | grep -q "^$SERIAL.*device$"; then
        booted="$(a shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)"
        if [ "$booted" = "1" ]; then
            break
        fi
    fi
    sleep 3
done

# The boot receiver runs a few seconds after boot completes.
for _ in $(seq 1 20); do
    if a shell 'dumpsys window | grep mCurrentFocus' 2>/dev/null | grep -q bedsideclock; then
        break
    fi
    sleep 2
done

echo "Done. Phone should now show the clock (also over the lock screen)."
