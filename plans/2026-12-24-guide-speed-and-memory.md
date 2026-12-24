# Guide Speed and Memory Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make guide updates faster and lighter on memory, keeping only changes that show a gain on a real TV.

**Architecture:** Measure first, then make five small changes, each its own PR: memory limits, less waiting on clean-up, less unzipping and title checking, two downloads at once, and re-reading only the channels that are missing. Everything else from the first plan is parked with a number that would bring it back.

**Tech Stack:** Kotlin, Android SQLite, `XmlPullParser`, coroutines, OkHttp; JUnit 4, Robolectric, mockk, MockWebServer.

**Spec:** "EPG Speed & RAM Optimization Implementation Plan" (the first version, pasted in chat 2026-12-24) and its review. Where they differ, this plan wins.

## Global Constraints

- Repo `homelessbrian/NuvioPlusIPTV`, base `dev`. **Start after the guide fixes now in CI are merged**: they change the same four files. Line numbers below are from `8a4084a5`; find code by name.
- `minSdk` 24. No new dependencies. No database version change in Tasks 1–6.
- Never more than one download at a time per host. Stalker and add-on guides never run beside each other.
- Matching results, time shifts, Past Shows Kept, Assign EPG and the "kept the stored guide" check must behave as before.
- No AI attribution in commits or PRs. PRs only, no issues. Maintainer edits off. CONTRIBUTING box blank.
- Reports and measurements never include guide links, logins or playlist names.
- Test command: `bash gradlew :app:testFullDebugUnitTest --tests "<class>"`; the full suite runs in the fork's CI on a `ci/…` branch before each PR.

## Review Focus

1. **A download stops being "same as before" by mistake:** a re-zipped but unchanged guide may be read again, but a changed guide must never be skipped. (Task 4)
2. **Storage nearly full:** delaying clean-up must not leave several guides' old listings on disk at once. (Task 3)
3. **One of two downloads fails or the update is cancelled:** the other finishes or stops cleanly, and each guide keeps its own error. (Task 5)
4. **A guide file changes between the first read and the recovery read:** the whole file must be read, not just the missing channels. (Task 6)
5. **The recovery read fails part-way:** listings already stored from that guide stay. (Task 6)

## Files

| File (`app/src/main/java/com/nuvio/tv/livetv/data/`) | Change |
|---|---|
| `GuideRangeCache.kt` | cache limits by memory size (Task 2) |
| `EpgDatabase.kt` | clean-up timing (Task 3), partial save (Task 6) |
| `DownloadContent.kt` | skip needless unzipping (Task 4) |
| `GuideDownloads.kt` (new) | which downloads may run together (Task 5) |
| `LiveTvRepository.kt` | callers of the above |

Tests go in `app/src/test/java/com/nuvio/tv/livetv/data/`.

---

### Task 1: Baseline on a real TV

Kept on a local branch, `local/guide-measure`. Not a PR.

**Files:** Modify `EpgDatabase.kt` (`SourceWriter.finish`), `LiveTvRepository.kt` (`download`, `showStoredGuide`, `buildProgramsInner`).

**Interfaces:** Produces these lines in the Live TV report, used by every later task:
- `Guide timing: compare <ms>` around `DownloadContent.compare`
- `Guide timing: old listings removed <ms>` around `purgeDead()` in `finish`
- `Guide timing: past shows carried over <ms>` around `carryPastShows` in `finish`
- `Guide timing: now and next <ms> for <n> channels` around the all-channel `browsingNowNext` read in `showStoredGuide`
- `Guide timing: automatic matches loaded <ms>` around `guideDb.autoMatches()` in `showStoredGuide`
- `Guide timing: applyGuide <ms>` around `guideDb.applyGuide`
- `Guide timing: peak heap <MB>`, sampled every 250 ms while `buildProgramsInner` runs

The report already gives download time, read-and-store time per guide, memory after each guide, matching and storage time, and `read again` lines.

- [ ] **Step 1:** Add the seven lines.
- [ ] **Step 2:** Build and install on the TV. Note the device, Android version, heap size, number of channels and guides, and total guide size.
- [ ] **Step 3:** Record three runs of each, and use the middle value: cold start with a stored guide; Update now with nothing changed; Update now with new guide content.
- [ ] **Step 4:** Save the figures as a table in `docs/superpowers/plans/guide-baseline.md`, on the local branch only.
- [ ] **Step 5:** Decide what goes ahead:

