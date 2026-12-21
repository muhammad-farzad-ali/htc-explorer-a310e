#!/usr/bin/env bash
# Disables preloaded bloatware and apps not needed on a dedicated bedside clock.
# System apps stay signed on /system; disabling hides them and stops them from
# running. Use --restore to re-enable the same packages.
set -euo pipefail

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
ADB="$SDK/platform-tools/adb"

# Preloaded games / carrier and regional apps
PACKAGES="
com.bollywoodhungama
com.gameloft.android.BFLL.GloftUNOG.EN
com.gameloft.android.GloftASP6
com.gameloft.android.GloftCRKT
com.july.ndtv
com.robo.ndtv.cricket
com.saavn.android
com.ebuddy.android.xms
com.futuredial
" # end regional

# Google apps, sync and services (unused offline)
PACKAGES="$PACKAGES
com.android.vending
com.android.vending.updater
com.google.android.apps.maps
com.google.android.apps.uploader
com.google.android.gm
com.google.android.googlequicksearchbox
com.google.android.gsf
com.google.android.location
com.google.android.partnersetup
com.google.android.street
com.google.android.syncadapters.calendar
com.google.android.syncadapters.contacts
com.google.android.talk
com.google.android.voicesearch
com.google.android.youtube
"

# HTC online services, social, OTA, telemetry and setup bloat
PACKAGES="$PACKAGES
com.htc.socialnetwork.facebook
com.htc.friendstream
com.htc.FriendStreamWidget
com.htc.recommend
com.htc.recommend.widget
com.htc.wdm
com.htc.wotaproviders
com.htc.htchubsyncprovider
com.htc.opensense
com.htc.skinscanner
com.htc.htcCOTAClient
com.android.updater
com.htc.UpgradeSetup
com.android.setupwizard
com.htc.android.htcsetupwizard
com.htc.CustomizationSetup
com.htc.usagemonitor
com.htc.reportagent
com.htc.feedback
com.htc.cs
com.htc.resetnotify
com.htc.cspeoplesync
com.htc.settings.accountsync
com.htc.android.qxdm2sd
com.htc.demoflopackageinstaller
com.htc.dcs.service.utility
com.htc.htcMessageUploader
com.htc.messagecs
com.htc.appsharing
com.htc.OnlineAssetDetails
com.htc.providers.uploads
com.htc.android.locationpicker
com.htc.htclocationservice
com.htc.sdm
com.htc.android.quicklookup
com.htc.lmw
com.android.CSDFunctionG
com.android.restartapp
com.android.providers.htcCheckin
com.android.providers.downloads.ui
"

# HTC media apps, widgets and bundled tools
PACKAGES="$PACKAGES
com.htc.AddProgramWidget
com.htc.album
com.htc.calendar
com.htc.flashlight
com.htc.flashliteplugin
com.htc.fm
com.htc.htccalendarwidgets
com.htc.htccompressviewer
com.htc.htccontactwidgets
com.htc.htcmailwidgets
com.htc.htcmsgwidgets
com.htc.htcsettingwidgets
com.htc.music
com.htc.MusicWidget
com.htc.musicmarkeditems
com.htc.mysketcher
com.htc.quicklaunchwidget
com.htc.sdcardwizard
com.htc.soundrecorder
com.htc.streamplayer
com.htc.taskmanager
com.htc.video
com.htc.Weather
com.htc.weather.agent
com.htc.WeatherWallpaper
com.htc.WeatherWidget
com.htc.WifiRouter
com.htc.android.mail
"

# Stock apps that are not needed on a clock-only phone
PACKAGES="$PACKAGES
com.android.browser
com.android.calculator2
com.android.camera
com.android.htmlviewer
com.android.htccontacts
com.android.htcdialer
com.android.mms
com.android.stk
com.android.server.vpn
com.android.wallpaper.livepicker
android.tts
com.svox.pico
com.murasu.IndicInputMethods
"

MODE="disable"
if [ "${1:-}" = "--restore" ]; then
    MODE="enable"
fi

SERIAL="$("$ADB" devices | awk 'NR > 1 && $2 == "device" { print $1; exit }')"
if [ -z "$SERIAL" ]; then
    echo "No adb device found" >&2
    exit 1
fi
a() { "$ADB" -s "$SERIAL" "$@"; }

for pkg in $PACKAGES; do
    a shell "pm $MODE $pkg" >/dev/null 2>&1 || true
done

echo "$MODE done. Disabled packages:"
a shell 'pm list packages -d' | sed 's/package://' | tr -d '\r' | sort
