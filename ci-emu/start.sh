SDK="$ANDROID_HOME"; A="$SDK/platform-tools/adb"
export ANDROID_AVD_HOME="$HOME/.android/avd"
nohup "$SDK/emulator/emulator" -avd tv -no-window -gpu swiftshader_indirect -feature -Vulkan -no-audio -no-boot-anim -no-snapshot -memory 3072 -cores 4 >> emulator.log 2>&1 &
timeout 600 bash -c "until [ \"\$($A shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')\" = 1 ]; do sleep 3; done" || { tail -40 emulator.log; exit 1; }
