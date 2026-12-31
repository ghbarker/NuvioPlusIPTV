package com.nuvio.tv.livetv.sync

import com.nuvio.tv.core.tracking.TrackingRefreshIntent
import com.nuvio.tv.data.mdblist.MDBLIST_TEST_TIME
import com.nuvio.tv.data.mdblist.MdbListActivities
import com.nuvio.tv.data.mdblist.MdbListItemType
import com.nuvio.tv.data.mdblist.MdbListPlayback
import com.nuvio.tv.data.mdblist.MdbListSyncTestHarness
import com.nuvio.tv.data.mdblist.mdbListTestMovie
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ReturnProgressCheckTest {
    @Test
    fun `a position saved on another TV shows on return within fifteen minutes`() = runTest {
        val harness = MdbListSyncTestHarness(backgroundScope)
        val asked = mutableListOf<TrackingRefreshIntent>()
        val check = ReturnProgressCheck { asked += it }
        harness.repository.refresh(TrackingRefreshIntent.AUTOMATIC)

        check.onLeft()
        harness.remote.activities = MdbListActivities(mapOf("paused_at" to MDBLIST_TEST_TIME), MDBLIST_TEST_TIME)
        harness.remote.playback = listOf(
            MdbListPlayback(1L, MdbListItemType.MOVIE, mdbListTestMovie().media, 8f, MDBLIST_TEST_TIME)
        )
        harness.http.now += 60_000
        check.onReturn()
        asked.forEach { harness.repository.refresh(it) }

        assertEquals(8f, harness.repository.currentSnapshot()?.playback?.single()?.progress)
    }

    @Test
    fun `only a return from the background asks, and only once`() {
        val asked = mutableListOf<TrackingRefreshIntent>()
        val check = ReturnProgressCheck { asked += it }
        check.onReturn()
        assertEquals(0, asked.size)
        check.onLeft()
        check.onReturn()
        check.onReturn()
        assertEquals(listOf(TrackingRefreshIntent.INVALIDATED), asked)
    }
}
