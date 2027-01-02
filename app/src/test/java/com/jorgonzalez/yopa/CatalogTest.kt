package com.jorgonzalez.yopa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogTest {

    @Test
    fun spanishFridgeIsFrigorificoAndNeveraIsAccepted() {
        val fridge = Catalog.items.first { it.id == "fridge" }
        assertEquals("frigorífico", Catalog.itemName(fridge, "es"))
        listOf("frigorifico", "nevera", "la nevera").forEach { typed ->
            assertTrue(typed, Answers.matches(typed, Catalog.acceptedAnswers(fridge, "es"), "es"))
        }
    }

    @Test
    fun everyItemHasANameInEveryLanguage() {
        Catalog.items.forEach { item ->
            Catalog.LANGUAGES.forEach { lang ->
                val name = item.names[lang]
                assertTrue("${item.id} misses $lang", !name.isNullOrBlank())
            }
        }
    }

    @Test
    fun everyCategoryHasANameInEveryLanguage() {
        Catalog.categories.forEach { category ->
            Catalog.LANGUAGES.forEach { lang ->
                assertTrue("${category.id} misses $lang", !category.names[lang].isNullOrBlank())
            }
        }
    }

    @Test
    fun itemIdsAreUniqueAndBelongToAKnownCategory() {
        assertEquals(Catalog.items.size, Catalog.items.map { it.id }.toSet().size)
        val known = Catalog.categories.map { it.id }.toSet()
        assertTrue(Catalog.items.all { it.category in known && it.category != Catalog.MIX })
    }

    @Test
    fun everyTopicHasItems() {
        Catalog.categories.filter { it.id != Catalog.MIX }.forEach { category ->
            assertTrue(category.id, Catalog.itemsIn(category.id).isNotEmpty())
        }
    }

    @Test
    fun itemNamesAreUniquePerTopicAndLanguage() {
        // Across topics a name may repeat: "orange" is a fruit and a color. Choices never offers both.
        Catalog.LANGUAGES.forEach { lang ->
            Catalog.items.groupBy { it.category }.forEach { (topic, items) ->
                val names = items.map { Catalog.itemName(it, lang).lowercase() }
                assertEquals("duplicate name in $topic, $lang", names.size, names.toSet().size)
            }
        }
    }

    @Test
    fun everyColorHasItsOwnSwatch() {
        assertEquals(Catalog.itemsIn("colors").map { it.id }.toSet(), Pictures.SWATCHES.keys)
        assertEquals(Pictures.SWATCHES.size, Pictures.SWATCHES.values.toSet().size)
    }

    @Test
    fun noAnswerIsAcceptedForTwoColors() {
        val colors = Catalog.itemsIn("colors")
        Catalog.LANGUAGES.forEach { lang ->
            colors.forEach { color ->
                Catalog.acceptedAnswers(color, lang).forEach { answer ->
                    val matching = colors.filter { Answers.matches(answer, Catalog.acceptedAnswers(it, lang), lang) }
                    assertEquals("$answer in $lang", listOf(color), matching)
                }
            }
        }
    }

    @Test
    fun theFruitAndTheColorOrangeAreNeverOfferedTogether() {
        val color = Catalog.items.first { it.id == "color_orange" }
        val fruit = Catalog.items.first { it.id == "orange" }
        val options = Choices.build(color, listOf(color, fruit), "es")
        assertEquals(listOf(color), options)
    }

    @Test
    fun theRaincoatIsAChubasqueroAndImpermeableIsAccepted() {
        val raincoat = Catalog.items.single { it.id == "raincoat" }
        assertEquals("chubasquero", Catalog.itemName(raincoat, "es"))
        val answers = Catalog.acceptedAnswers(raincoat, "es")
        for (typed in listOf("chubasquero", "un chubasquero", "impermeable", "el impermeable")) {
            assertTrue(typed, Answers.matches(typed, answers, "es"))
        }
    }

    @Test
    fun peanutsAreNutsAndNotLegumes() {
        assertEquals("nuts", Catalog.items.single { it.id == "peanuts" }.category)
    }

    @Test
    fun noAnswerIsAcceptedForTwoNuts() {
        val nuts = Catalog.itemsIn("nuts")
        Catalog.LANGUAGES.forEach { lang ->
            nuts.forEach { nut ->
                Catalog.acceptedAnswers(nut, lang).forEach { answer ->
                    val matching = nuts.filter { Answers.matches(answer, Catalog.acceptedAnswers(it, lang), lang) }
                    assertEquals("$answer in $lang", listOf(nut), matching)
                }
            }
        }
    }

    @Test
    fun spanishPluralOfNuezIsAccepted() {
        val walnut = Catalog.items.first { it.id == "walnut" }
        assertTrue(Answers.matches("las nueces", Catalog.acceptedAnswers(walnut, "es"), "es"))
    }
}
