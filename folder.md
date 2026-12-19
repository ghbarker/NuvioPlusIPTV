# Keep the Home Live TV preview playing in collection folders

TV build comparison against dev `02c347cf7`.

Opening a collection removed the Home screen that owned the preview. Once the last view detached, the player could be released during folder loading. Returning to Home could then lose the channel.

## Reproduction and expected behavior

1. On Modern Home, start a channel preview or bring a playing preview over from the TV guide.
2. Open a collection folder and wait for its catalogs to load. Browse several items, then press Back.
3. The same channel should continue throughout. Check mute, the original preview timeout and Media Stop.
4. Open an item’s details. The shared preview should detach. Opening a folder without an existing preview should leave the folder unchanged.

## Test results

- Six HomePreviewTest cases passed on the JVM, including the Home and folder route boundary. Compiled the changed Kotlin files against the TV dependencies.
- An isolated API 36 Android TV navigation test played a local clip through ExoPlayer. Playback advanced from 2.77 s on Home to 5.08 s in the folder and 7.13 s back on Home. There was one media start, one attachment, no intermediate detach and three rendered first frames. Mute stayed on. Entering details detached once and restored volume.
- The test used a simplified playback controller. Real IPTV, a full app run, all folder layouts, and physical hardware remain unverified.

## Emulator captures

The captures isolate Home and folder routing using a local test pattern, ExoPlayer and simple page labels. The baseline models the former Home-only attachment. The candidate uses the shared preview host and a compact folder surface. These images show the handoff, not the full catalog layout.

### Home

![Home](home.png)

### Folder before

![Folder before](folder-before.png)

### Folder after

![Folder after](folder-after.png)

### Return to Home

![Return to Home](home-return.png)
