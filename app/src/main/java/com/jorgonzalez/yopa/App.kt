package com.jorgonzalez.yopa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Row

sealed interface Screen {
    data object Main : Screen
    data object Options : Screen
    data object ItemPicker : Screen
    data object OwnContent : Screen
    data object Credits : Screen
    data object Stats : Screen
    data class Game(val categoryId: String) : Screen
    data class Summary(val categoryId: String, val correct: Int, val total: Int) : Screen
}

@Composable
fun YopaApp(settings: Settings, session: TourSession, onLanguageChanged: () -> Unit) {
    YopaTheme(dark = settings.darkMode) {
        var screen by remember { mutableStateOf<Screen>(Screen.Main) }
        // The guide runs the first time each screen opens, then once per session unless switched off in
        // Options, and again when asked for there. The game's guide is decided when the game opens, so a
        // new session never interrupts a game that is already going.
        var gameTourOpen by remember(screen) {
            mutableStateOf(
                screen is Screen.Game && Tour.due(settings.gameTourSeen, settings.repeatTour, session.gameShown),
            )
        }
        val tour = when {
            screen == Screen.Main && Tour.due(settings.mainTourSeen, settings.repeatTour, session.mainShown) ->
                if (settings.mainTourSeen) Tour.mainRepeat else Tour.main
            gameTourOpen -> remember(settings.answerMode) { Tour.game(settings.answerMode) }
            else -> null
        }
        // While the guide is open, screen readers must not reach the screen below it.
        val covered = if (tour != null) Modifier.clearAndSetSemantics { } else Modifier
        Surface(
            modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).then(covered),
            color = MaterialTheme.colorScheme.background,
        ) {
            when (val current = screen) {
                Screen.Main -> MainScreen(
                    settings = settings,
                    onCategory = { screen = Screen.Game(it) },
                    onOptions = { screen = Screen.Options },
                )
                Screen.Options -> OptionsScreen(
                    settings = settings,
                    onBack = { screen = Screen.Main },
                    onLanguageChanged = onLanguageChanged,
                    onChooseItems = { screen = Screen.ItemPicker },
                    onEditOwn = { screen = Screen.OwnContent },
                    onCredits = { screen = Screen.Credits },
                    onStats = { screen = Screen.Stats },
                    onReplayTour = {
                        settings.updateMainTourSeen(false)
                        settings.updateGameTourSeen(false)
                        screen = Screen.Main
                    },
                )
                Screen.Credits -> CreditsScreen(onBack = { screen = Screen.Options })
                Screen.Stats -> StatsScreen(settings = settings, onBack = { screen = Screen.Options })
                Screen.OwnContent -> OwnContentScreen(onBack = { screen = Screen.Options })
                Screen.ItemPicker -> ItemPickerScreen(
                    settings = settings,
                    onBack = { screen = Screen.Options },
                )
                is Screen.Game -> GameScreen(
                    settings = settings,
                    categoryId = current.categoryId,
                    onFinished = { correct, total ->
                        screen = Screen.Summary(current.categoryId, correct, total)
                    },
                    onQuit = { screen = Screen.Main },
                )
                is Screen.Summary -> SummaryScreen(
                    correct = current.correct,
                    total = current.total,
                    onPlayAgain = { screen = Screen.Game(current.categoryId) },
                    onBack = { screen = Screen.Main },
                )
            }
        }
        if (tour != null) {
            TourOverlay(
                steps = tour,
                lang = settings.language,
                speak = settings.speakNames,
                onDone = {
                    if (screen == Screen.Main) {
                        session.mainShown = true
                        settings.updateMainTourSeen(true)
                    } else {
                        gameTourOpen = false
                        session.gameShown = true
                        settings.updateGameTourSeen(true)
                    }
                },
            )
        }
    }
}

@Composable
fun YopaTheme(dark: Boolean, content: @Composable () -> Unit) {
    val scheme = if (dark) {
        darkColorScheme(
            primary = Color(0xFF9CC3FF),
            onPrimary = Color(0xFF00214F),
            background = Color(0xFF0E1116),
            onBackground = Color.White,
            surface = Color(0xFF1B2029),
            onSurface = Color.White,
            outline = Color(0xFFB8C4D6),
            error = Color(0xFFFFB4AB),
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF0B3D91),
            onPrimary = Color.White,
            background = Color.White,
            onBackground = Color(0xFF111111),
            surface = Color(0xFFF1F4F9),
            onSurface = Color(0xFF111111),
            outline = Color(0xFF444B57),
            error = Color(0xFF9B1C1C),
        )
    }
    MaterialTheme(colorScheme = scheme, typography = YopaTypography, content = content)
}

private val YopaTypography = Typography(
    headlineLarge = TextStyle(fontSize = 36.sp, lineHeight = 44.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 22.sp, lineHeight = 30.sp),
    labelLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
)

/** A large, selectable option box (at least 64dp tall) used for settings and answer choices. */
@Composable
fun OptionBox(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val background = if (selected) scheme.primary else scheme.surface
    val foreground = if (selected) scheme.onPrimary else scheme.onSurface
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(background)
            .border(BorderStroke(2.dp, scheme.outline), RoundedCornerShape(16.dp))
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) foreground else foreground.copy(alpha = 0.45f),
            textAlign = TextAlign.Center,
        )
    }
}

/** The main call to action on a screen: a full-width button, at least 64dp tall. */
@Composable
fun BigButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 64.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}
