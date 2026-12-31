package com.jorgonzalez.yopa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TourTest {
    private fun top(targetTop: Int, targetBottom: Int, card: Int) =
        Tour.cardTop(targetTop, targetBottom, card, areaTop = 50, areaBottom = 950, gap = 10)

    @Test
    fun cardGoesBelowTheTargetWhenItFits() = assertEquals(210, top(100, 200, 300))

    @Test
    fun cardGoesAboveATargetAtTheBottom() = assertEquals(390, top(700, 900, 300))

    @Test
    fun cardUsesTheRoomierEdgeWhenItFitsNeitherSide() {
        assertEquals(650, top(200, 700, 300))
        assertEquals(50, top(300, 800, 300))
    }

    @Test
    fun cardAsTallAsTheAreaStaysAtTheTop() = assertEquals(50, top(300, 500, 900))

    @Test
    fun everyAnswerModeExplainsHowToAnswer() {
        AnswerMode.entries.forEach { mode ->
            assertTrue(mode.name, Tour.game(mode).any { it.target == TourTarget.ANSWER })
        }
    }

    @Test
    fun choosingPicturesHasNoPictureStepAndPromisesNoHints() {
        val steps = Tour.game(AnswerMode.PICTURES)
        assertTrue(steps.none { it.target == TourTarget.PICTURE })
        assertTrue(steps.none { it.text == R.string.tour_help_hints })
    }
}
