package com.example.data.local

import com.example.domain.model.Playlist
import com.example.domain.model.Song
import com.example.domain.model.SongCategory
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

object SonaraCatalog {

    val legacyDemoSongIds = listOf(
        "song_dreamy_escape",
        "song_neon_pulse",
        "song_velvet_orbit",
        "song_midnight_echo",
        "song_aurora_focus",
        "song_coral_horizon"
    )

    val legacyDemoPlaylistIds = listOf(
        "pl_chill_vibes",
        "pl_night_drive",
        "pl_deep_focus"
    )

    fun initialSongs(): List<Song> = emptyList()

    fun initialPlaylists(): List<Playlist> = emptyList()

    fun generateWaveformPeaks(seedKey: String, barCount: Int = 56): List<Float> {
        val seed = abs(seedKey.hashCode())
        return List(barCount) { idx ->
            val wave1 = abs(sin((idx + (seed % 17)) * PI / 7.5)).toFloat()
            val wave2 = abs(sin((idx * 1.7 + (seed % 29)) * PI / 5.2)).toFloat()
            (0.24f + 0.72f * (0.62f * wave1 + 0.38f * wave2)).coerceIn(0.20f, 1.0f)
        }
    }

    fun inferCategory(title: String, artist: String, album: String): SongCategory {
        val text = "$title $artist $album".lowercase()
        return when {
            listOf("lofi", "chill", "acoustic", "soft", "night", "slow", "rain", "unplugged").any { it in text } ->
                SongCategory.CHILL
            listOf("gym", "workout", "bass", "phonk", "pump", "run", "power", "trap").any { it in text } ->
                SongCategory.WORKOUT
            listOf("dj", "remix", "party", "dance", "club", "mashup", "edm", "beat").any { it in text } ->
                SongCategory.PARTY
            listOf("focus", "study", "ambient", "piano", "instrumental", "meditation", "calm").any { it in text } ->
                SongCategory.FOCUS
            else -> SongCategory.POP
        }
    }
}
