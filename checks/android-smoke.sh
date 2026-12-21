#!/usr/bin/env bash
set -euo pipefail
export PATH="$ANDROID_HOME/emulator:$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"
image='system-images;android-34;google_apis;x86_64'
sdkmanager "$image" 'emulator' >/dev/null
echo no | avdmanager create avd -n batakTest --device pixel_6 --package "$image" --force
sudo chown "$(id -un)" /dev/kvm
emulator -avd batakTest -no-snapshot -no-window -no-audio -gpu swiftshader_indirect -no-boot-anim > /tmp/emulator-log 2>&1 &
pid=$!
trap 'adb logcat -b crash -d | tail -80 || true; tail -12 /tmp/emulator-log; kill "$pid" || true' EXIT
timeout 150 adb wait-for-device
timeout 150 bash -c 'until adb shell getprop sys.boot_completed | grep -q 1; do sleep 2;done'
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
