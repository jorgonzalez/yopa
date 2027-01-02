package com.jorgonzalez.yopa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameStateTest {

    @Test
    fun withoutARevealEveryWrongTryCountsUntilTheRightOne() {
        var state = GameState(Catalog.itemsIn("fruits").take(2), revealAfter = Int.MAX_VALUE)
        repeat(12) { state = state.attempt(false) }
        assertEquals(Phase.ASKING, state.phase)
        assertEquals(12, state.wrong)
        assertEquals(Phase.SOLVED, state.attempt(true).phase)
    }

    private val items = Catalog.itemsIn("fruits").take(3)

    @Test
    fun hintsAppearAfterThreeAndFourWrongAttempts() {
        var state = GameState(items)
        state = state.attempt(false).attempt(false)
        assertEquals(0, state.hintLevel)
        state = state.attempt(false)
        assertEquals(1, state.hintLevel)
        state = state.attempt(false)
        assertEquals(2, state.hintLevel)
        assertEquals(Phase.ASKING, state.phase)
    }

    @Test
    fun answerIsRevealedAfterFiveWrongAttempts() {
        var state = GameState(items)
        repeat(4) { state = state.attempt(false) }
        assertEquals(Phase.ASKING, state.phase)
        state = state.attempt(false)
        assertEquals(Phase.REVEALED, state.phase)
        assertEquals(0, state.correct)
    }

    @Test
    fun correctAnswerAfterHintsCountsAsSolved() {
        val state = GameState(items).attempt(false).attempt(false).attempt(false).attempt(true)
        assertEquals(Phase.SOLVED, state.phase)
        assertEquals(1, state.correct)
    }

    @Test
    fun answersAreIgnoredOnceTheItemIsFinished() {
        val solved = GameState(items).attempt(true)
        assertEquals(solved, solved.attempt(false))
        assertEquals(solved, solved.attempt(true))
    }

    @Test
    fun nextResetsWrongCountAndFinishesAfterLastItem() {
        var state = GameState(items).attempt(false).attempt(true).next()
        assertEquals(1, state.index)
        assertEquals(0, state.wrong)
        assertEquals(Phase.ASKING, state.phase)

        state = state.attempt(true).next().attempt(true).next()
        assertEquals(Phase.FINISHED, state.phase)
        assertEquals(3, state.correct)
    }
}

class RunBuilderTest {

    private val pool = Catalog.itemsIn("animals")

    @Test
    fun pickHasNoRepeatsWhenThereAreEnoughItems() {
        val picked = RunBuilder.pick(pool, 5, Random(1))
        assertEquals(5, picked.size)
        assertEquals(5, picked.map { it.id }.toSet().size)
    }

    @Test
    fun pickRepeatsOnlyWhenTheRunIsLongerThanThePool() {
        val picked = RunBuilder.pick(pool, 20, Random(2))
        assertEquals(20, picked.size)
        assertTrue(picked.all { it in pool })
        assertEquals(pool.size, picked.take(pool.size).map { it.id }.toSet().size)
    }

    @Test
    fun mixDrawsFromEveryCategory() {
        val mix = Catalog.itemsIn(Catalog.MIX)
        assertEquals(Catalog.items.size, mix.size)
        assertEquals(Catalog.categories.map { it.id }.toSet() - Catalog.MIX, mix.map { it.category }.toSet())
    }
}

class ChoicesTest {

    @Test
    fun optionsHaveTheTargetAndThreeDistinctOthers() {
        val pool = Catalog.itemsIn("fruits")
        val target = pool.first()
        val options = Choices.build(target, pool, "en", Random(3))
        assertEquals(4, options.size)
        assertTrue(target in options)
        assertEquals(4, options.map { Catalog.itemName(it, "en") }.toSet().size)
        assertTrue(options.all { it.category == "fruits" })
    }

    @Test
    fun mixOptionsCanComeFromAnyCategory() {
        val target = Catalog.items.first()
        val options = Choices.build(target, Catalog.items, "es", Random(4))
        assertEquals(4, options.size)
        assertNotEquals(1, options.map { it.category }.toSet().size)
    }

    @Test
    fun lookalikesAreNeverOfferedTogether() {
        for (category in listOf("nuts", "fruits")) {
            val pool = Catalog.itemsIn(category)
            for (target in pool) repeat(200) { seed ->
                val ids = Choices.build(target, pool, "es", Random(seed)).map { it.id }
                assertEquals(4, ids.toSet().size)
                assertTrue(target.id in ids)
                Choices.LOOKALIKES.forEach { group -> assertTrue("$ids", ids.count { it in group } <= 1) }
            }
        }
    }

    @Test
    fun lookalikesFillTheGapsWhenThereAreTooFewItems() {
        val pool = Catalog.itemsIn("nuts").filter { it.id in setOf("chestnut", "hazelnut", "walnut", "almond") }
        assertEquals(pool.toSet(), Choices.build(pool.first(), pool, "es", Random(1)).toSet())
    }

    @Test
    fun lookalikesAreKnownItems() {
        val known = Catalog.items.map { it.id }.toSet()
        Choices.LOOKALIKES.forEach { assertTrue("$it", known.containsAll(it)) }
    }
}
