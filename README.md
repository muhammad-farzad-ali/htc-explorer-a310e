# HTC Explorer A310e — Bedside Clock

A tiny fullscreen night clock for the HTC Explorer A310e (Android 2.3.5, API 10).

- Landscape fullscreen layout
- Big `HH:MM` (follows the system 12/24-hour setting) with date underneath
- Warm orange on black, low brightness by default
- Shows over the lock screen (`FLAG_SHOW_WHEN_LOCKED`) — no need to disable
  the HTC lock screen; it stays active as a fallback when the clock is exited
- Keeps the screen on (`FLAG_KEEP_SCREEN_ON`)
- Tap the clock for brightness `−` / `+` and rotation controls (auto-hide after 5 s)
- Rotate icon cycles the clock through 360° → 90° → 180° → 270°
  (persisted across restarts)
- Starts automatically on boot (also over the lock screen)
- Back or Home leaves the clock and returns to the lock screen / home screen

Built without Gradle: just the Android SDK build-tools and a JDK. The APK is
about 17 KB and targets API 10, so it runs comfortably on the Explorer.

## Build

```sh
./build.sh
# -> build/BedsideClock.apk
```

Override the SDK/JDK locations with `ANDROID_HOME` and `JAVA_HOME` if needed
(defaults: `~/Android/Sdk` and `~/tools/jdk-*`).

## Install & configure the phone

```sh
./setup-device.sh
```

This installs the APK, syncs the phone clock from the laptop and writes it to
the hardware RTC (so the time survives reboots), sets brightness to 25 with
manual mode, turns on airplane mode / Wi-Fi off, enables "stay awake while
plugged in", and reboots the phone so the clock starts automatically.

Manual install only:

```sh
~/Android/Sdk/platform-tools/adb install -r build/BedsideClock.apk
```

## Debloat

```sh
./debloat.sh            # disable 105 preloaded apps/services
./debloat.sh --restore  # re-enable the same packages
```

Disabled: preloaded games/regional apps (NDTV Cricket, Saavn, Asphalt, UNO,
eBuddy, Bollywood Hungama, ...), Google apps/sync/GSF, HTC social/Hub/OTA/
telemetry/setup apps, HTC media apps and widgets, stock apps not needed on a
clock (Browser, Camera, Gallery, Music, FM, Mail, Calendar, Contacts UI,
Dialer, Messages, Calculator, TTS, VPN, STK, live wallpapers, ...).

Kept: Bedside Clock, SystemUI, Settings + settings providers, HTC launcher and
lock screen, core telephony/contacts/media/download providers, HTC IME,
HTC World Clock (alarms), HTC clock widget, Connect-to-PC (USB/adb), Superuser.

System APKs remain in `/system/app`; `pm disable` removes them from the launcher/
app list and stops them from running, and `--restore` brings them back.

## Current phone state

- Bedside Clock is the active foreground activity, on top of the lock screen
- Screen brightness override: 25/255 (adjust by tapping the clock, then `−`/`+`)
- Airplane mode on, Wi-Fi off
- Time zone: Asia/Karachi; clock synced from the laptop and saved to RTC
- Battery: keep it plugged in. For long-term 24/7 use, a timer/smart plug that
  charges a few hours a day is gentler on the 2011 battery than constant 100%.

## Notes

- If the battery is ever removed or fully drained, the RTC may reset; re-run
  `setup-device.sh` (or just the `busybox date`/`hwclock -w` lines) to restore
  the time.
- `adb shell` on this phone runs as root and includes `busybox` and `sqlite3`,
  which is what makes the scripted setup possible.
