package com.nuvio.tv.livetv.sports

/**
 * Whether Sports has anything to do: its page or games are on screen ([viewing]), Home has a
 * Sports row ([homeRow]), a score is pinned, or something is followed, reminded of or set for
 * score alerts. With Sports hidden from the menu there are no reminders or alerts, so follows
 * alone don't count.
 */
internal fun sportsWanted(viewing: Boolean, homeRow: Boolean, inMenu: Boolean, follows: SportsFollows, pinned: Boolean): Boolean =
    viewing || homeRow || pinned ||
        (inMenu && (!follows.isEmpty || follows.reminders.isNotEmpty() || follows.alertGames.isNotEmpty()))

/** The report line for leagues whose scores were left out of a round. */
internal fun sportsSkippedNote(sharedMissing: Boolean, usedMb: Long, maxMb: Long): String =
    if (sharedMissing) "Sports: the shared score files aren't available, so leagues you don't follow are read when you open them"
    else "Sports: memory nearly full ($usedMb of $maxMb MB), other leagues' scores put off for now"
