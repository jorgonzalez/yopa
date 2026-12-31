package com.jorgonzalez.yopa

import kotlin.random.Random

/** Wrong attempts on one item before the answer is shown. */
const val REVEAL_AFTER_WRONG = 5

enum class Phase { ASKING, SOLVED, REVEALED, FINISHED }

/**
 * One run. [items] is the list of targets, [index] the current one.
 * Hints: 3 wrong -> first letter; 4 wrong -> first and last letter; [revealAfter] wrong -> answer shown.
 */
data class GameState(
    val items: List<Item>,
    val index: Int = 0,
    val wrong: Int = 0,
    val phase: Phase = Phase.ASKING,
    val correct: Int = 0,
    val revealAfter: Int = REVEAL_AFTER_WRONG,
) {
    val current: Item get() = items[index]

    /** 0 = no hint, 1 = first letter, 2 = first and last letter. */
    val hintLevel: Int
        get() = when {
            wrong >= 4 -> 2
            wrong == 3 -> 1
            else -> 0
        }

    /** Records one answer for the current item. Answers after the item is finished are ignored. */
    fun attempt(isCorrect: Boolean): GameState = when {
        phase != Phase.ASKING -> this
        isCorrect -> copy(phase = Phase.SOLVED, correct = correct + 1)
        wrong + 1 >= revealAfter -> copy(wrong = wrong + 1, phase = Phase.REVEALED)
        else -> copy(wrong = wrong + 1)
    }

    /** Moves to the next item, or finishes the run after the last one. */
    fun next(): GameState =
        if (index + 1 >= items.size) copy(phase = Phase.FINISHED)
        else copy(index = index + 1, wrong = 0, phase = Phase.ASKING)
}

object RunBuilder {
    /**
     * Picks [count] items from [pool], without repeats until the pool is used up.
     * If [count] is larger than the pool, the items repeat in new random order.
     */
    fun pick(pool: List<Item>, count: Int, random: Random = Random.Default): List<Item> {
        require(pool.isNotEmpty() && count > 0) { "need items and a positive count" }
        val picked = ArrayList<Item>(count)
        while (picked.size < count) {
            picked.addAll(pool.shuffled(random).take(count - picked.size))
        }
        return picked
    }
}

object Choices {
    /**
     * Four options for the "pick from 4" mode: the target plus three other items
     * from [pool] whose name in [lang] differs, in random order.
     */
    fun build(target: Item, pool: List<Item>, lang: String, random: Random = Random.Default): List<Item> {
        val targetName = Catalog.itemName(target, lang)
        val distractors = pool
            .filter { it.id != target.id && Catalog.itemName(it, lang) != targetName }
            .distinctBy { Catalog.itemName(it, lang) }
            .shuffled(random)
            .take(3)
        return (distractors + target).shuffled(random)
    }
}
