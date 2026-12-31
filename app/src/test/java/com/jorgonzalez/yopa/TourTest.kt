package com.jorgonzalez.yopa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    fun theGuideRunsTheFirstTimeEvenWhenRepeatIsOff() =
        assertTrue(Tour.due(seenBefore = false, repeat = false, shownThisSession = false))

    @Test
    fun theGuideRepeatsOncePerSessionOnlyWhenRepeatIsOn() {
        assertTrue(Tour.due(seenBefore = true, repeat = true, shownThisSession = false))
        assertFalse(Tour.due(seenBefore = true, repeat = true, shownThisSession = true))
        assertFalse(Tour.due(seenBefore = true, repeat = false, shownThisSession = false))
    }

    @Test
    fun theRepeatedMainGuideOnlyExplainsHowToStart() =
        assertEquals(listOf(TourTarget.TOPIC), Tour.mainRepeat.map { it.target })

    private fun sessionAfterAway(millis: Long) = TourSession().apply {
        mainShown = true
        gameShown = true
        onLeave(1_000)
        onReturn(1_000 + millis)
    }

    @Test
    fun aShortBreakKeepsTheSession() {
        val session = sessionAfterAway(TourSession.NEW_SESSION_AFTER_MS - 1)
        assertTrue(session.mainShown && session.gameShown)
    }

    @Test
    fun aLongBreakStartsANewSession() {
        val session = sessionAfterAway(TourSession.NEW_SESSION_AFTER_MS)
        assertFalse(session.mainShown || session.gameShown)
    }

    @Test
    fun choosingPicturesHasNoPictureStepAndPromisesNoHints() {
        val steps = Tour.game(AnswerMode.PICTURES)
        assertTrue(steps.none { it.target == TourTarget.PICTURE })
        assertTrue(steps.none { it.text == R.string.tour_help_hints })
    }
}
