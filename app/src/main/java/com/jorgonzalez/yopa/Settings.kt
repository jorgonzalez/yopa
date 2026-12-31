package com.jorgonzalez.yopa

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import java.util.Locale

/**
 * User settings, kept in SharedPreferences. Reads and writes are synchronous,
 * so the language is known before the first screen is drawn.
 */
class Settings(context: Context) {
    private val prefs = context.getSharedPreferences("yopa_settings", Context.MODE_PRIVATE)

    var language by mutableStateOf(
        prefs.getString(KEY_LANGUAGE, null)?.takeIf { it in Catalog.LANGUAGES } ?: systemLanguage(),
    )
        private set

    var itemsPerGame by mutableIntStateOf(
        prefs.getInt(KEY_ITEMS, DEFAULT_ITEMS).takeIf { it in ITEM_COUNTS } ?: DEFAULT_ITEMS,
    )
        private set

    /** How the player answers: type the name, pick one of four names, or pick one of four pictures. */
    var answerMode by mutableStateOf(
        answerModeFrom(
            stored = prefs.getString(KEY_ANSWER_MODE, null),
            legacyReverse = prefs.getBoolean(KEY_REVERSE, false),
            legacyChoice = prefs.getBoolean(KEY_CHOICES, false),
        ),
    )
        private set

    /** Show a button that reads the name aloud in the choose-from-four modes. */
    var speakNames by mutableStateOf(prefs.getBoolean(KEY_SPEAK, true))
        private set

    /** In the four-picture mode, name the picture that was tapped by mistake. */
    var showPicked by mutableStateOf(prefs.getBoolean(KEY_SHOW_PICKED, true))
        private set

    /** Keep the screen on while a game is open, so it does not dim, turn off or lock mid-round. */
    var keepScreenOn by mutableStateOf(prefs.getBoolean(KEY_KEEP_SCREEN, true))
        private set

    var darkMode by mutableStateOf(prefs.getBoolean(KEY_DARK, false))
        private set

    var sound by mutableStateOf(prefs.getBoolean(KEY_SOUND, false))
        private set

    /** Advanced mode shows the "Choose items" screen in Options. */
    var advancedMode by mutableStateOf(prefs.getBoolean(KEY_ADVANCED, false))
        private set

    /** Move on by itself a few seconds after a success or a reveal. */
    var autoNext by mutableStateOf(prefs.getBoolean(KEY_AUTO_NEXT, false))
        private set

    /** Always show a hint button, which gives the first letter and then the first and last letter. */
    var hintButton by mutableStateOf(prefs.getBoolean(KEY_HINT_BUTTON, false))
        private set

    /** The guide of the main screen has been finished or skipped. */
    var mainTourSeen by mutableStateOf(prefs.getBoolean(KEY_TOUR_MAIN, false))
        private set

    /** The guide of the game screen has been finished or skipped. */
    var gameTourSeen by mutableStateOf(prefs.getBoolean(KEY_TOUR_GAME, false))
        private set

    /** Show the guide once each time the app is opened, for players who do not remember it. */
    var repeatTour by mutableStateOf(prefs.getBoolean(KEY_REPEAT_TOUR, true))
        private set

    /** Ids of topics the player has hidden as a whole. Their items never appear in a game. */
    var hiddenTopics by mutableStateOf(prefs.getStringSet(KEY_HIDDEN_TOPICS, emptySet()).orEmpty().toSet())
        private set

    /** Ids of items the player has switched off. They never appear in a game. */
    var hiddenItems by mutableStateOf(prefs.getStringSet(KEY_HIDDEN, emptySet()).orEmpty().toSet())
        private set

    fun updateLanguage(code: String) {
        prefs.edit { putString(KEY_LANGUAGE, code) }
        language = code
    }

    fun updateItemsPerGame(count: Int) {
        prefs.edit { putInt(KEY_ITEMS, count) }
        itemsPerGame = count
    }

    fun updateAnswerMode(mode: AnswerMode) {
        prefs.edit { putString(KEY_ANSWER_MODE, mode.name) }
        answerMode = mode
    }

