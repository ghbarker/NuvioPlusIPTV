package com.nuvio.tv.livetv.sports

import org.junit.Assert.assertEquals
import org.junit.Test

class SportsScoreRoomTest {
    private val screen = 1920
    private val alert = 664

    @Test
    fun `an alert keeps its own corner when nothing is there`() {
        assertEquals(0, SportsScoreRoom.push(emptyList(), screen, alert, rtl = false))
        assertEquals(0, SportsScoreRoom.push(emptyList(), screen, alert, rtl = true))
    }

    @Test
    fun `an alert stands left of the game panel`() {
        assertEquals(988, SportsScoreRoom.push(listOf(932f to 1872f), screen, alert, rtl = false))
    }

    @Test
    fun `an alert clears the widest of two things`() {
        assertEquals(988, SportsScoreRoom.push(listOf(1188f to 1848f, 932f to 1872f), screen, alert, rtl = false))
    }

    @Test
    fun `right to left the panel is on the left and so is the alert`() {
        assertEquals(988, SportsScoreRoom.push(listOf(48f to 988f), screen, alert, rtl = true))
    }

    @Test
    fun `an alert never runs off the other side`() {
        assertEquals(screen - alert, SportsScoreRoom.push(listOf(100f to 1900f), screen, alert, rtl = false))
        assertEquals(0, SportsScoreRoom.push(listOf(100f to 200f), 0, alert, rtl = false))
    }
}
