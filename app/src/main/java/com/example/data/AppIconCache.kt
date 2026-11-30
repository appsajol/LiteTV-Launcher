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
    val isWideBanner: Boolean,
    val aspectRatio: Float
)

/**
 * Memory-bounded icon/banner cache tuned for 2 GB RAM Android TV devices.
 * Preserves each drawable's true aspect ratio so icons and TV banners never appear squished.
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
            var bannerCandidate: Drawable? = null
            if (preferBanner) {
                bannerCandidate = try {
                    pm.getActivityBanner(component) ?: pm.getApplicationBanner(packageName)
                } catch (_: Exception) {
                    null
                }
            }

            val iconFallback: Drawable? by lazy {
                try {
                    pm.getActivityIcon(component)
                } catch (_: Exception) {
                    try {
                        pm.getApplicationIcon(packageName)
                    } catch (_: Exception) {
                        null
                    }
                }
            }

            val chosenDrawable = bannerCandidate ?: iconFallback ?: return@withContext null

            val intrinsicW = chosenDrawable.intrinsicWidth
            val intrinsicH = chosenDrawable.intrinsicHeight
            val naturalRatio = if (intrinsicW > 0 && intrinsicH > 0) {
                intrinsicW.toFloat() / intrinsicH.toFloat()
            } else {
                1f
            }

            // Only treat as a wide banner if the drawable itself is genuinely widescreen (>= 1.35:1)
            val isWideBanner = bannerCandidate != null && naturalRatio >= 1.35f

            val maxW = if (isWideBanner) 256 else 112
            val maxH = if (isWideBanner) 144 else 112
            val bitmap = drawableToAspectPreservingBitmap(chosenDrawable, maxW, maxH)
            val actualRatio = if (bitmap.height > 0) {
                bitmap.width.toFloat() / bitmap.height.toFloat()
            } else {
                1f
            }

            val visual = CachedAppVisual(
                bitmap = bitmap.asImageBitmap(),
                isWideBanner = isWideBanner,
                aspectRatio = actualRatio.coerceIn(0.5f, 3.0f)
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

    private fun drawableToAspectPreservingBitmap(
        drawable: Drawable,
        maxWidth: Int,
        maxHeight: Int
    ): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val src = drawable.bitmap
            if (!src.isRecycled && src.width > 0 && src.height > 0) {
                if (src.width <= maxWidth && src.height <= maxHeight) {
                    return src
                }
                val scale = minOf(
                    maxWidth.toFloat() / src.width,
                    maxHeight.toFloat() / src.height
                ).coerceAtMost(1f)
                val w = (src.width * scale).toInt().coerceAtLeast(1)
                val h = (src.height * scale).toInt().coerceAtLeast(1)
                return Bitmap.createScaledBitmap(src, w, h, true)
            }
        }

        val intrinsicW = drawable.intrinsicWidth
        val intrinsicH = drawable.intrinsicHeight
        val (outW, outH) = if (intrinsicW > 0 && intrinsicH > 0) {
            val scale = minOf(
                maxWidth.toFloat() / intrinsicW,
                maxHeight.toFloat() / intrinsicH
            ).coerceAtMost(1f)
            (intrinsicW * scale).toInt().coerceAtLeast(1) to
                (intrinsicH * scale).toInt().coerceAtLeast(1)
        } else {
            val side = minOf(maxWidth, maxHeight)
            side to side
        }

        val bitmap = createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
