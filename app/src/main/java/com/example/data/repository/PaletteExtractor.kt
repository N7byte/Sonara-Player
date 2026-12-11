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

    private val cache = LruCache<String, DynamicPaletteColors>(24)

    suspend fun extractForSong(song: Song?): DynamicPaletteColors {
        if (song == null) return DynamicPaletteColors()
        val cacheKey = "${song.id}_${song.artworkResId}_${song.artworkUri}"
        cache.get(cacheKey)?.let { return it }

        val extracted = withContext(Dispatchers.Default) {
            val bitmap = loadScaledBitmap(song)
            if (bitmap == null) {
                DynamicPaletteColors()
            } else {
                val palette = Palette.from(bitmap)
                    .maximumColorCount(16)
                    .generate()
                bitmap.recycle()

                val defaultPrimary = Color(0xFFFF7A45)
                val defaultSecondary = Color(0xFF6D28D9)
                val defaultDeep = Color(0xFF141136)

                val vibrant = palette.vibrantSwatch?.rgb?.let { Color(it) }
                    ?: palette.lightVibrantSwatch?.rgb?.let { Color(it) }
                    ?: defaultPrimary
                val secondary = palette.mutedSwatch?.rgb?.let { Color(it) }
                    ?: palette.darkVibrantSwatch?.rgb?.let { Color(it) }
                    ?: defaultSecondary
                val darkMuted = palette.darkMutedSwatch?.rgb?.let { Color(it) }
                    ?: palette.darkVibrantSwatch?.rgb?.let { Color(it) }
                    ?: defaultDeep

                val deepBackdrop = lerp(Color(0xFF0E0C28), darkMuted, 0.55f)
                val accent = lerp(vibrant, Color(0xFFFF7A45), 0.35f)

                DynamicPaletteColors(
                    primaryGlow = vibrant,
                    secondaryGlow = secondary,
                    deepBackdrop = deepBackdrop,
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
