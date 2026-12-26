package com.nuvio.tv.livetv.mui

import com.nuvio.tv.livetv.model.EpgProgram
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** "No information" stretches of a modern guide row take the highlight like shows. */
class GuideGapCellsTest {
    private val minute = 60_000L
    private fun show(from: Int, to: Int) = EpgProgram(from * minute, to * minute, "Show $from")
    private fun gaps(shows: List<EpgProgram>, start: Int = 0, windowStart: Int = 0, end: Int = 600) =
        guideGapCells(shows, start * minute, windowStart * minute, end * minute)
    private fun List<EpgProgram>.spans() = map { it.startMs / minute to it.stopMs / minute }

    @Test fun `a row whose listings start later has a cell before them`() {
        val row = listOf(show(120, 600))
        val cells = gaps(row)
        assertEquals(listOf(0L to 120L), cells.spans())
        assertTrue(cells.single().isGuideGap)
        // What Up, Down and Left then land on.
        assertEquals(cells.single(), adjacentGuideShow(row + cells, 120 * minute, false, 0, 600 * minute))
    }

    @Test fun `a gap between two shows and after the last one are cells`() {
        assertEquals(listOf(60L to 120L, 180L to 600L), gaps(listOf(show(0, 60), show(120, 180))).spans())
    }

    @Test fun `a short hole is passed over`() {
        assertTrue(gaps(listOf(show(0, 300), show(305, 600))).isEmpty())
    }

    @Test fun `a row with nothing listed is left to its one cell`() {
        assertTrue(gaps(emptyList()).isEmpty())
    }

    @Test fun `without catch-up the stretch holding now runs to the next show, as drawn`() {
        // The shows that are over are not in the row, so the guide draws one stretch from the left edge.
        val row = listOf(show(0, 60), show(90, 100), show(200, 600))
        assertEquals(listOf(0L to 200L), gaps(row, start = 130).spans())
    }

    @Test fun `the cell keeps its name when the page moves`() {
        val row = listOf(show(400, 600))
        assertEquals(
            gaps(row).single().providerProgramId,
            gaps(row, start = -480, windowStart = -480).single().providerProgramId,
        )
    }

    @Test fun `moving the times on from an empty stretch keeps reading pages, up to the last day`() {
        val hour = 60 * minute
        val width = 3 * hour
        var page = GuideTimeline.open(origin = 0, dayEnd = 24 * hour, now = 2 * hour, today = true, daysAhead = 3)
        for (target in 1L..70L) {
            page = guidePanPage(page, target * hour, width, earliest = 0)
            assertTrue("hour $target", target * hour >= page.start && target * hour + width <= page.end)
        }
        assertEquals(page, guidePanPage(page, page.end, width, earliest = 0))
    }

    @Test fun `moving the times back reads the page before`() {
        val hour = 60 * minute
        var page = GuideTimeline.open(origin = 0, dayEnd = 24 * hour, now = 2 * hour, today = true, daysAhead = 3)
        for (target in 1L..60L) page = guidePanPage(page, target * hour, 3 * hour, earliest = 0)
        for (target in 59L downTo 0L) {
            page = guidePanPage(page, target * hour, 3 * hour, earliest = 0)
            assertTrue("hour $target", target * hour >= page.start)
        }
    }

    @Test fun `a gap running over the edge of the page still leads to the show after it`() {
        val hour = 60 * minute
        val row = listOf(EpgProgram(0, hour, "Show 1"), EpgProgram(28 * hour, 29 * hour, "Show 2"))
        val width = 3 * hour
        var page = GuideTimeline.open(origin = 0, dayEnd = 24 * hour, now = 0, today = true, daysAhead = 3)
        fun cellsOf(page: GuideTimeline) =
            guideRowShows(row, page.start, page.end) + guideGapCells(row, page.start, page.start, page.end)
        // The stretch after Show 1 has the highlight. Like the guide, take the record the new page gives it.
        var cell = cellsOf(page).first { it.isGuideGap }
        var target = 0L
        var reached: EpgProgram? = null
        for (press in 1..40) {
            val cells = cellsOf(page)
            cell = guideSelectionAfterUpdate(cells, cell, target + minute, page.start, page.end) ?: cell
            val next = adjacentGuideShow(cells, cell.startMs, true, page.start, page.end)
            if (next != null) {
                reached = next
                break
            }
            target += hour
            page = guidePanPage(page, target, width, earliest = 0)
        }
        assertEquals("Show 2", reached?.title)
    }
}
