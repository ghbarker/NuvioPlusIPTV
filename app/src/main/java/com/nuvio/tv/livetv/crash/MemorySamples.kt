package com.nuvio.tv.livetv.crash

import android.app.ActivityManager
import android.content.Context
import android.os.Debug
import android.os.Process
import android.util.AtomicFile
import com.nuvio.tv.livetv.data.BackgroundWork
import java.io.File

/** One look at what the app's memory is made of. Null where the box wouldn't say. */
internal data class MemorySample(
    val secondsOpen: Long,
    val totalKb: Long?,
    val javaKb: Long?,
    val nativeKb: Long?,
    val graphicsKb: Long?,
    val codeKb: Long?,
    val swapKb: Long?,
    val freeKb: Long?,
    val boxLow: Boolean?,
    val onScreen: Boolean,
    val moviePlaying: Boolean,
) {
    fun line(): String {
        fun mb(kb: Long?) = kb?.let { (it / 1024).toString() } ?: "?"
        val parts = listOf(javaKb, nativeKb, graphicsKb, codeKb)
        val other = totalKb?.let { total ->
            if (parts.any { it == null }) null else (total - parts.sumOf { it!! }).coerceAtLeast(0)
        }
        val low = when (boxLow) { true -> " LOW"; false -> ""; null -> " (low: ?)" }
        return "    ${secondsOpen / 60}m${(secondsOpen % 60).toString().padStart(2, '0')}s: " +
            "total ${mb(totalKb)} = Java ${mb(javaKb)} + native ${mb(nativeKb)} + graphics ${mb(graphicsKb)} " +
            "+ code ${mb(codeKb)} + other ${mb(other)} · swapped ${mb(swapKb)} · box free ${mb(freeKb)}$low" +
            (if (moviePlaying) " · movie" else "") + (if (onScreen) "" else " · background")
    }
}

/**
 * What the app's memory was made of over the run, so a report about Android closing the app can
 * tell what grew, and whether it crept up or jumped. Sizes only: nothing about what was watched.
 * Kept short: the first sample, one in five after that, and the latest ten.
 */
internal class MemoryHistory {
    private var taken = 0
    private var first: MemorySample? = null
    private val spaced = ArrayDeque<MemorySample>()
    private val latest = ArrayDeque<MemorySample>()

    fun add(sample: MemorySample) {
        if (first == null) first = sample
        else if (taken % SPACING == 0) {
            spaced.addLast(sample)
            if (spaced.size > SPACED_KEPT) spaced.removeFirst()
        }
        latest.addLast(sample)
        if (latest.size > LATEST_KEPT) latest.removeFirst()
        taken++
    }

    fun lines(): List<String> =
        (listOfNotNull(first) + spaced + latest).distinct().sortedBy { it.secondsOpen }.map { it.line() }

    companion object {
        const val SPACING = 5
        const val SPACED_KEPT = 24
        const val LATEST_KEPT = 10
    }
}

internal object MemorySamples {
    private const val FILE = "memory_samples.txt"
    private const val PREVIOUS = "memory_samples_previous.txt"
    private const val FIRST_AFTER_MS = 30_000L
    private const val EVERY_MS = 60_000L

    /** Sets the last run's samples aside, then takes this run's: one a minute, on its own quiet thread. */
    fun start(app: Context) {
        runCatching {
            val previous = File(app.filesDir, PREVIOUS)
            previous.delete()
            File(app.filesDir, FILE).renameTo(previous)
        }
        Thread({
            val history = MemoryHistory()
            var wait = FIRST_AFTER_MS
            while (true) {
                try { Thread.sleep(wait) } catch (_: InterruptedException) { return@Thread }
                wait = EVERY_MS
                // Like the freeze checker, this must never be what closes the app.
                try {
                    history.add(sample(app))
                    save(File(app.filesDir, FILE), Process.myPid(), history.lines())
                } catch (_: Throwable) {
                }
            }
        }, "MemorySamples").apply { isDaemon = true; priority = Thread.MIN_PRIORITY }.start()
    }

    private fun sample(app: Context): MemorySample {
        val own = runCatching { Debug.MemoryInfo().also { Debug.getMemoryInfo(it) } }.getOrNull()
        fun kb(name: String) = runCatching { own?.getMemoryStat("summary.$name")?.toLongOrNull() }.getOrNull()
        val box = runCatching {
            ActivityManager.MemoryInfo().also { app.getSystemService(ActivityManager::class.java)!!.getMemoryInfo(it) }
        }.getOrNull()
        val onScreen = runCatching {
            val info = ActivityManager.RunningAppProcessInfo()
            ActivityManager.getMyMemoryState(info)
            info.importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
        }.getOrDefault(false)
        return MemorySample(
            secondsOpen = (android.os.SystemClock.uptimeMillis() - Process.getStartUptimeMillis()) / 1000,
            totalKb = kb("total-pss"),
            javaKb = kb("java-heap"),
            nativeKb = kb("native-heap"),
            graphicsKb = kb("graphics"),
            codeKb = kb("code"),
            swapKb = kb("total-swap"),
            freeKb = box?.availMem?.div(1024),
            boxLow = box?.lowMemory,
            onScreen = onScreen,
            moviePlaying = BackgroundWork.onDemandPlaying.value,
        )
    }

    fun save(file: File, pid: Int, lines: List<String>) {
        val atomic = AtomicFile(file)
        val stream = atomic.startWrite()
        try {
            stream.write("$pid\n${lines.joinToString("\n")}".toByteArray(Charsets.UTF_8))
            atomic.finishWrite(stream)
        } catch (failure: Throwable) {
            atomic.failWrite(stream)
            throw failure
        }
    }

    /** The report's memory section for the run Android closed, whose process was [pid]. */
    fun report(app: Context, pid: Int): String = section(
        runCatching { File(app.filesDir, PREVIOUS).readText() }.getOrNull(), pid,
    )

    fun section(saved: String?, pid: Int): String {
        val lines = saved?.lines().orEmpty()
        if (lines.firstOrNull()?.toIntOrNull() != pid || lines.size < 2) {
            return "Memory over this run: no samples (the first is taken half a minute after the app starts)."
        }
        return "Memory over this run (MB; ? = couldn't be read):\n" + lines.drop(1).joinToString("\n").trimEnd()
    }
}
