package com.nuvio.tv.livetv.data

/** Measuring build only: which changes to the clear-out of old listings are on. All off: as measure4. */
internal object GuideClearSwitches {
    /** PR 605: a stored guide doesn't wait for its old listings to be deleted. */
    @Volatile var later = false
    /** No pause or low priority during an update while nothing is playing. */
    @Volatile var quick = false
    /** With [later]: clear out while the last guide is still being read. */
    @Volatile var early = false
    /** What an update replaces is deleted only after the whole update (turns [later] on too). */
    @Volatile var after = false
}
