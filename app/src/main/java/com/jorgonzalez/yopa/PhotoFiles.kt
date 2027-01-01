package com.jorgonzalez.yopa

import java.io.File

/** The picture files of one own item: `{prefix}{slot}.webp`, slots 1 to [slots]. The slot is the order shown. */
internal class PhotoFiles(private val folder: File, private val prefix: String, private val slots: Int) {
    private fun file(slot: Int) = File(folder, "$prefix$slot.webp")

    fun existing(): List<File> = (1..slots).map(::file).filter { it.exists() }

    /** The file for a new picture, after the others. Null when every slot is taken. */
    fun nextFree(): File? {
        closeGaps()
        return (1..slots).map(::file).firstOrNull { !it.exists() }
    }

    /** Deletes the picture at [index] (0-based, in the order shown). The later ones move up. */
    fun remove(index: Int) {
        existing().getOrNull(index)?.delete()
        closeGaps()
    }

    /** Swaps the pictures at [a] and [b] (0-based, in the order shown). Does nothing when one does not exist. */
    fun swap(a: Int, b: Int) {
        val files = existing()
        val first = files.getOrNull(a) ?: return
        val second = files.getOrNull(b) ?: return
        if (a == b) return
        val aside = File(folder, "${prefix}moving.webp")
        if (!first.renameTo(aside)) return
        if (second.renameTo(first)) aside.renameTo(second) else aside.renameTo(first)
    }

    private fun closeGaps() {
        existing().forEachIndexed { i, file -> if (file != file(i + 1)) file.renameTo(file(i + 1)) }
    }
}
