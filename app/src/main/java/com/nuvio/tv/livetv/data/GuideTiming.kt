package com.nuvio.tv.livetv.data

import com.nuvio.tv.livetv.model.LiveTvLoadReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Measuring build only: timings for the guide report. */
internal object GuideTiming {
    inline fun <T> time(what: String, block: () -> T): T {
        val t0 = System.nanoTime()
        try { return block() } finally { LiveTvLoadReport.add("Guide timing: $what ${(System.nanoTime() - t0) / 1_000_000} ms") }
    }

    suspend fun <T> peakHeap(block: suspend () -> T): T = coroutineScope {
        val runtime = Runtime.getRuntime()
        var peak = 0L
        fun sample() { peak = maxOf(peak, runtime.totalMemory() - runtime.freeMemory()) }
        val sampler = launch(Dispatchers.Default) { while (isActive) { sample(); delay(250) } }
        val t0 = System.nanoTime()
        try { block() } finally {
            sample()
            sampler.cancel()
            LiveTvLoadReport.add("Guide timing: rebuild ${(System.nanoTime() - t0) / 1_000_000} ms, peak heap ${peak shr 20} of ${runtime.maxMemory() shr 20} MB")
        }
    }
}
