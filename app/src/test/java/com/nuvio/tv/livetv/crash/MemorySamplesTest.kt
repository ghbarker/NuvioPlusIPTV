package com.nuvio.tv.livetv.crash

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MemorySamplesTest {
    private fun sample(minute: Long, totalKb: Long? = 600L * 1024, nativeKb: Long? = 200L * 1024) = MemorySample(
        secondsOpen = minute * 60 + 30, totalKb = totalKb, javaKb = 130L * 1024, nativeKb = nativeKb,
        graphicsKb = 90L * 1024, codeKb = 80L * 1024, swapKb = 20L * 1024, freeKb = 150L * 1024,
        boxLow = false, onScreen = true, moviePlaying = true,
    )

    @Test
    fun `a line splits the total and counts the rest as other`() {
        assertEquals(
            "    2m30s: total 600 = Java 130 + native 200 + graphics 90 + code 80 + other 100" +
                " · swapped 20 · box free 150 · movie",
            sample(2).line(),
        )
    }

    @Test
    fun `values the box would not give are marked, and so is other`() {
        val line = sample(0, nativeKb = null).line()
        assertTrue(line, line.contains("native ?"))
        assertTrue(line, line.contains("other ?"))
    }

    @Test
    fun `a long run keeps the first, one in five and the latest ten`() {
        val history = MemoryHistory()
        (0L..39L).forEach { history.add(sample(it)) }
        val minutes = history.lines().map { it.trim().substringBefore('m').toInt() }
        assertEquals(listOf(0, 5, 10, 15, 20, 25) + (30..39).toList(), minutes)
    }

    @Test
    fun `very long runs stay short and keep the start`() {
        val history = MemoryHistory()
        (0L..2000L).forEach { history.add(sample(it)) }
        val lines = history.lines()
        assertTrue(lines.size <= 1 + MemoryHistory.SPACED_KEPT + MemoryHistory.LATEST_KEPT)
        assertTrue(lines.first().trim().startsWith("0m30s"))
    }

    @Test
    fun `samples are only shown for the run Android closed`() {
        val saved = "123\n" + sample(1).line()
        assertTrue(MemorySamples.section(saved, 123).contains("total 600"))
        assertTrue(MemorySamples.section(saved, 124).contains("no samples"))
        assertTrue(MemorySamples.section(null, 123).contains("no samples"))
    }
}
