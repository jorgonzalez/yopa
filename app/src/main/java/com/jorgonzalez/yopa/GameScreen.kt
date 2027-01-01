package com.jorgonzalez.yopa

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import kotlinx.coroutines.delay
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import kotlin.random.Random

@Composable
fun GameScreen(
    settings: Settings,
    categoryId: String,
    onFinished: (correct: Int, total: Int) -> Unit,
    onQuit: () -> Unit,
) {
    val context = LocalContext.current
    val lang = settings.language

    var state by remember(categoryId) {
        mutableStateOf(
            GameState(
                items = RunBuilder.pick(settings.visibleItems(categoryId), settings.itemsPerGame),
                // Four pictures: the same wrong picture can be tapped again and again, and the answer is never given away.
                revealAfter = if (settings.answerMode == AnswerMode.PICTURES) Int.MAX_VALUE else REVEAL_AFTER_WRONG,
            ),
        )
    }
    var askLeave by remember { mutableStateOf(false) }
    BackHandler { askLeave = true }

    val item = state.current
    val pool = remember(categoryId) { settings.visibleItems(categoryId) }
    val paths = remember(state.index) { Pictures.itemPaths(context, item) }
    val displayName = Catalog.itemName(item, lang)
    val listenLabel = stringResource(R.string.listen)
    val answers = remember(state.index, lang) { Catalog.acceptedAnswers(item, lang) }
    // Pictures answer: the name is shown and the player taps one of four pictures.
    val pictureAnswers = settings.answerMode == AnswerMode.PICTURES
    val options = remember(state.index, lang) {
        if (settings.answerMode != AnswerMode.TYPE) Choices.build(item, pool, lang) else emptyList()
    }
    var page by remember(state.index) { mutableIntStateOf(0) }
    var typed by remember(state.index) { mutableStateOf("") }
    var tried by remember(state.index) { mutableStateOf(emptySet<String>()) }

    fun answer(correct: Boolean) {
        val asking = state.phase == Phase.ASKING
        state = state.attempt(correct)
        if (asking && state.phase != Phase.ASKING) {
            StatsLog.add(Answered(LocalDate.now(), item.id, settings.answerMode, state.wrong, state.phase == Phase.SOLVED))
        }
        if (correct) {
            if (settings.sound) GameSounds.playSuccess()
        }
    }

    fun submitTyped() {
        val correct = Answers.matches(typed, answers, lang)
        typed = ""
        answer(correct)
    }

    // Four pictures: the picture tapped by mistake, while the message about it is on screen.
    var picked by remember(state.index) { mutableStateOf<Item?>(null) }
    LaunchedEffect(picked) {
        if (picked != null) {
            delay(PICKED_SHOWN_MS)
            picked = null
        }
    }

    fun pick(option: Item) {
        // A second tap in quick succession is not a new answer.
        if (picked != null) return
        if (option.id == item.id) {
            answer(true)
        } else {
            tried = tried + option.id
            if (pictureAnswers && settings.showPicked) {
                picked = option
                if (settings.speakNames) {
                    val wanted = context.getString(R.string.looking_for) + " " + displayName
                    Speech.say(wanted + ". " + context.getString(R.string.you_picked, Catalog.itemName(option, lang)), lang)
                }
            }
            answer(false)
        }
    }

    // On the last item the button finishes the round instead of going to a next item.
    val nextLabel = if (state.index == state.items.size - 1) R.string.finish_round else R.string.next

    fun advance() {
        val next = state.next()
        state = next
        if (next.phase == Phase.FINISHED) {
            if (settings.sound) GameSounds.playFanfare()
            onFinished(next.correct, next.items.size)
        }
    }

    // Keep the screen on while playing (when the setting is on), so it does not lock mid-round.
    val view = LocalView.current
    DisposableEffect(settings.keepScreenOn) {
        view.keepScreenOn = settings.keepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    // Hints the player asked for with the hint button (they do not count as wrong answers).
    var manualHint by remember(state.index) { mutableIntStateOf(0) }
    val hintLevel = maxOf(state.hintLevel, manualHint)

    // Tapping "listen" after a success or a reveal adds a second before automatic mode moves on.
    var listened by remember(state.index) { mutableIntStateOf(0) }

    // Automatic mode: after a success or a reveal, move on by itself after a few seconds.
    LaunchedEffect(state.index, state.phase, settings.autoNext, listened) {
        if (settings.autoNext && (state.phase == Phase.SOLVED || state.phase == Phase.REVEALED)) {
            delay(AUTO_NEXT_DELAY_MS + if (listened > 0) LISTEN_EXTRA_MS else 0L)
            advance()
        }
    }

    val slots = paths.size.coerceAtLeast(1)
    val reverseTiles = remember(state.index, lang) {
        options.map { it to Pictures.itemPaths(context, it).firstOrNull() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = { askLeave = true }, modifier = Modifier.heightIn(min = 64.dp)) {
                Text("← " + stringResource(R.string.leave), style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = stringResource(R.string.item_counter, state.index + 1, state.items.size),
                style = MaterialTheme.typography.titleMedium,
            )
        }

        // The middle of the screen. The success card and Next are an overlay on top of it.
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = Catalog.category(categoryId).let { Catalog.categoryName(it, lang) },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )

                if (pictureAnswers) {
                    // Reverse mode: the name is the question, and four small pictures are the answers.
                    Text(
                        text = stringResource(R.string.reverse_question),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.tourTarget(TourTarget.NAME),
                    )
                    if (state.phase == Phase.ASKING && settings.speakNames) SpeakButton(displayName, lang, onTap = { listened++ })
                    if (state.phase == Phase.ASKING) {
                        ReverseGrid(
                            tiles = reverseTiles,
                            onPick = { pick(it) },
                            modifier = Modifier.tourTarget(TourTarget.ANSWER),
                        )
                    }
                } else {
                    PictureViewer(
                        paths = paths,
                        page = page,
                        onPage = { page = it },
                        // Tapping the picture shows the next one, and goes back to the first after the last.
                        onTap = { page = if (page + 1 < slots) page + 1 else 0 },
                        modifier = Modifier.tourTarget(TourTarget.PICTURE),
                    )
                }

                if (state.phase == Phase.ASKING) {
                    if (!pictureAnswers) {
                        if (hintLevel > 0) {
                            val hint = if (hintLevel == 2) Hints.firstAndLast(displayName) else Hints.firstLetter(displayName)
                            HintBlock(stringResource(R.string.hint_label, hint))
                        }
                        if (settings.hintButton && hintLevel < 2) {
                            BigButton(
                                text = stringResource(R.string.hint_button),
                                onClick = { manualHint = minOf(2, hintLevel + 1) },
                            )
                        }
                    }
                    if (state.wrong > 0) {
                        Text(
                            text = stringResource(R.string.wrong_try),
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            // Every wrong tap, also on the same picture again, shows this in front of the pictures.
            picked?.let { option ->
                WrongPickCard(
                    wanted = displayName,
                    name = Catalog.itemName(option, lang),
                    path = reverseTiles.firstOrNull { it.first.id == option.id }?.second,
                    onContinue = {
                        Speech.stop()
                        picked = null
                    },
                )
            }

            // Overlay on top of the picture: the success message or the answer, and the Next button.
            if (state.phase == Phase.SOLVED || state.phase == Phase.REVEALED) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        if (state.phase == Phase.SOLVED) {
                            Box(
                                modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Confetti(modifier = Modifier.matchParentSize())
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    BigCheck()
                                    Text(
                                        text = stringResource(R.string.correct_banner),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center,
                                    )
                                    Text(displayName, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                            if (settings.speakNames) SpeakButton(displayName, lang, onTap = { listened++ })
                                }
                            }
                        } else {
                            Text(
                                text = stringResource(R.string.answer_was, displayName),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                            )
                            if (settings.speakNames) SpeakButton(displayName, lang, onTap = { listened++ })
                        }
                        BigButton(text = stringResource(nextLabel), onClick = { advance() })
                    }
                }
            }
        }

        // The answer panel at the bottom: typing or the four names. Reverse mode answers are in the middle.
        if (state.phase == Phase.ASKING && !pictureAnswers) {
            Column(
                modifier = Modifier.fillMaxWidth().tourTarget(TourTarget.ANSWER),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (settings.answerMode == AnswerMode.NAMES) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        options.forEach { option ->
                            val name = Catalog.itemName(option, lang)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OptionBox(
                                    text = name,
                                    selected = false,
                                    enabled = option.id !in tried,
                                    modifier = Modifier.weight(1f),
                                    onClick = { pick(option) },
                                )
                                // Reads this option aloud, on the right of it.
                                if (settings.speakNames) {
                                    IconButton(
                                        onClick = { Speech.say(name, lang) },
                                        modifier = Modifier.size(64.dp).semantics {
                                            contentDescription = listenLabel
                                        },
                                    ) {
                                        Text("🔊", fontSize = 28.sp)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = typed,
                        onValueChange = { typed = it },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 26.sp),
                        singleLine = true,
                        placeholder = {
                            Text(stringResource(R.string.type_name), style = MaterialTheme.typography.bodyLarge)
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.None,
                            autoCorrect = false,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { submitTyped() }),
                        trailingIcon = {
                            if (typed.isNotEmpty()) {
                                IconButton(onClick = { typed = "" }) {
                                    Icon(
                                        imageVector = Icons.Filled.Clear,
                                        contentDescription = stringResource(R.string.clear_text),
                                    )
                                }
                            }
                        },
                    )
                    BigButton(text = stringResource(R.string.check), onClick = { submitTyped() })
                }
            }
        }
    }

    if (askLeave) {
        AlertDialog(
            onDismissRequest = { askLeave = false },
            title = { Text(stringResource(R.string.leave_title), style = MaterialTheme.typography.titleLarge) },
            text = { Text(stringResource(R.string.leave_text), style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(onClick = onQuit, modifier = Modifier.heightIn(min = 56.dp)) {
                    Text(stringResource(R.string.leave), style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { askLeave = false }, modifier = Modifier.heightIn(min = 56.dp)) {
                    Text(stringResource(R.string.stay), style = MaterialTheme.typography.labelLarge)
                }
            },
        )
    }
}

/** Waiting time before automatic mode moves on to the next item. */
private const val AUTO_NEXT_DELAY_MS = 3000L

/** How long the message about a picture tapped by mistake stays on screen. */
private const val PICKED_SHOWN_MS = 5000L

/** How long that message stays at least, before its button reacts. */
private const val PICKED_MIN_SHOWN_MS = 600L

/** Extra wait, after tapping "listen", before automatic mode moves on. */
private const val LISTEN_EXTRA_MS = 1000L

/** Reads the item's name aloud. */
@Composable
private fun SpeakButton(text: String, lang: String, onTap: () -> Unit = {}) {
    OutlinedButton(
        onClick = {
            Speech.say(text, lang)
            onTap()
        },
        modifier = Modifier.heightIn(min = 64.dp),
    ) {
        Text("🔊 " + stringResource(R.string.listen), style = MaterialTheme.typography.labelLarge)
    }
}

/** A picture the player can tap in reverse mode. */
@Composable
private fun ImageTile(path: String?, modifier: Modifier, onClick: () -> Unit) {
    val bitmap = rememberAsset(path).value
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(3.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(bitmap = bitmap, contentDescription = null, modifier = Modifier.fillMaxSize())
        }
    }
}

