package com.jorgonzalez.yopa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogTest {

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
    fun everyCategoryHasEnoughItemsForTheLargestRun() {
        Catalog.categories.filter { it.id != Catalog.MIX }.forEach { category ->
            val count = Catalog.itemsIn(category.id).size
            assertTrue("${category.id} has $count items", count >= 5)
        }
    }

    @Test
    fun itemNamesAreUniquePerLanguage() {
        Catalog.LANGUAGES.forEach { lang ->
            val names = Catalog.items.map { Catalog.itemName(it, lang).lowercase() }
            assertEquals("duplicate name in $lang", names.size, names.toSet().size)
        }
    }
}
