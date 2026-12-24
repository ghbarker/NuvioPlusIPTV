package com.nuvio.tv.livetv.data

import android.app.ActivityManager
import android.content.Context
import com.nuvio.tv.ui.screens.player.NuvioExoPlayerPerformanceHelper
import com.nuvio.tv.ui.screens.settings.MemoryBudget

/**
 * A box with plenty of memory fitted whose limit for one app is still small (384 MB on a 4 GB
 * box). The app's limit puts it in the low-memory group, which also holds it to one or two jobs
 * at a time. Such a box can load more at once; how much it keeps in memory is still sized from
 * its limit.
 */
internal object RoomyBox {
    // A box sold with 3 GB reports about 2.8 GB; one sold with 2 GB, about 1.9 GB.
    private const val MIN_RAM_BYTES = 2_560L shl 20
    private const val MIN_HEAP_BYTES = 384L shl 20

    /** False until [init], so anything read earlier behaves as on a small box. */
    @Volatile
    var roomy = false
        private set

    /** Whether loading is held to a few things at a time. */
    val limitsWork: Boolean get() = MemoryBudget.isLowRamTier && !roomy

    /**
     * How many channels' extra guide hours are kept once browsed, and how many shows in them.
     * A roomy box in the low-memory group keeps more than a small one, still far less than a box
     * with a large app limit.
     */
    internal fun guideCacheSize(lowTier: Boolean, roomy: Boolean): Pair<Int, Int> = when {
        !lowTier -> 400 to 80_000
        roomy -> 200 to 24_000
        else -> 64 to 6_000
    }

    fun init(context: Context) {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        roomy = isRoomy(
            manager.isLowRamDevice,
            NuvioExoPlayerPerformanceHelper.getDevicePhysicalRamBytes(context),
            Runtime.getRuntime().maxMemory()
        )
    }

    internal fun isRoomy(lowRamDevice: Boolean, physicalRamBytes: Long, maxHeapBytes: Long): Boolean =
        !lowRamDevice && physicalRamBytes >= MIN_RAM_BYTES && maxHeapBytes >= MIN_HEAP_BYTES
}