| Task | Go ahead if |
|---|---|
| 2 | peak heap is over 70% of the maximum, or the guide cache holds over 15,000 shows |
| 3 | old listings take over 2 s to remove |
| 4 | compare takes over 2 s, or a Stalker or add-on guide is in use |
| 5 | there are two or more guides on different hosts, and downloads take over 10 s |
| 6 | `read again` appears in a normal update |

Each PR repeats the same runs with its change. **Drop a change that saves less than 10% of the figure it targets.**

---

### Task 2: Smaller guide cache and less memory held during an update

**Files:** Modify `GuideRangeCache.kt`, `LiveTvRepository.kt` (`guidePrefetchLimit`, `guideRangeCache`, `buildProgramsInner`). Test: `GuideRangeCacheTest.kt`, `GuideRefreshRepositoryTest.kt`.

**Interfaces:** Produces `internal data class GuideCacheLimits(val channels: Int, val programs: Int, val prefetch: Int)` and `internal fun guideCacheLimits(heapMb: Long, lowRam: Boolean): GuideCacheLimits`, in `GuideRangeCache.kt`.

- [ ] **Step 1: Write the failing tests**

```kotlin
@Test fun `cache limits follow the memory there is`() {
    assertEquals(GuideCacheLimits(64, 6_000, 128), guideCacheLimits(256, lowRam = true))
    assertEquals(GuideCacheLimits(128, 15_000, 128), guideCacheLimits(512, lowRam = false))
    assertEquals(GuideCacheLimits(400, 80_000, 400), guideCacheLimits(768, lowRam = false))
}
```

In `GuideRefreshRepositoryTest`, `offScreenListingsAreLetGoBeforeAGuideIsRead`: update with `forceEpg = true`, then assert the report line `Guide: off-screen listings let go` comes before the first line containing `read and stored in`.

- [ ] **Step 2:** Run both classes. Expected: compile error for `guideCacheLimits`; the second test fails once that exists.
- [ ] **Step 3:** Implement `guideCacheLimits` (`lowRam` first, then `heapMb <= 512`, then the rest). Build the cache and the prefetch limit from one call with `MemoryBudget.heapMb` and `isLowRamTier`. Prefetch must drop to 128 along with the cache, or it reads channels ahead only to throw them away.
- [ ] **Step 4:** In `buildProgramsInner`, just before the loop over `targets` that calls `readGuide`, call the existing `releaseOffScreenGuide()` and add the report line. It must come after the early returns, so a skipped update releases nothing.
- [ ] **Step 5:** Run both classes. Expected: PASS.
- [ ] **Step 6: On the TV:** hold Down through 300 channels, then page a day ahead and back. If rows go blank more often than on the baseline build, raise the middle size to 200 channels / 30,000 shows and measure again.
- [ ] **Step 7:** Commit: `TV Guide: keep fewer browsed listings in memory on 512 MB devices`

---

### Task 3: Don't wait for old listings to be removed

Only the clean-up in `finish()` moves to the background. The one that runs before each guide is read stays, so at most one guide's old listings are ever left waiting, as today. This saves the wait after the **last** guide, which is all of it for people with one guide.

**Files:** Modify `EpgDatabase.kt` (`SourceWriter.finish`, near `clearUpLater`), `LiveTvRepository.kt` (`buildProgramsInner`). Test: `EpgSourceWriterTest.kt`.

**Interfaces:** Produces `fun clearUpSoon()` (public wrapper for `clearUpLater()`) and `internal fun clearUpNow()` (runs `purgeDead()` on the calling thread; for tests).

- [ ] **Step 1: Write the failing tests** in `EpgSourceWriterTest`, using its `seedLive()`, `program()`, `channels()` and `scalar()`:

```kotlin
@Test fun `a finished read leaves removing the old listings for later`() {
    val old = seedLive()
    database.startSource(source).apply { add(xid, listOf(program(500)), { false }); finish("next", channels(), setOf(xid)) }
    assertEquals(old.size.toLong(), scalar("SELECT COUNT(*) FROM listings WHERE gid IN (SELECT gid FROM guide_ch WHERE state = 3)"))
    assertEquals(listOf(program(500)), database.channelRange(channel, -1, Long.MAX_VALUE))
    database.clearUpNow()
    assertEquals(1L, scalar("SELECT COUNT(*) FROM listings"))
}

@Test fun `the next guide read clears what the last one left`() {
    seedLive()
    database.startSource(source).apply { add(xid, listOf(program(500)), { false }); finish("next", channels(), setOf(xid)) }
    database.startSource("other").abort()
    assertEquals(0L, scalar("SELECT COUNT(*) FROM guide_ch WHERE state = 3"))
}
```

