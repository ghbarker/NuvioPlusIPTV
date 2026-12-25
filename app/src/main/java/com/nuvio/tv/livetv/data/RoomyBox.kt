package com.nuvio.tv.livetv.data

import android.app.ActivityManager
import android.content.Context
import com.nuvio.tv.livetv.player.LiveWatching
import com.nuvio.tv.ui.screens.player.NuvioExoPlayerPerformanceHelper

/**
 * A box with plenty of memory fitted whose limit for one app is still small (384 MB on a 4 GB
 * box). The app's limit puts it in the low-memory group, which also holds it to one or two jobs
 * at a time. Such a box can fetch pictures and Sports scores a few more at a time while no video
 * is playing. What it decodes at once and keeps in memory is unchanged.
 */
internal object RoomyBox {
    // A box sold with 3 GB reports about 2.8 GB; one sold with 2 GB, about 1.9 GB.
    private const val MIN_RAM_BYTES = 2_560L shl 20
    private const val MIN_HEAP_BYTES = 384L shl 20

    /** False until [init], so anything read earlier behaves as on a small box. */
    @Volatile
    var roomy = false
        private set

    /** A Live TV channel (the guide's preview too) or Nuvio's player is on. */
    val videoPlaying: Boolean
        get() = BackgroundWork.nuvioPlaying.value || LiveWatching.active.value != null

    /** How many pictures are downloaded at once, in all and from one server. */
    internal fun imageDownloads(lowTier: Boolean, roomy: Boolean): Pair<Int, Int> = when {
        !lowTier -> 32 to 16
        roomy -> 6 to 6
        else -> 2 to 2
    }

    /** Whether Sports asks for one league at a time. */
    internal fun oneLeagueAtATime(smallMemory: Boolean, roomy: Boolean, videoPlaying: Boolean): Boolean =
        smallMemory && (!roomy || videoPlaying)

    /** Whether a roomy box should go back to two picture downloads at a time. */
    internal fun holdsPictures(roomy: Boolean, videoPlaying: Boolean): Boolean = roomy && videoPlaying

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
