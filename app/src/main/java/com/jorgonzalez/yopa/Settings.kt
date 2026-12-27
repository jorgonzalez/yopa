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

    companion object {
        const val DEFAULT_ITEMS = 10
        val ITEM_COUNTS = listOf(5, 10, 15, 20)

        private const val KEY_LANGUAGE = "language"
        private const val KEY_ITEMS = "items_per_game"
        private const val KEY_CHOICES = "answer_by_choice"
        private const val KEY_DARK = "dark_mode"
        private const val KEY_SOUND = "sound"
        private const val KEY_HAPTICS = "haptics"

        /** The device language when the app supports it, otherwise English. */
        fun systemLanguage(): String =
            Locale.getDefault().language.takeIf { it in Catalog.LANGUAGES } ?: "en"
    }
}
