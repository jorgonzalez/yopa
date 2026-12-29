package com.jorgonzalez.yopa

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Picture files bundled in `assets/images/`. Missing files are simply skipped. */
object Pictures {
    /** Up to four pictures per item, named `{category}_{item}_{slot}.webp`, in `arasaac/`, `icons/`, `photos/` or `images/`. */
    const val SLOTS = 4

    /** Asset paths of the photos for one item that exist, in order. */
    fun itemPaths(context: Context, item: Item): List<String> {
        if (CustomContent.isOwn(item.id)) return CustomContent.photoPaths(item.category, item.id)
        val listed = PICTURE_DIRS.associateWith { dir -> context.assets.list(dir)?.toSet().orEmpty() }
        return (1..SLOTS).mapNotNull { slot ->
            val file = "${item.category}_${item.id}_$slot.webp"
            PICTURE_DIRS.firstOrNull { dir -> file in listed.getValue(dir) }?.let { "$it/$file" }
        }
    }

    /** Asset path of a category thumbnail, or null when there is none yet. */
    fun categoryPath(context: Context, categoryId: String): String? {
        val file = "$categoryId.webp"
        val available = context.assets.list("$DIR/categories")?.toSet().orEmpty()
        return if (file in available) "$DIR/categories/$file" else null
    }

    private const val DIR = "images"

    /** Folders searched for each slot. Each has its own licence: see IMAGE-LICENSES.md. */
    private val PICTURE_DIRS = listOf("$DIR/arasaac", "$DIR/icons", "$DIR/photos", DIR)
}

/** Decodes an asset image off the main thread. Null while loading, or when [path] is null or missing. */
@Composable
fun rememberAsset(path: String?): State<ImageBitmap?> {
    val context = LocalContext.current
    val picture = remember(path) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(path) {
        picture.value = if (path == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    if (path.startsWith(CustomContent.FILE_PREFIX)) {
                        BitmapFactory.decodeFile(path.removePrefix(CustomContent.FILE_PREFIX))?.asImageBitmap()
                    } else {
                        context.assets.open(path).use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
                    }
                }.getOrNull()
            }
        }
    }
    return picture
}
