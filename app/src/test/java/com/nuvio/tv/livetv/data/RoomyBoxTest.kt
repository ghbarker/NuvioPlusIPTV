package com.nuvio.tv.livetv.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomyBoxTest {
    private fun mb(value: Long) = value shl 20

    @Test fun `a 4 GB box with a 384 MB app limit is roomy`() {
        assertTrue(RoomyBox.isRoomy(false, mb(3715), mb(384)))
    }

    @Test fun `a box sold with 3 GB is roomy`() {
        assertTrue(RoomyBox.isRoomy(false, mb(2850), mb(384)))
    }

    @Test fun `a 2 GB stick is not`() {
        assertFalse(RoomyBox.isRoomy(false, mb(1945), mb(384)))
    }

    @Test fun `Android's own low-memory mark wins`() {
        assertFalse(RoomyBox.isRoomy(true, mb(3715), mb(384)))
    }

    @Test fun `an app limit under 384 MB is not roomy`() {
        assertFalse(RoomyBox.isRoomy(false, mb(3715), mb(256)))
    }

    @Test fun `unknown memory is not roomy`() {
        assertFalse(RoomyBox.isRoomy(false, 0L, mb(384)))
    }

    @Test
    fun picturesDownloadAFewMoreAtOnceOnARoomyBoxOnly() {
        assertEquals(32 to 16, RoomyBox.imageDownloads(lowTier = false, roomy = false))
        assertEquals(6 to 6, RoomyBox.imageDownloads(lowTier = true, roomy = true))
        assertEquals(2 to 2, RoomyBox.imageDownloads(lowTier = true, roomy = false))
    }

    @Test
    fun aRoomyBoxGoesBackToTheSmallLimitsWhileVideoPlays() {
        assertFalse(RoomyBox.oneLeagueAtATime(smallMemory = true, roomy = true, videoPlaying = false))
        assertTrue(RoomyBox.oneLeagueAtATime(smallMemory = true, roomy = true, videoPlaying = true))
        assertTrue(RoomyBox.oneLeagueAtATime(smallMemory = true, roomy = false, videoPlaying = false))
        assertFalse(RoomyBox.oneLeagueAtATime(smallMemory = false, roomy = false, videoPlaying = true))
        assertTrue(RoomyBox.holdsPictures(roomy = true, videoPlaying = true))
        assertFalse(RoomyBox.holdsPictures(roomy = true, videoPlaying = false))
        assertFalse(RoomyBox.holdsPictures(roomy = false, videoPlaying = true))
    }
}
