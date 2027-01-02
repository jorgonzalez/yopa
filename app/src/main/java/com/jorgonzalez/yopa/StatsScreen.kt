package com.jorgonzalez.yopa

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** For caretakers: how the games went over a week, month, quarter or year. View only. */
@Composable
fun StatsScreen(settings: Settings, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val lang = settings.language
    val dates = remember(lang) { DateLabels(Speech.localeFor(lang)) }
    val today = remember { LocalDate.now() }
    val log by produceState<List<Answered>?>(null) { value = withContext(Dispatchers.IO) { StatsLog.read() } }

    var period by remember { mutableStateOf(Period.WEEK) }
    var back by remember(period) { mutableIntStateOf(0) }
    val span = remember(period, back) { Stats.span(period, today, back) }
    val shown = remember(log, span) { log.orEmpty().filter { it.day in span } }
    val bars = remember(period, span, shown) {
        Stats.bars(period, span).map { bar -> bar to Stats.totals(shown.filter { it.day in bar }) }
    }
    var selected by remember(span) { mutableStateOf<Int?>(null) }
    // Items deleted since then have no name any more: they count in the totals but are not listed.
    val itemRows = remember(shown) {
        val known = Catalog.items.associateBy { it.id }
        Stats.byItem(shown).mapNotNull { (id, totals) -> known[id]?.let { it to totals } }
    }
    val mostWrong = itemRows.maxOfOrNull { it.second.wrong } ?: 0
    val labelEvery = when (period) {
        Period.WEEK, Period.YEAR -> 1
        Period.MONTH -> 7
        Period.QUARTER -> 4
    }
    val hasEarlier = log.orEmpty().any { it.day < span.start }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 64.dp)) {
                Text("← " + stringResource(R.string.back_to_options), style = MaterialTheme.typography.labelLarge)
            }
            Text(stringResource(R.string.stats_title), style = MaterialTheme.typography.headlineMedium)
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PERIOD_LABELS.toList().chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { (option, label) ->
                            OptionBox(
                                text = stringResource(label),
                                selected = period == option,
                                modifier = Modifier.weight(1f),
                                onClick = { period = option },
                            )
                        }
                    }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { back++ }, enabled = hasEarlier, modifier = Modifier.size(64.dp)) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.stats_earlier),
                        modifier = Modifier.size(40.dp),
                    )
                }
                Text(
                    text = dates.period(period, span),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { back-- }, enabled = back > 0, modifier = Modifier.size(64.dp)) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = stringResource(R.string.stats_later),
                        modifier = Modifier.size(40.dp),
                    )
                }
            }
        }
        if (log == null) return@LazyColumn
        if (shown.isEmpty()) {
            item { Text(stringResource(R.string.stats_empty), style = MaterialTheme.typography.bodyLarge) }
            return@LazyColumn
        }
        item { TotalsText(Stats.totals(shown), showDays = true) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Legend()
                BarChart(
                    bars = bars,
                    share = false,
                    axisLabel = { dates.axis(period, it) },
                    barName = { dates.bar(period, it) },
                    labelEvery = labelEvery,
                    selected = selected,
                    onSelect = { selected = if (selected == it) null else it },
                )
                val index = selected
                if (index == null) {
                    Text(stringResource(R.string.stats_tap_hint), style = MaterialTheme.typography.bodyLarge)
                } else {
                    Text(dates.bar(period, bars[index].first), style = MaterialTheme.typography.titleMedium)
                    TotalsText(bars[index].second, showDays = false)
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle(stringResource(R.string.stats_share_title))
                BarChart(
                    bars = bars,
                    share = true,
                    axisLabel = { dates.axis(period, it) },
                    barName = { dates.bar(period, it) },
                    labelEvery = labelEvery,
                    selected = selected,
                    onSelect = { selected = if (selected == it) null else it },
                )
                val bar = selected?.let { bars[it] }
                if (bar == null) {
                    Text(stringResource(R.string.stats_tap_hint), style = MaterialTheme.typography.bodyLarge)
                } else {
                    Text(dates.bar(period, bar.first), style = MaterialTheme.typography.titleMedium)
                    Text(shareText(bar.second), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        item {
            Column {
                SectionTitle(stringResource(R.string.stats_items))
                Text(stringResource(R.string.stats_items_hint), style = MaterialTheme.typography.bodyLarge)
            }
        }
        items(itemRows, key = { it.first.id }) { (item, totals) ->
            Column {
                Text(Catalog.itemName(item, lang), style = MaterialTheme.typography.titleMedium)
                if (totals.wrong > 0) WrongBar(totals.wrong, mostWrong)
                Text(
                    stringResource(R.string.stats_item_line, totals.questions, totals.failed, decimal(totals.averageWrong)),
                    style = MaterialTheme.typography.bodyLarge,
                )
                HorizontalDivider(Modifier.padding(top = 12.dp))
            }
        }
    }
}

private val PERIOD_LABELS = mapOf(
    Period.WEEK to R.string.stats_week,
    Period.MONTH to R.string.stats_month,
    Period.QUARTER to R.string.stats_quarter,
    Period.YEAR to R.string.stats_year,
)

/** One decimal, with the comma or point of the app language. */
private fun decimal(value: Double): String = String.format(Locale.getDefault(), "%.1f", value)

@Composable
private fun TotalsText(totals: Totals, showDays: Boolean) {
    val style = MaterialTheme.typography.bodyLarge
    Column {
        if (showDays) Text(stringResource(R.string.stats_days, totals.days), style = style)
        Text(stringResource(R.string.stats_questions, totals.questions), style = style)
        Text(stringResource(R.string.stats_first_count, totals.firstTime, totals.firstTimePercent), style = style)
        Text(stringResource(R.string.stats_failed_count, totals.failed), style = style)
        Text(stringResource(R.string.stats_average, decimal(totals.averageWrong)), style = style)
    }
}

/** Blue and orange stay distinct for color-blind readers. Checked against both backgrounds. */
private data class ChartColors(val firstTime: Color, val failed: Color)

@Composable
private fun chartColors(): ChartColors =
    if (MaterialTheme.colorScheme.background == Color.White) {
        ChartColors(Color(0xFF2A78D6), Color(0xFFEB6834))
    } else {
        ChartColors(Color(0xFF3987E5), Color(0xFFD95926))
    }

@Composable
private fun Legend() {
    val colors = chartColors()
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        listOf(colors.failed to R.string.stats_failed, colors.firstTime to R.string.stats_first).forEach { (color, label) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(18.dp).clip(RoundedCornerShape(4.dp)).background(color))
                Text(stringResource(label), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun shareText(totals: Totals): String =
    stringResource(R.string.stats_share_line, totals.failed, totals.questions, totals.failedPercent)

/** The wrong tries of one item, as a bar next to its number. The item with [most] fills the row. */
@Composable
private fun WrongBar(wrong: Int, most: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.padding(vertical = 6.dp),
    ) {
        Box(Modifier.weight(1f)) {
            Box(
                Modifier
                    .fillMaxWidth(wrong.toFloat() / most)
                    .height(18.dp)
                    .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                    .background(chartColors().failed),
            )
        }
        Text(
            wrong.toString(),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(min = 48.dp),
        )
    }
}

/**
 * Questions per bar: right first time at the bottom, with mistakes on top. With [share], the percentage
 * with mistakes instead; a thin line then marks a day that was played without any. Tapping a bar selects it.
 */
@Composable
private fun BarChart(
    bars: List<Pair<Span, Totals>>,
    share: Boolean,
    axisLabel: (Span) -> String,
    barName: (Span) -> String,
    labelEvery: Int,
    selected: Int?,
    onSelect: (Int) -> Unit,
) {
    val colors = chartColors()
    val scheme = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val labelStyle = TextStyle(fontSize = 16.sp, color = scheme.onBackground)
    val top = if (share) 100 else Stats.axisTop(bars.maxOf { it.second.questions })
    fun tickText(value: Int) = if (share) "$value%" else value.toString()
    val topLabel = measurer.measure(tickText(top), labelStyle)
    val firstLabel = stringResource(R.string.stats_first)
    val failedLabel = stringResource(R.string.stats_failed)
    val description = bars.filter { it.second.questions > 0 }.joinToString(". ") { (span, totals) ->
        if (share) "${barName(span)}: $failedLabel ${totals.failedPercent}%"
        else "${barName(span)}: $firstLabel ${totals.firstTime}, $failedLabel ${totals.failed}"
    }
    val gutter = topLabel.size.width
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .semantics { contentDescription = description }
            .pointerInput(bars) {
                detectTapGestures { tap ->
                    val left = gutter + 8.dp.toPx()
                    val index = ((tap.x - left) / ((size.width - left) / bars.size)).toInt()
                    if (tap.x >= left && index in bars.indices) onSelect(index)
                }
            },
    ) {
        val left = gutter + 8.dp.toPx()
        val textHeight = topLabel.size.height
        val plotTop = textHeight / 2f
        val plotBottom = size.height - textHeight - 8.dp.toPx()
        val slot = (size.width - left) / bars.size
        val width = minOf(slot * 0.7f, 24.dp.toPx())
        val gap = 2.dp.toPx()
        fun y(value: Int) = plotBottom - (plotBottom - plotTop) * value / top

        listOf(0, top).forEach { tick ->
            drawLine(scheme.outline.copy(alpha = 0.5f), Offset(left, y(tick)), Offset(size.width, y(tick)), 1.dp.toPx())
            val text = measurer.measure(tickText(tick), labelStyle)
            drawText(text, topLeft = Offset(gutter - text.size.width.toFloat(), y(tick) - textHeight / 2f))
        }
        bars.forEachIndexed { i, (span, totals) ->
            val x = left + slot * i + (slot - width) / 2
            if (i == selected) {
                drawRect(scheme.outline.copy(alpha = 0.25f), Offset(left + slot * i, plotTop), Size(slot, plotBottom - plotTop))
            }
            fun segment(color: Color, from: Float, to: Float, rounded: Boolean) {
                val corner = if (rounded) CornerRadius(minOf(4.dp.toPx(), width / 2)) else CornerRadius.Zero
                drawPath(
                    Path().apply {
                        addRoundRect(RoundRect(Rect(x, to, x + width, from), topLeft = corner, topRight = corner))
                    },
                    color,
                )
            }
            if (share) {
                if (totals.failed > 0) {
                    segment(colors.failed, plotBottom, y(totals.failedPercent), rounded = true)
                } else if (totals.questions > 0) {
                    drawRect(scheme.onBackground, Offset(x, plotBottom - 3.dp.toPx()), Size(width, 3.dp.toPx()))
                }
            } else {
                val middle = y(totals.firstTime)
                if (totals.firstTime > 0) segment(colors.firstTime, plotBottom, middle, rounded = totals.failed == 0)
                if (totals.failed > 0) {
                    segment(colors.failed, if (totals.firstTime > 0) middle - gap else plotBottom, y(totals.questions), rounded = true)
                }
            }
            if (i % labelEvery == 0) {
                val text = measurer.measure(axisLabel(span), labelStyle)
                val center = left + slot * i + slot / 2 - text.size.width / 2f
                drawText(text, topLeft = Offset(center.coerceIn(left, size.width - text.size.width), plotBottom + 8.dp.toPx()))
            }
        }
    }
}

/** Dates written the way the app language writes them. */
private class DateLabels(locale: Locale) {
    private val day = DateTimeFormatter.ofPattern("d MMM", locale)
    private val dayAndYear = DateTimeFormatter.ofPattern("d MMM yyyy", locale)
    private val weekday = DateTimeFormatter.ofPattern("EEEEE", locale)
    private val fullDay = DateTimeFormatter.ofPattern("EEEE, d MMM", locale)
    private val month = DateTimeFormatter.ofPattern("LLLL yyyy", locale)
    private val shortMonth = DateTimeFormatter.ofPattern("LLL", locale)
    private val shortMonthAndYear = DateTimeFormatter.ofPattern("LLL yyyy", locale)
    private val narrowMonth = DateTimeFormatter.ofPattern("LLLLL", locale)

    fun period(period: Period, span: Span): String = when (period) {
        Period.WEEK -> "${day.format(span.start)} – ${dayAndYear.format(span.lastDay)}"
        Period.MONTH -> month.format(span.start)
        Period.QUARTER -> "${shortMonth.format(span.start)} – ${shortMonthAndYear.format(span.lastDay)}"
        Period.YEAR -> span.start.year.toString()
    }

    fun axis(period: Period, bar: Span): String = when (period) {
        Period.WEEK -> weekday.format(bar.start)
        Period.MONTH -> bar.start.dayOfMonth.toString()
        Period.QUARTER -> day.format(bar.start)
        Period.YEAR -> narrowMonth.format(bar.start)
    }

    fun bar(period: Period, bar: Span): String = when (period) {
        Period.WEEK, Period.MONTH -> fullDay.format(bar.start)
        Period.QUARTER -> "${day.format(bar.start)} – ${day.format(bar.lastDay)}"
        Period.YEAR -> month.format(bar.start)
    }
}
