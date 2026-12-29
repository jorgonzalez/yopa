package com.jorgonzalez.yopa

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.exifinterface.media.ExifInterface
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.security.SecureRandom

/** A topic the player made. Its name is used in every language. */
data class OwnTopic(val id: String, val emoji: String, val name: String)

/** An item the player made, in one of their topics. Its name is used in every language. */
data class OwnItem(val id: String, val topic: String, val name: String, val synonyms: List<String> = emptyList())

/**
 * Topics and items the player made, kept in the app's private storage. Their ids start with
 * [PREFIX], so they never clash with built-in content. Photos are 512 px squares, up to four per item.
 */
object CustomContent {
    const val PREFIX = "own_"
    val LANGUAGES_ALL: List<String> = listOf("es", "en", "fr", "de", "fi", "it", "pt", "ro")
    const val PHOTO_SLOTS = 4
    const val FILE_PREFIX = "file:"
    private const val PHOTO_SIZE = 512

    var topics by mutableStateOf<List<OwnTopic>>(emptyList())
        private set

    var items by mutableStateOf<List<OwnItem>>(emptyList())
        private set

    private var folder: File? = null

    /** Loads the saved topics and items. Call once at launch, before any screen is drawn. */
    fun init(context: Context) {
        val dir = File(context.filesDir, "own").apply { mkdirs() }
        folder = dir
        val file = File(dir, "content.json")
        if (!file.exists()) return
        // Leftover pictures are only removed after the saved file has loaded, so a read error cannot wipe them.
        val loaded = runCatching {
            val root = JSONObject(file.readText())
            val savedTopics = root.getJSONArray("topics")
            val savedItems = root.getJSONArray("items")
            topics = List(savedTopics.length()) { i ->
                savedTopics.getJSONObject(i).let { OwnTopic(it.getString("id"), it.getString("emoji"), it.getString("name")) }
            }
            items = List(savedItems.length()) { i ->
                savedItems.getJSONObject(i).let { json ->
                    val other = json.optJSONArray("synonyms")
                    OwnItem(
                        id = json.getString("id"),
                        topic = json.getString("topic"),
                        name = json.getString("name"),
                        synonyms = List(other?.length() ?: 0) { other!!.getString(it) },
                    )
                }
            }
        }.isSuccess
        if (loaded) removeOrphanPictures()
    }

    fun isOwn(id: String): Boolean = id.startsWith(PREFIX)

    fun addTopic(emoji: String, name: String): OwnTopic {
        val topic = OwnTopic(newId(), emoji.trim().ifEmpty { "📁" }, name.trim())
        topics = topics + topic
        save()
        return topic
    }

    fun renameTopic(id: String, emoji: String, name: String) {
        topics = topics.map { if (it.id == id) it.copy(emoji = emoji.trim().ifEmpty { "📁" }, name = name.trim()) else it }
        save()
    }

    fun deleteTopic(id: String) {
        removeFilesStartingWith("${id}_")
        items = items.filterNot { it.topic == id }
        topics = topics.filterNot { it.id == id }
        save()
    }

    fun addItem(topic: String, name: String): OwnItem {
        val item = OwnItem(newId(), topic, name.trim())
        items = items + item
        save()
        return item
    }

    fun renameItem(id: String, name: String, synonyms: List<String>) {
        val cleaned = synonyms.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        items = items.map { if (it.id == id) it.copy(name = name.trim(), synonyms = cleaned) else it }
        save()
    }

    /** Other names and plurals the player may also answer with. Empty for built-in items. */
    fun synonymsOf(itemId: String): List<String> = items.firstOrNull { it.id == itemId }?.synonyms.orEmpty()

    fun deleteItem(id: String) {
        items.firstOrNull { it.id == id }?.let { removePhotos(it.topic, it.id) }
        items = items.filterNot { it.id == id }
        save()
    }

