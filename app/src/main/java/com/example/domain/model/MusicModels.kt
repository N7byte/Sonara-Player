package com.example.domain.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

enum class SongCategory(val label: String) {
    ALL("All"),
    POP("Pop"),
    CHILL("Chill"),
    WORKOUT("Workout"),
    PARTY("Party"),
    FOCUS("Focus")
}

enum class RepeatMode {
    OFF,
    ALL,
    ONE
}

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val category: SongCategory,
    val durationMs: Long,
    val bpm: Int,
    val audioUri: String,
    @DrawableRes val artworkResId: Int? = null,
    val artworkUri: String? = null,
    val waveformPeaks: List<Float>,
    val isLiked: Boolean = false,
    val lastPlayedAt: Long = 0L,
    val playCount: Int = 0
)

data class Playlist(
    val id: String,
    val name: String,
    val description: String,
    val songIds: List<String>,
    @DrawableRes val coverResId: Int? = null,
    val coverUri: String? = null,
    val createdAt: Long = 0L
)

data class Album(
    val name: String,
    val artist: String,
    @DrawableRes val artworkResId: Int? = null,
    val artworkUri: String? = null,
    val songs: List<Song>
)

data class Artist(
    val name: String,
    val songCount: Int,
    @DrawableRes val artworkResId: Int? = null,
    val artworkUri: String? = null,
    val songs: List<Song>
)

data class DynamicPaletteColors(
    val primaryGlow: Color = Color(0xFFFF7A45),
    val secondaryGlow: Color = Color(0xFF7C3AED),
    val deepBackdrop: Color = Color(0xFF141136),
    val accentColor: Color = Color(0xFFFF8F61)
)

data class PlaybackState(
    val currentSong: Song? = null,
    val queue: List<Song> = emptyList(),
    val isPlaying: Boolean = false,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF
)

data class PlaybackTickerState(
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bassEnergy: Float = 0f
)
