package com.jorgonzalez.yopa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class StatsTest {
    private val day = LocalDate.of(2026, 12, 31)

    private fun answered(item: String, wrong: Int, on: LocalDate = day, solved: Boolean = true) =
        Answered(on, item, AnswerMode.PICTURES, wrong, solved)

    @Test
    fun aLineCanBeReadBack() {
        val shown = answered("own_a1", 5, solved = false)
        assertEquals(shown, Answered.decode(shown.encode()))
        assertEquals("2026-12-31;banana;PICTURES;2;1", answered("banana", 2).encode())
    }

    @Test
    fun damagedLinesAreSkipped() {
        listOf("", "2026-12-31;banana", "x;banana;TYPE;1;1", "2026-12-31;banana;OTHER;1;1", "2026-12-31;a;TYPE;1;1;9")
            .forEach { assertNull(it, Answered.decode(it)) }
    }

    @Test
    fun spansAreCalendarPeriods() {
        fun span(period: Period, back: Int = 0) = Stats.span(period, day, back).let { "${it.start} ${it.lastDay}" }
        assertEquals("2026-12-28 2027-01-03", span(Period.WEEK))
        assertEquals("2026-12-21 2026-12-27", span(Period.WEEK, 1))
        assertEquals("2026-12-01 2026-12-31", span(Period.MONTH))
        assertEquals("2026-11-01 2026-11-30", span(Period.MONTH, 1))
        assertEquals("2026-10-01 2026-12-31", span(Period.QUARTER))
        assertEquals("2025-10-01 2025-12-31", span(Period.QUARTER, 4))
        assertEquals("2026-01-01 2026-12-31", span(Period.YEAR))
    }

    @Test
    fun barsCoverTheWholePeriodOnce() {
        val counts = mapOf(Period.WEEK to 7, Period.MONTH to 31, Period.QUARTER to 14, Period.YEAR to 12)
        Period.entries.forEach { period ->
            val span = Stats.span(period, day)
            val bars = Stats.bars(period, span)
            assertEquals(counts[period], bars.size)
            assertEquals(span.start, bars.first().start)
            assertEquals(span.end, bars.last().end)
            bars.zipWithNext().forEach { (a, b) -> assertEquals(a.end, b.start) }
        }
    }

    @Test
    fun totalsCountMistakesAndWrongTries() {
        val totals = Stats.totals(
            listOf(answered("a", 0), answered("a", 3), answered("b", 1, day.minusDays(1)), answered("c", 0)),
        )
        assertEquals(Totals(questions = 4, failed = 2, wrong = 4, days = 2), totals)
        assertEquals(2, totals.firstTime)
        assertEquals(50, totals.firstTimePercent)
        assertEquals(1.0, totals.averageWrong, 0.0)
        assertEquals(0, Stats.totals(emptyList()).firstTimePercent)
        assertEquals(50, totals.failedPercent)
        assertEquals(0, Stats.totals(emptyList()).failedPercent)
        // The two percentages always add up to 100.
        assertEquals(33, Stats.totals(listOf(answered("a", 0), answered("b", 0), answered("c", 1))).failedPercent)
    }

    @Test
    fun itemsWithMostTroubleComeFirst() {
        val log = listOf(answered("easy", 0), answered("hard", 1), answered("once", 3)) +
            List(4) { answered("hard", 1) }
        assertEquals(listOf("hard", "once", "easy"), Stats.byItem(log).map { it.first })
    }

    @Test
    fun theTopOfTheChartIsARoundNumber() {
        assertEquals(listOf(5, 5, 10, 20, 50, 200), listOf(0, 5, 6, 11, 21, 101).map(Stats::axisTop))
    }
}
