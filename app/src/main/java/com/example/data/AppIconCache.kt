package com.example.data

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Immutable
data class CachedAppVisual(
    val bitmap: ImageBitmap,
    val isWideBanner: Boolean
)

/**
 * Memory-bounded icon/banner cache tuned for 2 GB RAM Android TV devices.
 * Caps total cached bitmaps and downscales oversized app drawables so scrolling remains smooth
 * without pressure on Dalvik/ART heap.
 */
class AppIconCache(
    context: Context,
    maxEntries: Int = 48
) {
    private val pm: PackageManager = context.packageManager
    private val cache = LruCache<String, CachedAppVisual>(maxEntries)

    suspend fun loadVisual(
        packageName: String,
        activityName: String,
        preferBanner: Boolean
    ): CachedAppVisual? {
        val key = "$packageName/$activityName/$preferBanner"
        cache.get(key)?.let { return it }

        return withContext(Dispatchers.IO) {
            cache.get(key)?.let { return@withContext it }

            val component = ComponentName(packageName, activityName)
            var isBanner = false
            val drawable: Drawable? = try {
                if (preferBanner) {
                    val banner = pm.getActivityBanner(component)
                        ?: pm.getApplicationBanner(packageName)
                    if (banner != null) {
                        isBanner = true
                        banner
                    } else {
                        pm.getActivityIcon(component)
                    }
                } else {
                    pm.getActivityIcon(component)
                }
            } catch (_: Exception) {
                try {
                    pm.getApplicationIcon(packageName)
                } catch (_: Exception) {
                    null
                }
            }

            if (drawable == null) return@withContext null

            val targetWidth = if (isBanner) 240 else 96
            val targetHeight = if (isBanner) 135 else 96
            val bitmap = drawableToBoundedBitmap(drawable, targetWidth, targetHeight)
            val visual = CachedAppVisual(
                bitmap = bitmap.asImageBitmap(),
                isWideBanner = isBanner
            )
            cache.put(key, visual)
            visual
        }
    }

    fun evict(packageName: String) {
        val snapshot = cache.snapshot()
        snapshot.keys.filter { it.startsWith("$packageName/") }.forEach { cache.remove(it) }
    }

    fun clear() {
        cache.evictAll()
    }

    private fun drawableToBoundedBitmap(
        drawable: Drawable,
        maxWidth: Int,
        maxHeight: Int
    ): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val src = drawable.bitmap
            if (src.width <= maxWidth && src.height <= maxHeight && !src.isRecycled) {
                return src
            }
            val scale = minOf(
                maxWidth.toFloat() / src.width.coerceAtLeast(1),
                maxHeight.toFloat() / src.height.coerceAtLeast(1)
            ).coerceAtMost(1f)
            val w = (src.width * scale).toInt().coerceAtLeast(1)
            val h = (src.height * scale).toInt().coerceAtLeast(1)
            return Bitmap.createScaledBitmap(src, w, h, true)
        }

        val intrinsicW = drawable.intrinsicWidth.takeIf { it > 0 } ?: maxWidth
        val intrinsicH = drawable.intrinsicHeight.takeIf { it > 0 } ?: maxHeight
        val scale = minOf(
            maxWidth.toFloat() / intrinsicW,
            maxHeight.toFloat() / intrinsicH
        ).coerceAtMost(1f)
        val outW = (intrinsicW * scale).toInt().coerceAtLeast(1)
        val outH = (intrinsicH * scale).toInt().coerceAtLeast(1)

        val bitmap = createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