/** Reverse mode: four small square pictures, two per row, in the middle of the screen. */
@Composable
private fun ReverseGrid(
    tiles: List<Pair<Item, String?>>,
    onPick: (Item) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val size = ((maxWidth - 16.dp) / 2).coerceAtMost(160.dp)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            tiles.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { (option, path) ->
                        ImageTile(
                            path = path,
                            modifier = Modifier.size(size),
                            onClick = { onPick(option) },
                        )
                    }
                }
            }
        }
    }
}

/**
 * Four pictures: after a wrong tap, repeats what we are looking for and names the tapped picture, in the
 * center over the dimmed pictures. The tapped name stays right under its picture. No cross and no red, so that a mistake does not feel like a failure. It takes the taps
 * while it is shown, so nothing below reacts until it is gone: by itself, or with the button.
 */
@Composable
private fun WrongPickCard(wanted: String, name: String, path: String?, onContinue: () -> Unit) {
    val bitmap = rememberAsset(path).value
    // A quick second tap on the pictures may land on the button: it must not close the card unread.
    var canContinue by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(PICKED_MIN_SHOWN_MS)
        canContinue = true
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .pointerInput(Unit) { detectTapGestures { } },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(4.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(24.dp))
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(R.string.looking_for),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text = wanted,
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    modifier = Modifier.size(160.dp).clip(RoundedCornerShape(16.dp)).background(Color.White).padding(8.dp),
                )
            }
            Text(
                text = stringResource(R.string.you_picked, name),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            BigButton(text = stringResource(R.string.keep_going), onClick = { if (canContinue) onContinue() })
        }
    }
}

