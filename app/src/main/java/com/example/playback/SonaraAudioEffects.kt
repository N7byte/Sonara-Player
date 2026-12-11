package com.example.playback

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer

enum class SoundPreset(
    val label: String,
    val subtitle: String,
    val bassStrength: Short,
    val bandGainsDb: List<Float> // Normalized curve preview (-1f..1f)
) {
    STUDIO("Studio", "Crisp balanced warmth", 350, listOf(0.2f, 0.1f, 0.0f, 0.25f, 0.35f)),
    DEEP_BASS("Deep Bass", "Rich sub-bass punch", 880, listOf(0.95f, 0.7f, 0.1f, 0.15f, 0.3f)),
    SPATIAL("Spatial", "Airy wide soundstage", 500, listOf(0.4f, 0.0f, -0.15f, 0.55f, 0.85f)),
    MIDNIGHT("Midnight", "Velvet late-night glow", 650, listOf(0.65f, 0.45f, 0.2f, -0.1f, -0.2f))
}

object SonaraAudioEffects {
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var currentSessionId: Int = 0
    private var activePreset: SoundPreset = SoundPreset.STUDIO

    fun attachToSession(audioSessionId: Int) {
        if (audioSessionId <= 0 || audioSessionId == currentSessionId) return
        release()
        currentSessionId = audioSessionId
        runCatching {
            bassBoost = BassBoost(0, audioSessionId).apply {
                enabled = true
            }
            equalizer = Equalizer(0, audioSessionId).apply {
                enabled = true
            }
            applyPreset(activePreset)
        }
    }

    fun applyPreset(preset: SoundPreset) {
        activePreset = preset
        runCatching {
            bassBoost?.let { bb ->
                if (bb.strengthSupported) {
                    bb.setStrength(preset.bassStrength)
                }
            }
            equalizer?.let { eq ->
                val numBands = eq.numberOfBands.toInt()
                val range = eq.bandLevelRange
                val minLevel = range[0]
                val maxLevel = range[1]
                for (band in 0 until numBands) {
                    val normIdx = ((band.toFloat() / (numBands - 1).coerceAtLeast(1)) *
                        (preset.bandGainsDb.size - 1)).toInt()
                        .coerceIn(0, preset.bandGainsDb.lastIndex)
                    val factor = preset.bandGainsDb[normIdx]
                    val targetLevel = if (factor >= 0f) {
                        (factor * maxLevel * 0.65f).toInt()
                    } else {
                        (-factor * minLevel * 0.55f).toInt()
                    }.coerceIn(minLevel.toInt(), maxLevel.toInt()).toShort()
                    eq.setBandLevel(band.toShort(), targetLevel)
                }
            }
        }
    }

    fun release() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        equalizer = null
        bassBoost = null
        currentSessionId = 0
    }
}
