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

    /** false = type the name; true = pick from four names. */
    var answerByChoice by mutableStateOf(prefs.getBoolean(KEY_CHOICES, false))
        private set

    var darkMode by mutableStateOf(prefs.getBoolean(KEY_DARK, false))
        private set

    var sound by mutableStateOf(prefs.getBoolean(KEY_SOUND, false))
        private set

    var haptics by mutableStateOf(prefs.getBoolean(KEY_HAPTICS, true))
        private set

    /** Advanced mode shows the "Choose items" screen in Options. */
    var advancedMode by mutableStateOf(prefs.getBoolean(KEY_ADVANCED, false))
        private set

    /** Move on by itself a few seconds after a success or a reveal. */
    var autoNext by mutableStateOf(prefs.getBoolean(KEY_AUTO_NEXT, false))
        private set

    /** Show the name and let the player tap the picture, instead of naming the picture. */
    var reverseMode by mutableStateOf(prefs.getBoolean(KEY_REVERSE, false))
        private set

    /** Always show a hint button, which gives the first letter and then the first and last letter. */
    var hintButton by mutableStateOf(prefs.getBoolean(KEY_HINT_BUTTON, false))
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

    fun updateAnswerByChoice(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_CHOICES, enabled) }
        answerByChoice = enabled
    }

    fun updateDarkMode(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_DARK, enabled) }
        darkMode = enabled
    }

    fun updateSound(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_SOUND, enabled) }
        sound = enabled
    }

    fun updateHaptics(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_HAPTICS, enabled) }
        haptics = enabled
    }

    fun updateAutoNext(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_AUTO_NEXT, enabled) }
        autoNext = enabled
    }

    fun updateReverseMode(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_REVERSE, enabled) }
        reverseMode = enabled
    }

    fun updateHintButton(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_HINT_BUTTON, enabled) }
        hintButton = enabled
    }

    fun updateAdvancedMode(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_ADVANCED, enabled) }
        advancedMode = enabled
    }

    fun updateItemHidden(itemId: String, hidden: Boolean) {
        val next = if (hidden) hiddenItems + itemId else hiddenItems - itemId
        prefs.edit { putStringSet(KEY_HIDDEN, next) }
        hiddenItems = next
    }

    /** The items of a topic (or of all topics for MIX) that the player has not switched off. */
    fun visibleItems(categoryId: String): List<Item> =
        Catalog.itemsIn(categoryId).filter { it.id !in hiddenItems }

    companion object {
        const val DEFAULT_ITEMS = 10
        val ITEM_COUNTS = listOf(5, 10, 15, 20)

        private const val KEY_LANGUAGE = "language"
        private const val KEY_ITEMS = "items_per_game"
        private const val KEY_CHOICES = "answer_by_choice"
        private const val KEY_DARK = "dark_mode"
        private const val KEY_SOUND = "sound"
        private const val KEY_HAPTICS = "haptics"
        private const val KEY_ADVANCED = "advanced_mode"
        private const val KEY_AUTO_NEXT = "auto_next"
        private const val KEY_REVERSE = "reverse_mode"
        private const val KEY_HINT_BUTTON = "hint_button"
        private const val KEY_HIDDEN = "hidden_items"

        /** The device language when the app supports it, otherwise English. */
        fun systemLanguage(): String =
            Locale.getDefault().language.takeIf { it in Catalog.LANGUAGES } ?: "en"
    }
}
