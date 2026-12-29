package com.jorgonzalez.yopa

import org.junit.Assert.assertEquals
import org.junit.Test

class AnswerModeTest {
    @Test
    fun storedModeWins() {
        assertEquals(AnswerMode.NAMES, answerModeFrom("NAMES", legacyReverse = true, legacyChoice = false))
        assertEquals(AnswerMode.TYPE, answerModeFrom("TYPE", legacyReverse = true, legacyChoice = true))
    }

    @Test
    fun freshInstallTypesTheName() {
        assertEquals(AnswerMode.TYPE, answerModeFrom(null, legacyReverse = false, legacyChoice = false))
    }

    @Test
    fun oldChoiceSwitchBecomesNames() {
        assertEquals(AnswerMode.NAMES, answerModeFrom(null, legacyReverse = false, legacyChoice = true))
    }

    @Test
    fun oldReverseSwitchBecomesPictures_evenWithChoiceOn() {
        assertEquals(AnswerMode.PICTURES, answerModeFrom(null, legacyReverse = true, legacyChoice = true))
    }

    @Test
    fun unknownStoredValueFallsBackToLegacy() {
        assertEquals(AnswerMode.NAMES, answerModeFrom("SOMETHING", legacyReverse = false, legacyChoice = true))
    }
}
