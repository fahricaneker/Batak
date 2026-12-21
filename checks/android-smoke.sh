#!/usr/bin/env bash
set -euo pipefail
export PATH="$ANDROID_HOME/emulator:$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"
trap 'timeout 8 adb logcat -b crash -d | tail -80 || true' EXIT
adb shell input keyevent 82
adb shell wm size 1000x2000
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
app=com.fahricaneker.batak
adb shell am start -W -n "$app/.MainActivity"
sleep 3
initial=$(adb shell pidof "$app")
test -n "$initial"
for xy in '500 1018' '500 1894' '854 228' '500 410' '500 532' '500 1750' '500 1774' '272 938'; do
    adb shell input tap $xy
    sleep 1
    test "$(adb shell pidof "$app")" = "$initial"
done
adb shell dumpsys activity activities | grep -m1 -E 'topResumedActivity|mResumedActivity' || true
adb shell pidof "$app"
echo 'Activity survived navigation on API 34'
