# HTC Explorer A310e — Bedside Clock

A tiny fullscreen night clock for the HTC Explorer A310e (Android 2.3.5, API 10).

- Big `HH:MM` (follows the system 12/24-hour setting) with date underneath
- Warm orange on black, low brightness by default
- Shows over the lock screen (`FLAG_SHOW_WHEN_LOCKED`)
- Keeps the screen on (`FLAG_KEEP_SCREEN_ON`)
- Tap the clock for brightness `−` / `+` controls (auto-hide after 5 s)
- Starts automatically on boot
- Back or Home leaves the clock

Built without Gradle: just the Android SDK build-tools and a JDK.

## Build

```sh
./build.sh
# -> build/BedsideClock.apk
```

Override the SDK/JDK locations with `ANDROID_HOME` and `JAVA_HOME` if needed
(defaults: `~/Android/Sdk` and `~/tools/jdk-*`).

## Install

```sh
~/Android/Sdk/platform-tools/adb install -r build/BedsideClock.apk
```

## Device setup (recommended, done once)

The phone is rooted, so settings can be adjusted directly over adb.
See `setup-device.sh` (installs the APK and configures the phone as a
dedicated bedside clock).