- [ ] **Step 2:** Run the class. Expected: compile error for `clearUpNow`; with it added, the first test fails with 0 old rows.
- [ ] **Step 3:** Remove `purgeDead()` from `finish()` only. Leave it in the writer's `init` and in `abort()`.
- [ ] **Step 4:** In `buildProgramsInner`, call `guideDb.clearUpSoon()` in a `finally` around the reading and matching, because the "kept the stored guide" and low-memory exits never reach `applyGuide`.
- [ ] **Step 5:** Have the test helper `assertClean()` call `clearUpNow()` first. Change no other existing assertion; if one fails, stop and find out why.
- [ ] **Step 6:** Run `EpgSourceWriterTest`, `EpgGuideReadTest` and `EpgWorkingSetTest`. Expected: PASS.
- [ ] **Step 7:** Commit: `TV Guide: show the new guide before removing the old listings`

---

### Task 4: Less unzipping and quicker title checks

**Files:** Modify `DownloadContent.kt` (`compare`), `LiveTvRepository.kt` (`downloadStalkerGuide`, `downloadAddonGuide`, `sameDecoded`, `openMaybeGzip`, `isPlaceholder`, `isPlaceholderTitle`). Test: `DownloadContentTest.kt`, `StalkerGuideStorageTest.kt`, new `PlaceholderTitleTest.kt`.

**Interfaces:** `DownloadContent.compare` and `LiveTvRepository.isPlaceholderTitle(title: String): Boolean` keep their signatures. `Comparison(false, null)` now also means "clearly different size, not unzipped"; the parser's `observe()` records the content fingerprint later, as it already does.

- [ ] **Step 1: Write the failing tests**

```kotlin
@Test fun `zipped downloads of clearly different size are changed without unzipping`() = files { directory ->
    // Not real gzip data: unzipping either file would throw.
    fun zipped(size: Int) = ByteArray(size).also { it[0] = 0x1f; it[1] = 0x8b.toByte() }
    val previous = directory.resolve("guide.xml").apply { writeBytes(zipped(10_000)) }
    val candidate = directory.resolve("next.tmp").apply { writeBytes(zipped(10_200)) }
    assertEquals(DownloadContent.Comparison(false, null), DownloadContent.compare(previous, candidate))
}
```

Also in `DownloadContentTest`:
- `a changed guide of almost the same size is still found`: two gzipped guides whose sizes differ by under 1% and whose text differs give `same == false`.
- Move the existing repacking test to a guide whose two packings are within 1%, and assert that in the test. Add `a guide repacked to a very different size is read again`, expecting `same == false`. This is the accepted cost of the shortcut.

`PlaceholderTitleTest`: every title below is a placeholder as written, in capitals, with a final `.`, and with spaces around it; `News`, `Programming Tonight`, `TBA Live`, `No information..` and an empty title are not.

> programming, program, programme, no information, no info, no program information, no programme information, to be announced, tba, tbd, n/a, na, off air, no data, no epg, not available, information not available, regular programming, scheduled programming, paid programming, coming soon, no program guide available

- [ ] **Step 2:** Run both. Expected: the size test throws. `PlaceholderTitleTest` passes already: it holds today's behaviour in place while the code changes.
- [ ] **Step 3:** In `compare`, after the identical-bytes check: when `candidateDecoded == null`, both files are zipped, and `abs(old - new) * 100 > old`, return `Comparison(false, null)`. Plain downloads keep their fingerprint from the download.
- [ ] **Step 4:** Replace the placeholder pattern with a set of those 22 titles (trim, lowercase, drop one final `.`). Remove `placeholderCache`, which can hold 50,000 titles.
- [ ] **Step 5:** Stalker and add-on guides: write through `fastGzip` and a `DigestOutputStream` on the unzipped side, then use `DownloadContent.compare(file, tmp, fingerprint)` in place of `sameDecoded`, and `remember` the result after saving. Finish the digest only after the zip stream is closed. In `downloadAddonGuide`, start a new digest for the retry at the add-on's new address. Delete `sameDecoded` if nothing else uses it.
- [ ] **Step 6:** `openMaybeGzip`: give the outer `BufferedInputStream` a 64 KB buffer.
- [ ] **Step 7:** In `StalkerGuideStorageTest`, add `the same portal guide twice counts as unchanged` and `one changed title counts as changed`.
- [ ] **Step 8:** Run all three classes and `LiveTvDownloadContentTest`. Expected: PASS.
- [ ] **Step 9:** Commit as two commits: `TV Guide: don't unzip a download that clearly changed` and `TV Guide: check placeholder titles without a large cache`

