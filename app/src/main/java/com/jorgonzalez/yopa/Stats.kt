package com.jorgonzalez.yopa

import android.content.Context
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/**
 * One finished question. [wrong] is the number of wrong tries before the right answer, or before
 * the answer was shown; [solved] is false when it was shown.
 */
data class Answered(val day: LocalDate, val itemId: String, val mode: AnswerMode, val wrong: Int, val solved: Boolean) {
    val failed: Boolean get() = wrong > 0

    fun encode(): String = listOf(day, itemId, mode.name, wrong, if (solved) 1 else 0).joinToString(";")

    companion object {
        /** Null for a damaged line, so that one bad line never hides the rest. */
        fun decode(line: String): Answered? = runCatching {
            val (day, item, mode, wrong, solved) = line.split(";").also { require(it.size == 5) }
            Answered(LocalDate.parse(day), item, AnswerMode.valueOf(mode), wrong.toInt(), solved == "1")
        }.getOrNull()
    }
}

/** The finished questions, one per line in the app's private storage. Nothing leaves the device. */
object StatsLog {
    private var file: File? = null

    /** Call once at launch. */
    fun init(context: Context) {
        file = File(context.filesDir, "stats.csv")
    }

    /** A full disk or a write error must never stop a game, so failures are ignored. */
    fun add(answered: Answered) {
        runCatching { file?.appendText(answered.encode() + "\n") }
    }

    fun read(): List<Answered> = runCatching {
        file?.takeIf { it.exists() }?.useLines { lines -> lines.mapNotNull(Answered::decode).toList() }
    }.getOrNull().orEmpty()
}

/** Calendar periods. Weeks start on Monday. */
enum class Period { WEEK, MONTH, QUARTER, YEAR }

/** From [start] up to, but not including, [end]. */
data class Span(val start: LocalDate, val end: LocalDate) {
    operator fun contains(day: LocalDate): Boolean = day >= start && day < end
    val lastDay: LocalDate get() = end.minusDays(1)
}

/** The totals of a period, or of one bar of its chart. */
data class Totals(val questions: Int, val failed: Int, val wrong: Int, val days: Int) {
    val firstTime: Int get() = questions - failed
    val firstTimePercent: Int get() = if (questions == 0) 0 else Math.round(firstTime * 100f / questions)
    val failedPercent: Int get() = if (questions == 0) 0 else 100 - firstTimePercent
    val averageWrong: Double get() = if (questions == 0) 0.0 else wrong.toDouble() / questions
}

object Stats {
    /** The period that holds [today], or an earlier one: [back] = 1 is the one before it. */
    fun span(period: Period, today: LocalDate, back: Int = 0): Span {
        val n = back.toLong()
        return when (period) {
            Period.WEEK -> today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).minusWeeks(n)
                .let { Span(it, it.plusWeeks(1)) }
            Period.MONTH -> today.withDayOfMonth(1).minusMonths(n).let { Span(it, it.plusMonths(1)) }
            Period.QUARTER -> today.withDayOfMonth(1).withMonth((today.monthValue - 1) / 3 * 3 + 1)
                .minusMonths(3 * n).let { Span(it, it.plusMonths(3)) }
            Period.YEAR -> today.withDayOfYear(1).minusYears(n).let { Span(it, it.plusYears(1)) }
        }
    }

    /** The bars of the chart: days for a week or a month, seven-day blocks for a quarter, months for a year. */
    fun bars(period: Period, span: Span): List<Span> =
        generateSequence(span.start) { start -> next(period, start).takeIf { it < span.end } }
            .map { Span(it, minOf(next(period, it), span.end)) }
            .toList()

    private fun next(period: Period, start: LocalDate): LocalDate = when (period) {
        Period.WEEK, Period.MONTH -> start.plusDays(1)
        Period.QUARTER -> start.plusWeeks(1)
        Period.YEAR -> start.plusMonths(1)
    }

    fun totals(log: List<Answered>): Totals = Totals(
        questions = log.size,
        failed = log.count { it.failed },
        wrong = log.sumOf { it.wrong },
        days = log.distinctBy { it.day }.size,
    )

    /** Totals per item id. Most wrong tries in all come first, so one bad day does not outrank a lasting difficulty. */
    fun byItem(log: List<Answered>): List<Pair<String, Totals>> =
        log.groupBy { it.itemId }
            .map { (id, answers) -> id to totals(answers) }
            .sortedWith(
                compareByDescending<Pair<String, Totals>> { it.second.wrong }
                    .thenByDescending { it.second.failed }
                    .thenByDescending { it.second.questions },
            )

    /** A round number at or above [value] for the top of the chart. */
    fun axisTop(value: Int): Int {
        var step = 1
        while (true) {
            for (n in listOf(5, 10, 20)) if (n * step >= value) return n * step
            step *= 10
        }
    }
}
