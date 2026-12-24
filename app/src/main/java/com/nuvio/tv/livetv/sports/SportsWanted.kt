package com.nuvio.tv.livetv.sports

/**
 * Whether Sports has anything to do: its page or games are on screen ([viewing]), Home has a
 * Sports row ([homeRow]), the launcher's home screen
 * shows the Sports row ([launcherRow]: Google TV and the like), a score is pinned, or something is followed, reminded of or set for
 * score alerts. With Sports hidden from the menu there are no reminders or alerts, so follows
 * alone don't count.
 */
internal fun sportsWanted(
    viewing: Boolean, homeRow: Boolean, launcherRow: Boolean, inMenu: Boolean, follows: SportsFollows, pinned: Boolean
): Boolean =
    viewing || homeRow || launcherRow || pinned ||
        (inMenu && (!follows.isEmpty || follows.reminders.isNotEmpty() || follows.alertGames.isNotEmpty()))
