set -x
SDK="$ANDROID_HOME"; M="$SDK/cmdline-tools/latest/bin"
"$M/sdkmanager" --list 2>/dev/null | grep -E 'system-images;android-[0-9]+;(android-tv|google-tv);x86' | awk '{print $1}' | tee tv-images.txt
want="${IMG:-}"
for i in 'android-34;android-tv;x86' 'android-31;android-tv;x86' 'android-33;android-tv;x86_64' 'android-36;android-tv;x86_64'; do
  grep -qx "system-images;$i" tv-images.txt && { want="system-images;$i"; break; }
done
echo "$want" > image.txt
yes | "$M/sdkmanager" "$want" "emulator" "platform-tools" >/dev/null
export ANDROID_AVD_HOME="$HOME/.android/avd"; mkdir -p "$ANDROID_AVD_HOME"
echo no | "$M/avdmanager" create avd -n tv -k "$want" -d tv_1080p --force
printf 'hw.ramSize=3072\ndisk.dataPartition.size=8G\nhw.keyboard=yes\nhw.dPad=yes\n' >> "$HOME/.android/avd/tv.avd/config.ini"
nohup "$SDK/emulator/emulator" -avd tv -no-window -gpu swiftshader_indirect -no-audio -no-boot-anim -no-snapshot -memory 3072 -cores 4 > emulator.log 2>&1 &
A="$SDK/platform-tools/adb"
timeout 600 bash -c "until [ \"\$($A shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')\" = 1 ]; do sleep 3; done" || { tail -40 emulator.log; exit 1; }
$A shell settings put global window_animation_scale 0
$A shell settings put global transition_animation_scale 0
$A shell settings put global animator_duration_scale 0
$A shell settings put system screen_off_timeout 1800000
$A shell svc power stayon true