    /** The photos of an item that exist, as paths the picture loader understands, in slot order. */
    fun photoPaths(category: String, itemId: String): List<String> =
        (1..PHOTO_SLOTS).mapNotNull { slot ->
            photoFile(category, itemId, slot).takeIf { it.exists() }?.let { FILE_PREFIX + it.path }
        }

    fun photoCount(category: String, itemId: String): Int = photoPaths(category, itemId).size

    /** Saves a photo in the first free slot. [open] is called once per pass, so it must be able to reopen the source. */
    fun addPhoto(topic: String, itemId: String, open: () -> InputStream?): Boolean {
        val slot = (1..PHOTO_SLOTS).firstOrNull { !photoFile(topic, itemId, it).exists() } ?: return false
        return savePhoto(open, photoFile(topic, itemId, slot))
    }

    /** Removes the photo at [index] (0-based, in the order shown). */
    fun removePhoto(topic: String, itemId: String, index: Int) {
        val existing = (1..PHOTO_SLOTS).map { photoFile(topic, itemId, it) }.filter { it.exists() }
        existing.getOrNull(index)?.delete()
    }

    /** Where the camera writes its full-size photo before it is cropped and saved. */
    fun cameraFile(): File = File(folder ?: error("CustomContent not initialised"), "camera.jpg")

    /** Deletes every picture file of one item, whatever slot it is in. */
    private fun removePhotos(topic: String, itemId: String) {
        removeFilesStartingWith("${topic}_${itemId}_")
    }

    /** Deletes the picture files whose names start with [prefix]. */
    private fun removeFilesStartingWith(prefix: String) {
        folder?.listFiles()?.filter { it.name.startsWith(prefix) }?.forEach { it.delete() }
    }

    /** Deletes picture files that belong to no saved item, such as leftovers of an interrupted delete. */
    private fun removeOrphanPictures() {
        val dir = folder ?: return
        val owned = items.map { "${it.topic}_${it.id}_" }
        dir.listFiles()
            ?.filter { it.name.endsWith(".webp") && owned.none { prefix -> it.name.startsWith(prefix) } }
            ?.forEach { it.delete() }
    }

    private fun photoFile(topic: String, itemId: String, slot: Int): File =
        File(folder ?: error("CustomContent not initialised"), "${topic}_${itemId}_$slot.webp")

    /** Decodes, turns upright, crops to a centred square and saves as a WebP picture. */
    private fun savePhoto(open: () -> InputStream?, dest: File): Boolean {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open()?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false

        var sample = 1
        while (bounds.outWidth / (sample * 2) >= PHOTO_SIZE && bounds.outHeight / (sample * 2) >= PHOTO_SIZE) sample *= 2
        val raw = open()?.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) }
            ?: return false
        val orientation = open()?.use {
            ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        } ?: ExifInterface.ORIENTATION_NORMAL
        val upright = rotate(raw, orientation)

        val side = minOf(upright.width, upright.height)
        val square = Bitmap.createBitmap(upright, (upright.width - side) / 2, (upright.height - side) / 2, side, side)
        val scaled = Bitmap.createScaledBitmap(square, PHOTO_SIZE, PHOTO_SIZE, true)
        dest.outputStream().use { scaled.compress(Bitmap.CompressFormat.WEBP, 85, it) }
        return true
    }

    private fun rotate(bitmap: Bitmap, orientation: Int): Bitmap {
        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> return bitmap
        }
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun save() {
        val dir = folder ?: return
        val root = JSONObject()
        root.put("topics", JSONArray(topics.map { JSONObject().put("id", it.id).put("emoji", it.emoji).put("name", it.name) }))
        root.put(
            "items",
            JSONArray(
                items.map { item ->
                    JSONObject()
                        .put("id", item.id)
                        .put("topic", item.topic)
                        .put("name", item.name)
                        .put("synonyms", JSONArray(item.synonyms))
                },
            ),
        )
        File(dir, "content.json").writeText(root.toString())
    }

    private val random = SecureRandom()

    private fun newId(): String = PREFIX + (1..8).map { "0123456789abcdef"[random.nextInt(16)] }.joinToString("")
}
