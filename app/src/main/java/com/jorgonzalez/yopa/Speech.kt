package com.jorgonzalez.yopa

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Reads a name aloud with the phone's own text-to-speech voice, in the app language.
 * One engine for the whole app, started at launch. If the phone has no voice for the
 * language (offline voice data not installed), nothing is spoken.
 */
object Speech {
    private var engine: TextToSpeech? = null
    private var ready = false
    private var pending: Pair<String, String>? = null

    fun init(context: Context) {
        if (engine != null) return
        engine = TextToSpeech(context.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
            pending?.let { (text, lang) -> say(text, lang) }
            pending = null
        }
    }

    /** Speaks [text] in the voice of [lang], the app language code. */
    fun say(text: String, lang: String) {
        val tts = engine ?: return
        if (!ready) {
            pending = text to lang
            return
        }
        if (tts.setLanguage(localeFor(lang)) < TextToSpeech.LANG_AVAILABLE) return
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, text)
    }

    /** Stops reading, and forgets a text still waiting for the voice to start. */
    fun stop() {
        pending = null
        engine?.stop()
    }

    /** Spanish is Spain Spanish and Portuguese is European Portuguese, as in the rest of the app. */
    internal fun localeFor(lang: String): Locale = when (lang) {
        "es" -> Locale("es", "ES")
        "pt" -> Locale("pt", "PT")
        else -> Locale(lang)
    }
}
