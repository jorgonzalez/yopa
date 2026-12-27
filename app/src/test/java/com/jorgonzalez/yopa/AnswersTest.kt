package com.jorgonzalez.yopa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnswersTest {

    @Test
    fun normalizeIgnoresCaseAccentsAndSpaces() {
        assertEquals("manzana", Answers.normalize("  MANZANA  ", "es"))
        assertEquals("cafe", Answers.normalize("Café", "fr"))
        assertEquals("cartof", Answers.normalize("cărtof", "ro"))
    }

    @Test
    fun normalizeDropsArticlesOfTheLanguage() {
        assertEquals("manzana", Answers.normalize("la manzana", "es"))
        assertEquals("apple", Answers.normalize("the apple", "en"))
        assertEquals("apfel", Answers.normalize("der Apfel", "de"))
        assertEquals("gatto", Answers.normalize("il gatto", "it"))
    }

    @Test
    fun normalizeDropsFillerWordsAndPunctuation() {
        assertEquals("huile olive", Answers.normalize("huile d'olive", "fr"))
        assertEquals("aceite oliva", Answers.normalize("aceite de oliva", "es"))
    }

    @Test
    fun matchesTheNameAndItsPlural() {
        assertTrue(Answers.matches("Manzana", listOf("manzana"), "es"))
        assertTrue(Answers.matches("manzanas", listOf("manzana"), "es"))
        assertTrue(Answers.matches("sac a main", listOf("sac à main"), "fr"))
    }

    @Test
    fun matchesSynonyms() {
        assertTrue(Answers.matches("pants", listOf("trousers", "pants"), "en"))
    }

    @Test
    fun rejectsWrongOrEmptyAnswers() {
        assertFalse(Answers.matches("pera", listOf("manzana"), "es"))
        assertFalse(Answers.matches("   ", listOf("manzana"), "es"))
        assertFalse(Answers.matches("la", listOf("manzana"), "es"))
    }

    @Test
    fun catalogAcceptsTheSynonymsOfItsLanguage() {
        val trousers = Catalog.items.first { it.id == "trousers" }
        assertTrue(Answers.matches("pants", Catalog.acceptedAnswers(trousers, "en"), "en"))
        assertFalse(Answers.matches("pants", Catalog.acceptedAnswers(trousers, "es"), "es"))
    }
}

class HintsTest {

    @Test
    fun firstLetterMasksTheRest() {
        assertEquals("C _ _ _ _ _", Hints.firstLetter("cherry"))
    }

    @Test
    fun firstAndLastLetterAreShown() {
        assertEquals("C _ _ _ _ Y", Hints.firstAndLast("cherry"))
    }

    @Test
    fun wordsAreSeparatedByThreeSpaces() {
        assertEquals("S _ _   M _ _ _", Hints.firstLetter("sac main"))
        assertEquals("S _ C   M _ _ N", Hints.firstAndLast("sac main"))
    }

    @Test
    fun punctuationInsideAWordIsKept() {
        assertEquals("P _ _ - _ _ _ _", Hints.firstLetter("pré-vert"))
    }
}
