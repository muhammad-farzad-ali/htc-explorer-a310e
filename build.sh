#!/usr/bin/env bash
# Builds build/BedsideClock.apk using only the Android SDK build-tools + a JDK.
# No Gradle/AGP needed, which keeps it working for API 10 (Android 2.3.5).
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT"

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
BT="$(ls -d "$SDK"/build-tools/* 2>/dev/null | sort -V | tail -1)"
PLATFORMS="$(ls -d "$SDK"/platforms/android-* 2>/dev/null | sort -V)"
PLATFORM_JAR="$(echo "$PLATFORMS" | tail -1)/android.jar"

if [ -z "$BT" ] || [ ! -f "$PLATFORM_JAR" ]; then
    echo "Android SDK not found at $SDK" >&2
    exit 1
fi

if [ -n "${JAVA_HOME:-}" ]; then
    JAVAC="$JAVA_HOME/bin/javac"
    KEYTOOL="$JAVA_HOME/bin/keytool"
elif command -v javac >/dev/null 2>&1; then
    JAVAC="$(readlink -f "$(command -v javac)")"
    KEYTOOL="$(dirname "$JAVAC")/keytool"
else
    JDK="$(ls -d "$HOME"/tools/jdk-* 2>/dev/null | sort -V | tail -1 || true)"
    if [ -z "$JDK" ]; then
        echo "No JDK found (set JAVA_HOME)" >&2
        exit 1
    fi
    JAVAC="$JDK/bin/javac"
    KEYTOOL="$JDK/bin/keytool"
fi

export PATH="$(dirname "$JAVAC"):$PATH"

KEYSTORE="$HOME/.android/debug.keystore"
if [ ! -f "$KEYSTORE" ]; then
    mkdir -p "$HOME/.android"
    "$KEYTOOL" -genkeypair -keystore "$KEYSTORE" -storepass android -keypass android \
        -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
        -dname "CN=Android Debug,O=Android,C=US" >/dev/null
fi

rm -rf build
mkdir -p build/gen build/classes build/dex

echo "Resources..."
"$BT/aapt" package -f -m -J build/gen -M AndroidManifest.xml -S res \
    -I "$PLATFORM_JAR" -F build/base.apk \
    --min-sdk-version 10 --target-sdk-version 10

echo "Compiling..."
find src build/gen -name '*.java' > build/sources.txt
"$JAVAC" -source 8 -target 8 -Xlint:-options -Xlint:-deprecation \
    -bootclasspath "$PLATFORM_JAR" -d build/classes @build/sources.txt

echo "Dexing..."
"$BT/d8" --min-api 10 --lib "$PLATFORM_JAR" --output build/dex \
    $(find build/classes -name '*.class')

(cd build/dex && zip -q ../base.apk classes.dex)

echo "Aligning and signing..."
"$BT/zipalign" -f 4 build/base.apk build/aligned.apk
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass pass:android --key-pass pass:android \
    --min-sdk-version 10 --v1-signing-enabled true --v2-signing-enabled false \
    --out build/BedsideClock.apk build/aligned.apk

echo "Built: build/BedsideClock.apk"