---

### Task 5: Two guide downloads at once

**Files:** Create `GuideDownloads.kt`. Modify `LiveTvRepository.kt` (the `for (target in epgTargets)` loop). Test: new `GuideDownloadsTest.kt`, `GuideRefreshRepositoryTest.kt`.

**Interfaces:** Produces:

```kotlin
/** Runs [block] for every target: up to [limit] at once, and never two with the same [laneOf]. */
internal suspend fun <T> runGuideDownloads(
    targets: List<T>, limit: Int, laneOf: (T) -> String,
    block: suspend (target: T, showsProgress: () -> Boolean) -> Unit
)
/** The guide's host in lowercase; "portal" for `stalker:` and `addon:` links; "file" for anything without a host. */
internal fun guideLane(url: String): String
```

`showsProgress` is true only for the running download that started first, so the status text doesn't jump between two guides.

- [ ] **Step 1: Write the failing tests** in `GuideDownloadsTest`, with `CompletableDeferred` gates and no sleeps:
  - `different hosts overlap and the same host never does`: targets a1, a2, b1 with limit 2; b1 starts while a1 is held, a2 only after a1 ends.
  - `never more than the limit at once`: four hosts, limit 2, highest count running is 2.
  - `a blocked host doesn't hold a place another host could use`: a1, a2, b1 as above; assert b1 starts before a1 ends.
  - `cancelling stops every download`: both blocks see `CancellationException`, and nothing new starts.
  - `only the oldest running download shows progress`.
  - `guideLane`: `http://A.example/x` and `https://a.example:8080/y` share a lane; `stalker:1` and `addon:2` share `portal`.
- [ ] **Step 2:** Run the class. Expected: compile error.
- [ ] **Step 3:** Implement: group targets by lane, run lanes side by side under a `Semaphore(limit)`, and take the permit per download, not per lane.
- [ ] **Step 4:** Move the loop body into `private suspend fun downloadGuideTarget(...)`, unchanged except for these points:
  - failures stay caught per target and `CancellationException` is rethrown
  - `changed` becomes an `AtomicBoolean`
  - `waitForUpdateWindow(automatic)` stays the first call
  - status messages are set only while `showsProgress()` is true
- [ ] **Step 5:** Use limit 2, or 1 when `MemoryBudget.isLowRamTier`, `BackgroundWork.nuvioPlaying.value` or `BackgroundWork.liveHold.value` is true at the start. Many providers count a guide download as a connection while a channel plays.
- [ ] **Step 6:** In `GuideRefreshRepositoryTest`, add `oneFailedGuideKeepsItsErrorAndTheOtherIsStored`: two servers, one answering 500. Assert `lastError` is set on that guide only and the other's listings are stored.
- [ ] **Step 7:** Run both classes. Expected: PASS.
- [ ] **Step 8: On the TV:** update with guides from two hosts, first idle, then with a channel playing. Playback must not stall.
- [ ] **Step 9:** Commit: `TV Guide: download guides from two servers at once`

---

### Task 6: Re-read only the channels that are missing

The most valuable change if `read again` shows up in the baseline, and the easiest to get wrong. Do it last.

Today, when a channel now needs listings that were only counted, the whole guide is read and stored again. This stores just those guide channels and leaves the rest of the guide alone.

**Files:** Modify `EpgDatabase.kt` (`startSource`, `SourceWriter`), `LiveTvRepository.kt` (`readGuide` and the `again` block). Test: `EpgSourceWriterTest.kt`, `GuideRefreshRepositoryTest.kt`.

**Interfaces:** Produces `fun startSource(src: String, only: Set<String>? = null): SourceWriter`. With `only` set, `finish()`:
- replaces only the rows of `guide_ch` whose `xid` is in `only`: links move, old rows become `DEAD`, new ones `LIVE`
- leaves `guide_src` (stamp, `made`, `listed`) and `guide_src_channels` alone
- returns `StagedMeta` for those ids only

`only = null` behaves exactly as now.