/** The hint, in a clear box in the middle of the screen. */
@Composable
private fun HintBlock(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PictureViewer(
    paths: List<String>,
    page: Int,
    onPage: (Int) -> Unit,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val slots = paths.size.coerceAtLeast(1)
    val bitmap = rememberAsset(paths.getOrNull(page)).value
    var dragged by remember { mutableFloatStateOf(0f) }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { onPage(page - 1) },
                enabled = page > 0,
                modifier = Modifier.size(64.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.prev_image),
                    modifier = Modifier.size(40.dp),
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(300.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .clickable(onClick = onTap)
                    .pointerInput(page, slots) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragged = 0f },
                            onHorizontalDrag = { _, amount -> dragged += amount },
                            onDragEnd = {
                                when {
                                    dragged < -80f && page < slots - 1 -> onPage(page + 1)
                                    dragged > 80f && page > 0 -> onPage(page - 1)
                                }
                            },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = stringResource(R.string.image_page, page + 1, slots),
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                    )
                } else {
                    Text(
                        text = stringResource(R.string.image_missing),
                        color = Color(0xFF111111),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
            IconButton(
                onClick = { onPage(page + 1) },
                enabled = page < slots - 1,
                modifier = Modifier.size(64.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = stringResource(R.string.next_image),
                    modifier = Modifier.size(40.dp),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(slots) { i ->
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(
                            if (i == page) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                        ),
                )
            }
        }
    }
}

