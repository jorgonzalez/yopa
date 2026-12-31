package com.jorgonzalez.yopa

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** The parts of the screens that the guide can highlight. */
enum class TourTarget { TOPIC, OPTIONS, PICTURE, NAME, ANSWER }

/** One step of the guide: a short text, and the part of the screen it is about (null: no highlight). */
data class TourStep(val target: TourTarget?, @StringRes val text: Int)

/** The steps of the guide. Pure, so the order for each answer mode can be tested. */
object Tour {
    val main = listOf(
        TourStep(TourTarget.TOPIC, R.string.tour_topic),
        TourStep(TourTarget.OPTIONS, R.string.tour_options),
    )

    /** The main screen's guide after the first time: only how to start, without the step about Options. */
    val mainRepeat = main.filter { it.target == TourTarget.TOPIC }

    /** Whether a screen's guide should run: always the first time, then once per session if [repeat] is on. */
    fun due(seenBefore: Boolean, repeat: Boolean, shownThisSession: Boolean): Boolean =
        !seenBefore || (repeat && !shownThisSession)

    fun game(mode: AnswerMode): List<TourStep> = when (mode) {
        AnswerMode.TYPE -> listOf(
            TourStep(TourTarget.PICTURE, R.string.tour_picture),
            TourStep(TourTarget.ANSWER, R.string.tour_answer_type),
            TourStep(null, R.string.tour_help_hints),
        )
        AnswerMode.NAMES -> listOf(
            TourStep(TourTarget.PICTURE, R.string.tour_picture),
            TourStep(TourTarget.ANSWER, R.string.tour_answer_names),
            TourStep(null, R.string.tour_help_hints),
        )
        // This mode has no hints, so the last step does not promise one.
        AnswerMode.PICTURES -> listOf(
            TourStep(TourTarget.NAME, R.string.tour_name),
            TourStep(TourTarget.ANSWER, R.string.tour_answer_pictures),
            TourStep(null, R.string.tour_help),
        )
    }

    /**
     * Where the top of the text card goes: below the highlighted part if it fits there, else above it,
     * else against the edge with more room. The card always stays between [areaTop] and [areaBottom].
     */
    fun cardTop(targetTop: Int, targetBottom: Int, cardHeight: Int, areaTop: Int, areaBottom: Int, gap: Int): Int {
        val below = areaBottom - targetBottom - gap
        val above = targetTop - gap - areaTop
        val lowest = (areaBottom - cardHeight).coerceAtLeast(areaTop)
        return when {
            cardHeight <= below -> targetBottom + gap
            cardHeight <= above -> targetTop - gap - cardHeight
            below >= above -> lowest
            else -> areaTop
        }.coerceIn(areaTop, lowest)
    }
}

/**
 * Which guides have been shown since the app was opened. It lives as long as the process, so changing the
 * language (which recreates the activity) does not start a new session. Android can keep the process for
 * days, so being away for [NEW_SESSION_AFTER_MS] starts a new session too.
 */
class TourSession {
    var mainShown by mutableStateOf(false)
    var gameShown by mutableStateOf(false)
    private var leftAt: Long? = null

    /** The app went out of view. [now] is time since boot, in milliseconds. */
    fun onLeave(now: Long) {
        leftAt = now
    }

    /** The app came into view. */
    fun onReturn(now: Long) {
        val left = leftAt ?: return
        leftAt = null
        if (now - left >= NEW_SESSION_AFTER_MS) reset()
    }

    fun reset() {
        mainShown = false
        gameShown = false
    }

    companion object {
        const val NEW_SESSION_AFTER_MS = 30 * 60 * 1000L

        /** The session of the running app. */
        val current = TourSession()
    }
}

/** Where each highlightable part is on the screen now, reported by [tourTarget]. */
val LocalTourBounds = staticCompositionLocalOf { mutableStateMapOf<TourTarget, Rect>() }

/** Marks a part of a screen that the guide can highlight. */
@Composable
fun Modifier.tourTarget(target: TourTarget): Modifier {
    val bounds = LocalTourBounds.current
    DisposableEffect(target) { onDispose { bounds.remove(target) } }
    return onGloballyPositioned { bounds[target] = it.boundsInRoot() }
}

/**
 * The guide: darkens the screen except for one part, and explains that part in a card. It never moves
 * on by itself, and the screen below cannot be tapped until it is finished or skipped.
 */
@Composable
fun TourOverlay(steps: List<TourStep>, lang: String, speak: Boolean, onDone: () -> Unit) {
    var index by remember(steps) { mutableIntStateOf(0) }
    val step = steps[index]
    val last = index == steps.size - 1
    val target = step.target?.let { LocalTourBounds.current[it] }?.takeIf { !it.isEmpty }

    BackHandler(onBack = onDone)
    // Do not keep reading a step aloud after it has gone.
    DisposableEffect(step) { onDispose { Speech.stop() } }

    Box(modifier = Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { } }) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scrim = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(0f, 0f, size.width, size.height))
            }
            if (target != null) {
                val hole = RoundRect(target.inflate(6.dp.toPx()), CornerRadius(18.dp.toPx()))
                scrim.addRoundRect(hole)
                drawPath(scrim, SCRIM)
                drawPath(Path().apply { addRoundRect(hole) }, HIGHLIGHT, style = Stroke(4.dp.toPx()))
            } else {
                drawPath(scrim, SCRIM)
            }
        }
        val insets = WindowInsets.safeDrawing
        Layout(
            content = {
                TourCard(
                    text = stringResource(step.text),
                    position = if (steps.size > 1) "${index + 1} / ${steps.size}" else null,
                    last = last,
                    lang = lang,
                    speak = speak,
                    onNext = { if (last) onDone() else index++ },
                    onSkip = onDone,
                )
            },
            modifier = Modifier.fillMaxSize(),
        ) { measurables, constraints ->
            val margin = 16.dp.roundToPx()
            val left = insets.getLeft(this, layoutDirection) + margin
            val right = constraints.maxWidth - insets.getRight(this, layoutDirection) - margin
            val top = insets.getTop(this) + margin
            val bottom = constraints.maxHeight - insets.getBottom(this) - margin
            val card = measurables.single().measure(
                Constraints(
                    maxWidth = (right - left).coerceIn(0, 560.dp.roundToPx()),
                    maxHeight = (bottom - top).coerceAtLeast(0),
                ),
            )
            val y = if (target == null) {
                top + (bottom - top - card.height) / 2
            } else {
                Tour.cardTop(target.top.roundToInt(), target.bottom.roundToInt(), card.height, top, bottom, margin)
            }
            layout(constraints.maxWidth, constraints.maxHeight) {
                card.place(left + (right - left - card.width) / 2, y)
            }
        }
    }
}

@Composable
private fun TourCard(
    text: String,
    position: String?,
    last: Boolean,
    lang: String,
    speak: Boolean,
    onNext: () -> Unit,
    onSkip: () -> Unit,
) {
    val listenLabel = stringResource(R.string.listen)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                if (position != null) {
                    Text(position, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            if (speak) {
                IconButton(
                    onClick = { Speech.say(text, lang) },
                    modifier = Modifier.size(64.dp).semantics { contentDescription = listenLabel },
                ) {
                    Text("🔊", fontSize = 28.sp)
                }
            }
        }
        BigButton(text = stringResource(if (last) R.string.tour_done else R.string.next), onClick = onNext)
        if (!last) {
            TextButton(onClick = onSkip, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                Text(stringResource(R.string.tour_skip), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

private val SCRIM = Color.Black.copy(alpha = 0.72f)
private val HIGHLIGHT = Color(0xFFFFD54F)
