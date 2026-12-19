# Hide paused NuTube controls on Back before returning to NuTube Home

TV build comparison against dev `02c347cf7`.

Back dismissed the video dialog immediately, even when a paused video still had its transport controls on screen. That made it impossible to clear the controls and inspect the paused frame.

## Reproduction and expected behavior

1. Play a NuTube video, pause it and leave the transport controls visible.
2. Press Back once. The controls should disappear and the video should remain paused.
3. Press Back again. The player should close and return to NuTube Home.
4. Repeat from a channel or search result. Check that a visible options or comments panel receives Back first and ordinary playback still exits as before.

## Test results

- Three VideoPlayerLayoutTest cases passed on an API 36 Android TV emulator. The new test sends two Android Back key events to the dialog with NuTube’s Media3 controls. The first left playback paused with the controls hidden and no exit. The second called Home and Close once each.
- Compiled VideoPlayer.kt against the TV dependencies and current NuTube resources. Tests used an isolated dialog. The full signed-in Home feed and physical remotes remain unverified.

## Emulator captures

The comparison uses the NuTube PlayerView layout, a local clip, and actual Android Back events. A simple Home label stands in for the online feed. The before case closes on the first press. The after case calls the new handler.

### Paused

![Paused](paused.png)

### First Back before

![First Back before](back-before.png)

### First Back after

![First Back after](back-after.png)

### Second Back after

![Second Back after](second-back.png)
