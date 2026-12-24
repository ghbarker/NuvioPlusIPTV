package com.nuvio.tv.livetv.sports

import com.nuvio.tv.livetv.home.LiveTvLauncherRows
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SportsWantedTest {
    private val nothing = SportsFollows()

    private fun wanted(
        viewing: Boolean = false, homeRow: Boolean = false, inMenu: Boolean = true,
        follows: SportsFollows = nothing, pinned: Boolean = false, launcherRow: Boolean = false
    ) = sportsWanted(viewing, homeRow, launcherRow, inMenu, follows, pinned)

    @Test fun nothingFollowedAndNotOpenedWaits() {
        assertFalse(wanted())
        assertFalse(wanted(follows = nothing.copy(setUp = true)))
    }

    @Test fun openingItOrAHomeRowOrAPinnedScoreStartsIt() {
        assertTrue(wanted(viewing = true))
        assertTrue(wanted(homeRow = true))
        assertTrue(wanted(pinned = true))
        assertTrue(wanted(viewing = true, inMenu = false))
    }

    @Test fun aSportsRowOnTheLaunchersHomeScreenStartsIt() {
        assertTrue(wanted(launcherRow = true))
        assertTrue(wanted(launcherRow = true, inMenu = false))
        assertTrue(LiveTvLauncherRows.showsRow({ 7L }) { it == 7L })
    }

    @Test fun aLauncherRowThatIsNotShownDoesNot() {
        // Never made (Fire TV has no such rows), switched off in the launcher, gone, or unreadable.
        assertFalse(LiveTvLauncherRows.showsRow({ -1L }) { true })
        assertFalse(LiveTvLauncherRows.showsRow({ 7L }) { false })
        assertFalse(LiveTvLauncherRows.showsRow({ 7L }) { null })
        assertFalse(LiveTvLauncherRows.showsRow({ 7L }) { error("no TV provider") })
    }

    @Test fun anythingFollowedRemindedOrAlertedStartsIt() {
        listOf(
            nothing.copy(teams = listOf(FollowedTeam("nfl", "1", "Team", "T", null, null))),
            nothing.copy(leagues = setOf("nfl")),
            nothing.copy(words = listOf("Name")),
            nothing.copy(pins = listOf("nfl")),
            nothing.copy(reminders = listOf(SportsReminder("e", "Game", 1L))),
            nothing.copy(alertGames = listOf(GameAlertPick("e", "nfl", 1L))),
        ).forEach {
            assertTrue(it.toString(), wanted(follows = it))
            // Hidden from the menu: no reminders or alerts are shown, so there's nothing to keep ready.
            assertFalse(it.toString(), wanted(follows = it, inMenu = false))
        }
    }
}
