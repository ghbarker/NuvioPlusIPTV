package com.nuvio.tv.livetv.sports

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SportsWantedTest {
    private val nothing = SportsFollows()

    private fun wanted(
        viewing: Boolean = false, homeRow: Boolean = false, inMenu: Boolean = true,
        follows: SportsFollows = nothing, pinned: Boolean = false
    ) = sportsWanted(viewing, homeRow, inMenu, follows, pinned)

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

    @Test fun missingSharedFilesAreNotReportedAsFullMemory() {
        assertFalse("memory" in sportsSkippedNote(sharedMissing = true, usedMb = 35, maxMb = 512))
        assertTrue("memory nearly full (400 of 512 MB)" in sportsSkippedNote(false, 400, 512))
    }
}
