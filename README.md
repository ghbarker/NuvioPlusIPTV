# Android TV bug report - Music exits when starting a track

**Affected build** 1.2.0-test.505316+beta.8 (200505316), Google TV Streamer on Android 14.

## Steps reported

1. Open Music.
2. Select a track to play and let Now Playing open.

**Expected** The track plays or the user can read a sign-in prompt and return to Music.

**Observed** The user reports repeated exits when trying to play a track and recalls a sign-in message. The report records this main-thread exception. The sequence does not establish whether a sign-in requirement triggered the crash.

```text
java.lang.ClassCastException: com.liskovsoft.youtubeapi.next.v2.impl.c cannot be cast to e.d
    at d.n.a(SourceFile:133)
    at com.nuvio.tv.music.MusicNowPlayingScreenKt.MusicNowPlayingScreen(SourceFile:1138)
```

## Verification

A nearby release mapping identifies the failing method and cast target as AndroidX Compose Back handling. Confirmation requires the exact build mapping or a repeat on the affected build. The candidate at `d3f738e90` removes those calls from Now Playing. Three runs of an isolated Android TV emulator test passed with simulated loading, sign-in and playing states, nested Back presses and reopening. Real track playback on the affected device remains to be checked.
