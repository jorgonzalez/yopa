package com.jorgonzalez.yopa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class PhotoFilesTest {
    @get:Rule
    val folder = TemporaryFolder()

    private fun photos() = PhotoFiles(folder.root, "topic_item_", 4)

    private fun write(vararg slots: Pair<Int, String>) =
        slots.forEach { (slot, text) -> File(folder.root, "topic_item_$slot.webp").writeText(text) }

    private fun shown() = photos().existing().map { it.readText() }

    @Test
    fun swapChangesTheOrderAndKeepsEveryPicture() {
        write(1 to "a", 2 to "b", 3 to "c")
        photos().swap(2, 1)
        assertEquals(listOf("a", "c", "b"), shown())
        photos().swap(1, 0)
        assertEquals(listOf("c", "a", "b"), shown())
        assertEquals(3, folder.root.listFiles()!!.size)
    }

    @Test
    fun swapPastTheEndsDoesNothing() {
        write(1 to "a", 2 to "b")
        photos().swap(0, -1)
        photos().swap(1, 2)
        assertEquals(listOf("a", "b"), shown())
    }

    @Test
    fun removeDeletesOnlyThatPictureAndANewOneGoesLast() {
        write(1 to "a", 2 to "b", 3 to "c")
        photos().remove(0)
        assertEquals(listOf("b", "c"), shown())
        photos().nextFree()!!.writeText("d")
        assertEquals(listOf("b", "c", "d"), shown())
    }

    @Test
    fun gapsLeftByOlderVersionsAreHandled() {
        write(2 to "b", 4 to "d")
        photos().swap(0, 1)
        assertEquals(listOf("d", "b"), shown())
        photos().nextFree()!!.writeText("e")
        assertEquals(listOf("d", "b", "e"), shown())
    }

    @Test
    fun fourPicturesIsTheMaximumAndOtherItemsAreUntouched() {
        write(1 to "a", 2 to "b", 3 to "c", 4 to "d")
        val other = File(folder.root, "topic_other_1.webp").apply { writeText("x") }
        assertNull(photos().nextFree())
        photos().remove(3)
        assertEquals("x", other.readText())
    }
}