    fun updateSpeakNames(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_SPEAK, enabled) }
        speakNames = enabled
    }

    fun updateShowPicked(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_SHOW_PICKED, enabled) }
        showPicked = enabled
    }

    fun updateKeepScreenOn(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_KEEP_SCREEN, enabled) }
        keepScreenOn = enabled
    }

    fun updateDarkMode(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_DARK, enabled) }
        darkMode = enabled
    }

    fun updateSound(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_SOUND, enabled) }
        sound = enabled
    }

    fun updateAutoNext(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_AUTO_NEXT, enabled) }
        autoNext = enabled
    }

    fun updateHintButton(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_HINT_BUTTON, enabled) }
        hintButton = enabled
    }

    fun updateAdvancedMode(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_ADVANCED, enabled) }
        advancedMode = enabled
    }

    fun updateMainTourSeen(seen: Boolean) {
        prefs.edit { putBoolean(KEY_TOUR_MAIN, seen) }
        mainTourSeen = seen
    }

    fun updateGameTourSeen(seen: Boolean) {
        prefs.edit { putBoolean(KEY_TOUR_GAME, seen) }
        gameTourSeen = seen
    }

    fun updateRepeatTour(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_REPEAT_TOUR, enabled) }
        repeatTour = enabled
    }

    fun updateTopicHidden(topicId: String, hidden: Boolean) {
        val next = if (hidden) hiddenTopics + topicId else hiddenTopics - topicId
        prefs.edit { putStringSet(KEY_HIDDEN_TOPICS, next) }
        hiddenTopics = next
    }

    fun updateItemHidden(itemId: String, hidden: Boolean) {
        val next = if (hidden) hiddenItems + itemId else hiddenItems - itemId
        prefs.edit { putStringSet(KEY_HIDDEN, next) }
        hiddenItems = next
    }

    /** The items of a topic (or of all topics for MIX) that the player has not switched off. */
    fun visibleItems(categoryId: String): List<Item> =
        Catalog.itemsIn(categoryId).filter { it.id !in hiddenItems && it.category !in hiddenTopics }

    companion object {
        const val DEFAULT_ITEMS = 10
        val ITEM_COUNTS = listOf(5, 10, 15, 20)

        private const val KEY_LANGUAGE = "language"
        private const val KEY_ITEMS = "items_per_game"
        private const val KEY_CHOICES = "answer_by_choice"
        private const val KEY_DARK = "dark_mode"
        private const val KEY_SOUND = "sound"
        private const val KEY_ADVANCED = "advanced_mode"
        private const val KEY_AUTO_NEXT = "auto_next"
        private const val KEY_REVERSE = "reverse_mode"
        private const val KEY_ANSWER_MODE = "answer_mode"
        private const val KEY_KEEP_SCREEN = "keep_screen_on"
        private const val KEY_SPEAK = "speak_names"
        private const val KEY_SHOW_PICKED = "show_picked"
        private const val KEY_HINT_BUTTON = "hint_button"
        private const val KEY_TOUR_MAIN = "tour_main_seen"
        private const val KEY_TOUR_GAME = "tour_game_seen"
        private const val KEY_REPEAT_TOUR = "repeat_tour"
        private const val KEY_HIDDEN = "hidden_items"
        private const val KEY_HIDDEN_TOPICS = "hidden_topics"

        /** The device language when the app supports it, otherwise English. */
        fun systemLanguage(): String =
            Locale.getDefault().language.takeIf { it in Catalog.LANGUAGES } ?: "en"
    }
}

/** The ways the player can answer a question. */
enum class AnswerMode { TYPE, NAMES, PICTURES }

/**
 * The answer mode. Installs from before [AnswerMode] existed have no stored mode: they read the
 * old reverse and choose-from-four switches instead (reverse took precedence, as it did in the game).
 */
fun answerModeFrom(stored: String?, legacyReverse: Boolean, legacyChoice: Boolean): AnswerMode =
    AnswerMode.entries.firstOrNull { it.name == stored }
        ?: when {
            legacyReverse -> AnswerMode.PICTURES
            legacyChoice -> AnswerMode.NAMES
            else -> AnswerMode.TYPE
        }