@Composable
private fun BigCheck() {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val scale by animateFloatAsState(
        targetValue = if (shown) 1f else 0.2f,
        animationSpec = spring(dampingRatio = 0.5f),
        label = "check",
    )
    Icon(
        imageVector = Icons.Filled.Check,
        contentDescription = null,
        tint = Color(0xFF1B6E2E),
        modifier = Modifier.size(120.dp).scale(scale),
    )
}

/** Coloured dots falling over the success box; decorative only. */
@Composable
private fun Confetti(modifier: Modifier = Modifier) {
    val colors = listOf(
        Color(0xFFE53935), Color(0xFF1E88E5), Color(0xFFFDD835), Color(0xFF43A047), Color(0xFF8E24AA),
    )
    val particles = remember {
        List(36) { Triple(Random.nextFloat(), Random.nextFloat(), Random.nextInt(colors.size)) }
    }
    val progress by rememberInfiniteTransition(label = "confetti").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 2400, easing = LinearEasing)),
        label = "fall",
    )
    Canvas(modifier = modifier) {
        particles.forEach { (x, y0, colour) ->
            val y = (y0 + progress) % 1f
            drawCircle(
                color = colors[colour],
                radius = 8.dp.toPx(),
                center = Offset(x * size.width, y * size.height),
            )
        }
    }
}
