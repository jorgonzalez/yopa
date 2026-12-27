package com.jorgonzalez.yopa

import java.text.Normalizer
import java.util.Locale

/** Checks typed answers: forgiving about case, accents, spaces, articles and plurals. */
object Answers {
    private val ARTICLES = mapOf(
        "es" to setOf("el", "la", "los", "las", "un", "una", "unos", "unas"),
        "en" to setOf("the", "a", "an"),
        "fr" to setOf("le", "la", "les", "un", "une", "l"),
        "de" to setOf("der", "die", "das", "ein", "eine", "den", "dem"),
        "fi" to emptySet(),
        "it" to setOf("il", "lo", "la", "i", "gli", "le", "un", "uno", "una", "l"),
        "pt" to setOf("o", "a", "os", "as", "um", "uma"),
        "ro" to setOf("un", "o", "una"),
    )

    /** Words ignored in any language, such as "de" in "aceite de oliva". */
    private val FILLERS = setOf("de", "del", "di", "du", "d", "des", "of")

    private val NON_LETTERS = Regex("[^\\p{L}\\p{N}]+")
    private val COMBINING = Regex("\\p{Mn}+")

    /** Lower-case, accent-free words without articles or fillers, joined by single spaces. */
    fun normalize(text: String, lang: String): String {
        val plain = Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(COMBINING, "")
        val stop = ARTICLES[lang].orEmpty() + FILLERS
        return plain.split(NON_LETTERS)
            .filter { it.isNotEmpty() && it !in stop }
            .joinToString(" ")
    }

    /** True when [input] names one of [answers], allowing a plural "s" or "es" either way. */
    fun matches(input: String, answers: List<String>, lang: String): Boolean {
        val given = normalize(input, lang)
        if (given.isEmpty()) return false
        return answers.any { answer ->
            val target = normalize(answer, lang)
            target.isNotEmpty() && (
                given == target ||
                    given == target + "s" || given == target + "es" ||
                    target == given + "s" || target == given + "es"
                )
        }
    }
}

/** Hints shown after wrong answers. Letters are masked; spaces and punctuation stay. */
object Hints {
    /** "Cherry" -> "C _ _ _ _ _". */
    fun firstLetter(answer: String): String = mask(answer) { i, _ -> i == 0 }

    /** "Cherry" -> "C _ _ _ _ Y". */
    fun firstAndLast(answer: String): String = mask(answer) { i, len -> i == 0 || i == len - 1 }

    private fun mask(answer: String, reveal: (index: Int, length: Int) -> Boolean): String =
        answer.split(' ').filter { it.isNotEmpty() }.joinToString("   ") { word ->
            word.mapIndexed { i, c ->
                when {
                    !c.isLetterOrDigit() -> c.toString()
                    reveal(i, word.length) -> c.uppercaseChar().toString()
                    else -> "_"
                }
            }.joinToString(" ")
        }
}
