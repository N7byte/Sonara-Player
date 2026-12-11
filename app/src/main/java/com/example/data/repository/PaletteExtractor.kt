package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.palette.graphics.Palette
import com.example.domain.model.DynamicPaletteColors
import com.example.domain.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PaletteExtractor(private val context: Context) {

    private val cache = LruCache<String, DynamicPaletteColors>(32)

    suspend fun extractForSong(song: Song?): DynamicPaletteColors {
        val lightDefault = DynamicPaletteColors(
            primaryGlow = Color(0xFFFF7A45),
            secondaryGlow = Color(0xFF8B5CF6),
            deepBackdrop = Color(0xFFEDE9FF),
            accentColor = Color(0xFFFF6D38)
        )
        if (song == null) return lightDefault
        val cacheKey = "${song.id}_${song.artworkResId}_${song.artworkUri}"
        cache.get(cacheKey)?.let { return it }

        val extracted = withContext(Dispatchers.Default) {
            val bitmap = loadScaledBitmap(song)
            if (bitmap == null) {
                lightDefault
            } else {
                val palette = Palette.from(bitmap)
                    .maximumColorCount(16)
                    .generate()
                bitmap.recycle()

                val vibrant = palette.vibrantSwatch?.rgb?.let { Color(it) }
                    ?: palette.lightVibrantSwatch?.rgb?.let { Color(it) }
                    ?: Color(0xFFFF7A45)
                val secondary = palette.lightMutedSwatch?.rgb?.let { Color(it) }
                    ?: palette.mutedSwatch?.rgb?.let { Color(it) }
                    ?: Color(0xFF8B5CF6)
                val softWashSource = palette.lightVibrantSwatch?.rgb?.let { Color(it) }
                    ?: palette.lightMutedSwatch?.rgb?.let { Color(it) }
                    ?: vibrant

                val lightBackdrop = lerp(Color(0xFFF3F0FF), softWashSource, 0.24f)
                val accent = lerp(vibrant, Color(0xFFFF6D38), 0.35f)

                DynamicPaletteColors(
                    primaryGlow = vibrant,
                    secondaryGlow = secondary,
                    deepBackdrop = lightBackdrop,
                    accentColor = accent
                )
            }
        }
        cache.put(cacheKey, extracted)
        return extracted
    }

    private fun loadScaledBitmap(song: Song): Bitmap? {
        val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
        return runCatching {
            when {
                song.artworkUri != null -> {
                    context.contentResolver.openInputStream(Uri.parse(song.artworkUri))?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, opts)
                    }
                }
                song.artworkResId != null -> {
                    BitmapFactory.decodeResource(context.resources, song.artworkResId, opts)
                }
                else -> null
            }
        }.getOrNull()
    }
}
