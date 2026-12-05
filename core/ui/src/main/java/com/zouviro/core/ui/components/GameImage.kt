package com.zouviro.core.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Constraints
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private object GameImageCache {

    private val cache = object : LruCache<String, Bitmap>(8 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return value.byteCount / 1024
        }
    }

    fun get(key: String): Bitmap? = cache.get(key)

    fun put(key: String, bitmap: Bitmap) {
        cache.put(key, bitmap)
    }
}

@Composable
fun GameImage(
    imagePath: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current

    BoxWithConstraints(modifier = modifier) {
        val targetWidth = constraints.maxWidth
            .takeUnless { it == Constraints.Infinity } ?: 1024

        val targetHeight = constraints.maxHeight
            .takeUnless { it == Constraints.Infinity } ?: 1024

        val bitmapState = produceState<Bitmap?>(
            initialValue = null,
            imagePath,
            targetWidth,
            targetHeight
        ) {
            value = if (imagePath.isNullOrBlank()) {
                null
            } else {
                withContext(Dispatchers.IO) {
                    try {
                        val bitmapKey = "$imagePath:$targetWidth:$targetHeight"

                        GameImageCache.get(bitmapKey) ?: run {
                            val bounds = BitmapFactory.Options().apply {
                                inJustDecodeBounds = true
                            }

                            context.assets.open(imagePath).use {
                                BitmapFactory.decodeStream(it, null, bounds)
                            }

                            val options = BitmapFactory.Options().apply {
                                inSampleSize = calculateInSampleSize(
                                    bounds.outWidth,
                                    bounds.outHeight,
                                    targetWidth,
                                    targetHeight
                                )
                            }

                            val bitmap = context.assets.open(imagePath).use {
                                BitmapFactory.decodeStream(it, null, options)
                            }

                            bitmap?.let {
                                GameImageCache.put(bitmapKey, it)
                            }

                            bitmap
                        }
                    } catch (_: Exception) {
                        null
                    }
                }
            }
        }

        val bitmap = bitmapState.value

        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Image unavailable",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

private fun calculateInSampleSize(
    imageWidth: Int,
    imageHeight: Int,
    requestedWidth: Int,
    requestedHeight: Int
): Int {
    if (
        imageWidth <= 0 ||
        imageHeight <= 0 ||
        requestedWidth <= 0 ||
        requestedHeight <= 0
    ) {
        return 1
    }

    var sampleSize = 1

    val halfWidth = imageWidth / 2
    val halfHeight = imageHeight / 2

    while (
        halfWidth / sampleSize >= requestedWidth &&
        halfHeight / sampleSize >= requestedHeight
    ) {
        sampleSize *= 2
    }

    return sampleSize
}