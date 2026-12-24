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

    @Test fun `the guide keeps more on a roomy box than on a small one`() {
        assertEquals(64 to 6_000, RoomyBox.guideCacheSize(lowTier = true, roomy = false))
        assertEquals(200 to 24_000, RoomyBox.guideCacheSize(lowTier = true, roomy = true))
    }

    @Test fun `a box with a large app limit keeps the full guide cache`() {
        assertEquals(400 to 80_000, RoomyBox.guideCacheSize(lowTier = false, roomy = false))
        assertEquals(400 to 80_000, RoomyBox.guideCacheSize(lowTier = false, roomy = true))
    }

    @Test fun `unknown memory is not roomy`() {
        assertFalse(RoomyBox.isRoomy(false, 0L, mb(384)))
    }
}
