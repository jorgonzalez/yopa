package com.jorgonzalez.yopa

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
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
        if (item.id in SWATCHES) return listOf(SWATCH_PREFIX + item.id)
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

    /** Items of the colors topic: a plain patch of this color, drawn here instead of loaded from a file. */
    val SWATCHES: Map<String, Int> = mapOf(
        "color_red" to 0xFFDD1111.toInt(),
        "color_blue" to 0xFF1557D6.toInt(),
        "color_yellow" to 0xFFFFE000.toInt(),
        "color_green" to 0xFF1E9E3A.toInt(),
        "color_orange" to 0xFFFF8000.toInt(),
        "color_pink" to 0xFFFF8AC0.toInt(),
        "color_purple" to 0xFF7B1FA2.toInt(),
        "color_brown" to 0xFF7A4520.toInt(),
        "color_black" to 0xFF000000.toInt(),
        "color_white" to 0xFFFFFFFF.toInt(),
        "color_gray" to 0xFF8C8C8C.toInt(),
    )

    const val SWATCH_PREFIX = "swatch:"

    /** A square patch of color. The outline keeps white visible on the white picture background. */
    fun swatch(color: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(SWATCH_SIZE, SWATCH_SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(color)
        val edge = SWATCH_SIZE.toFloat()
        val outline = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = SWATCH_OUTLINE * 2 // half of the stroke falls outside the bitmap
            this.color = 0xFF555555.toInt()
        }
        canvas.drawRect(0f, 0f, edge, edge, outline)
        return bitmap
    }

    private const val SWATCH_SIZE = 512
    private const val SWATCH_OUTLINE = 6f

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
                    if (path.startsWith(Pictures.SWATCH_PREFIX)) {
                        val color = Pictures.SWATCHES.getValue(path.removePrefix(Pictures.SWATCH_PREFIX))
                        Pictures.swatch(color).asImageBitmap()
                    } else if (path.startsWith(CustomContent.FILE_PREFIX)) {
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