- [ ] **Step 1: Write the failing tests**
  - `a partial read replaces only its own guide channels` (writer): store `a` with rows and `b` with `keepRows = false`. Then `startSource(src, only = setOf("b"))`, add `b`, finish. Give `a` a show from yesterday, inside Past Shows Kept, that the file no longer has. Assert `a` has the same listings **and the same gid**, `b` has rows and is live, and the stamp and channel list haven't changed.
  - `an aborted partial read changes nothing` (writer): the same start, but `abort()`. Assert `a` is unchanged and `b` is still counted only.
  - `aPickThatWasOnlyCountedIsReadWithoutTheRest` (repository): the report has `Guide recovery: read 1 of 40 channels`, both channels have listings, and other channels' gids are unchanged.
  - `aFileThatChangedIsReadInFull` (repository): change the file's modified time between the two reads. Assert the full read runs and the recovery line above is absent.
- [ ] **Step 2:** Run both classes. Expected: compile error for `only`.
- [ ] **Step 3:** Add `only` to `SourceWriter` and limit the `old` query, the `DEAD` update and the metadata writes as above. `carryPastShows` works from `old`, so it then covers only those channels too; don't skip it, as a counted-only channel can still have past shows waiting to be cleaned up. Keep `putRevision`, since listings do change.
- [ ] **Step 4:** Have the `again` block collect ids, `LinkedHashMap<String, MutableSet<String>>`, instead of a count.
- [ ] **Step 5:** Use the partial read only when `previous.matchStamp` equals the current `fileVersion`. That already rules out changed files, broken files and guides without a channel list; those take today's full read. `selectChannels` returns the missing ids.
- [ ] **Step 6:** Merge the result: `previous.meta + partial`, with hits and icons from `previous`. If the partial read fails for any reason, abort it and do today's full read. Keep the existing memory checks before it.
- [ ] **Step 7:** Run both classes, `EpgGuideReadTest` and `EpgWorkingSetTest`. Expected: PASS.
- [ ] **Step 8: On the TV:** in Assign EPG, pick a guide channel nothing used before, then update. Check that channel, three others, and yesterday's shows.
- [ ] **Step 9:** Commit: `TV Guide: read only the missing channels again`

---

## Parked: do only if the baseline shows it

| Idea | Bring it back if | How, if so |
|---|---|---|
| Load automatic matches after the guide appears | loading takes over 300 ms at startup | Load in the background straight away, not when Assign EPG opens. The half-empty-guide check, time shifts, missing-listings check, Stalker listings and Assign EPG must wait for it; an empty list must never stand for "not loaded". |
| Quicker `carryPastShows` | it takes over 1 s | First add `AND start < ?` (the same end time as `stop <= ?`) to its query for the old shows. The index there today can then skip the future shows, with no database change. |
| `(gid, start, stop)` index | now and next takes over 1 s for all channels, or `carryPastShows` still does after the row above | Lets SQLite skip shows that have ended without opening their rows. Replaces `listings_gid_start`; needs a database version change, so measure the upgrade on a full-size guide too. |
| Removing `intern()` | a CPU profile gives it over 15% of read time | Only for shows written straight to the database. |
| SQLite settings | `applyGuide` plus storing takes over 30% of the update | Only `wal_autocheckpoint`, set with `rawQuery` on the writing connection. |
| Hand-written parser and name matching | a CPU profile gives title, year, episode or name patterns over 15% of read time | One pattern at a time, compared with the old result over a full real guide. |
| "Back to automatic" name lookup (`applyEpgChangesQuick`) | it takes over 1 s | Index the changed channels by id and name, then go through each guide's list once. |
| Streaming `epg_logos.json` | the file is over 5 MB | `JsonReader`/`JsonWriter`, saved to a side file first. |

## Dropped from the first plan

- **Matching as each guide finishes:** most of each guide's data is already dropped after its read.
- **Three downloads at once:** two gets most of the gain with less risk of connection limits.
- **Time shift inside the parser:** the bug it fixed is handled by `fix/tv-guide-shift-window`.
- **Computing the guide stamps once per update:** they come from small files, with nothing to suggest they're slow.

## Order and PRs

**Chosen way to build it (2026-12-24):** every task in one session with superpowers:executing-plans, then one fresh review of the whole branch at the end.

Tasks 2 to 6 are one PR each, in that order. Each PR gives the device, the before and after figures, and what wasn't tested. Task 5 needs a second device before its PR.
