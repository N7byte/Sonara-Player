package com.example.data.local

import android.content.Context
import com.example.R
import com.example.domain.model.Playlist
import com.example.domain.model.Song
import com.example.domain.model.SongCategory
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

object SonaraCatalog {

    private fun rawUri(packageName: String, resId: Int): String =
        "android.resource://$packageName/$resId"

    private fun normalizeWaveform(raw: List<Float>, seed: Int): List<Float> {
        val minVal = raw.minOrNull() ?: 0f
        val maxVal = raw.maxOrNull() ?: 1f
        val span = (maxVal - minVal).coerceAtLeast(0.05f)
        return raw.mapIndexed { idx, value ->
            val stretched = (value - minVal) / span
            val envelope = 0.55f + 0.45f * abs(sin((idx + seed * 1.7) * PI / 11.0)).toFloat()
            (0.20f + 0.80f * (0.65f * stretched + 0.35f * envelope)).coerceIn(0.18f, 1.0f)
        }
    }

    fun initialSongs(context: Context): List<Song> {
        val pkg = context.packageName
        val now = System.currentTimeMillis()
        return listOf(
            Song(
                id = "song_dreamy_escape",
                title = "Dreamy Escape",
                artist = "Aura & Sol",
                album = "Twilight Horizons",
                category = SongCategory.CHILL,
                durationMs = 22_000L,
                bpm = 92,
                audioUri = rawUri(pkg, R.raw.track_dreamy_escape),
                artworkResId = R.drawable.img_cover_dreamy_1796965741397,
                waveformPeaks = normalizeWaveform(
                    listOf(
                        0.84f, 0.93f, 0.80f, 0.99f, 0.81f, 0.98f, 0.94f, 0.76f,
                        0.96f, 0.85f, 0.98f, 0.96f, 0.77f, 0.94f, 0.80f, 0.97f,
                        1.00f, 0.79f, 0.94f, 0.87f, 0.93f, 0.99f, 0.82f, 0.95f,
                        0.89f, 0.93f, 0.95f, 0.74f, 0.98f, 0.95f, 0.90f, 0.94f,
                        0.76f, 0.94f, 0.90f, 0.90f, 0.99f, 0.79f, 0.96f, 0.90f,
                        0.84f, 0.98f, 0.77f, 0.98f, 0.95f, 0.85f, 0.97f, 0.77f,
                        0.99f, 0.97f, 0.86f, 0.97f, 0.80f, 0.95f, 0.96f, 0.76f
                    ),
                    seed = 1
                ),
                isLiked = true,
                lastPlayedAt = now - 60_000L,
                playCount = 18
            ),
            Song(
                id = "song_neon_pulse",
                title = "Neon Pulse",
                artist = "Kairo Vance",
                album = "Electric Midnight",
                category = SongCategory.WORKOUT,
                durationMs = 22_000L,
                bpm = 118,
                audioUri = rawUri(pkg, R.raw.track_neon_pulse),
                artworkResId = R.drawable.img_cover_neon_pulse_1796965740660,
                waveformPeaks = normalizeWaveform(
                    listOf(
                        0.85f, 0.92f, 0.97f, 0.92f, 0.84f, 0.97f, 0.93f, 0.95f,
                        0.83f, 0.96f, 0.89f, 0.96f, 0.87f, 0.92f, 0.94f, 0.97f,
                        0.94f, 0.84f, 0.97f, 0.92f, 0.98f, 0.77f, 1.00f, 0.97f,
                        0.94f, 0.89f, 0.89f, 0.96f, 0.95f, 0.95f, 0.79f, 0.93f,
                        0.91f, 1.00f, 0.87f, 0.89f, 0.98f, 0.94f, 0.94f, 0.82f,
                        0.96f, 0.95f, 0.97f, 0.79f, 0.99f, 0.93f, 0.97f, 0.90f,
                        0.89f, 0.97f, 0.91f, 0.93f, 0.77f, 0.99f, 0.96f, 0.81f
                    ),
                    seed = 2
                ),
                isLiked = true,
                lastPlayedAt = now - 300_000L,
                playCount = 14
            ),
            Song(
                id = "song_velvet_orbit",
                title = "Velvet Orbit",
                artist = "Lyra Drift",
                album = "Glass Nebula",
                category = SongCategory.CHILL,
                durationMs = 22_000L,
                bpm = 84,
                audioUri = rawUri(pkg, R.raw.track_velvet_orbit),
                artworkResId = R.drawable.img_cover_velvet_orbit_1796965740442,
                waveformPeaks = normalizeWaveform(
                    listOf(
                        0.80f, 0.86f, 0.82f, 0.93f, 0.77f, 0.93f, 0.69f, 0.90f,
                        0.70f, 0.94f, 0.85f, 0.91f, 0.93f, 0.76f, 0.90f, 0.72f,
                        0.97f, 0.80f, 0.98f, 0.73f, 1.00f, 0.87f, 0.82f, 0.96f,
                        0.79f, 0.97f, 0.78f, 0.97f, 0.71f, 0.91f, 0.84f, 0.89f,
                        0.91f, 0.81f, 0.93f, 0.72f, 0.91f, 0.69f, 0.93f, 0.73f,
                        0.99f, 0.90f, 0.82f, 0.90f, 0.75f, 0.95f, 0.77f, 0.99f,
                        0.78f, 0.94f, 0.82f, 0.89f, 0.92f, 0.83f, 0.99f, 0.71f
                    ),
                    seed = 3
                ),
                isLiked = false,
                lastPlayedAt = now - 900_000L,
                playCount = 9
            ),
            Song(
                id = "song_midnight_echo",
                title = "Midnight Echo",
                artist = "Soren & Tide",
                album = "Violet Coast",
                category = SongCategory.PARTY,
                durationMs = 22_000L,
                bpm = 110,
                audioUri = rawUri(pkg, R.raw.track_midnight_echo),
                artworkResId = R.drawable.img_cover_midnight_echo_1796965742091,
                waveformPeaks = normalizeWaveform(
                    listOf(
                        0.82f, 0.90f, 0.94f, 0.83f, 0.95f, 0.90f, 0.82f, 0.93f,
                        0.94f, 0.95f, 0.76f, 0.94f, 0.92f, 0.92f, 0.88f, 0.90f,
                        0.92f, 0.75f, 1.00f, 0.94f, 0.90f, 0.80f, 0.90f, 0.93f,
                        0.78f, 0.99f, 0.92f, 0.90f, 0.78f, 0.95f, 0.96f, 0.84f,
                        0.89f, 0.88f, 0.97f, 0.78f, 0.96f, 0.93f, 0.86f, 0.84f,
                        0.93f, 0.97f, 0.79f, 0.94f, 0.87f, 0.91f, 0.84f, 0.96f,
                        0.94f, 0.72f, 0.93f, 0.93f, 0.94f, 0.81f, 0.96f, 0.81f
                    ),
                    seed = 4
                ),
                isLiked = true,
                lastPlayedAt = now - 1_500_000L,
                playCount = 11
            ),
            Song(
                id = "song_aurora_focus",
                title = "Aurora Stillness",
                artist = "Nora Vale",
                album = "Northern Glow",
                category = SongCategory.FOCUS,
                durationMs = 22_000L,
                bpm = 76,
                audioUri = rawUri(pkg, R.raw.track_aurora_focus),
                artworkResId = R.drawable.img_cover_aurora_focus_1796965756787,
                waveformPeaks = normalizeWaveform(
                    listOf(
                        0.77f, 0.68f, 0.92f, 0.73f, 0.95f, 0.72f, 0.94f, 0.66f,
                        0.90f, 0.68f, 0.94f, 0.72f, 0.96f, 0.71f, 0.91f, 0.69f,
                        0.89f, 0.67f, 0.94f, 0.75f, 0.95f, 0.68f, 0.92f, 0.69f,
                        0.94f, 0.70f, 0.95f, 0.72f, 0.94f, 0.71f, 1.00f, 0.68f,
                        0.89f, 0.69f, 0.95f, 0.72f, 0.93f, 0.72f, 0.93f, 0.68f,
                        0.89f, 0.70f, 0.95f, 0.73f, 0.93f, 0.74f, 0.93f, 0.67f,
                        0.90f, 0.70f, 0.92f, 0.73f, 0.94f, 0.74f, 0.94f, 0.63f
                    ),
                    seed = 5
                ),
                isLiked = false,
                lastPlayedAt = now - 2_400_000L,
                playCount = 7
            ),
            Song(
                id = "song_coral_horizon",
                title = "Coral Horizon",
                artist = "Aura & Sol",
                album = "Twilight Horizons",
                category = SongCategory.POP,
                durationMs = 22_000L,
                bpm = 104,
                audioUri = rawUri(pkg, R.raw.track_coral_horizon),
                artworkResId = R.drawable.img_cover_dreamy_1796965741397,
                waveformPeaks = normalizeWaveform(
                    listOf(
                        0.83f, 0.92f, 0.88f, 0.95f, 0.95f, 0.87f, 0.85f, 0.94f,
                        0.95f, 0.86f, 0.92f, 0.94f, 0.78f, 0.96f, 0.98f, 0.82f,
                        0.95f, 0.93f, 0.75f, 1.00f, 0.97f, 0.76f, 0.99f, 0.91f,
                        0.79f, 0.98f, 0.97f, 0.89f, 0.87f, 0.90f, 0.91f, 0.86f,
                        0.97f, 0.95f, 0.81f, 0.91f, 0.97f, 0.81f, 0.98f, 0.96f,
                        0.74f, 0.95f, 0.95f, 0.79f, 1.00f, 0.96f, 0.74f, 0.96f,
                        0.96f, 0.85f, 0.93f, 0.95f, 0.89f, 0.83f, 0.94f, 0.76f
                    ),
                    seed = 6
                ),
                isLiked = true,
                lastPlayedAt = now - 3_600_000L,
                playCount = 12
            )
        )
    }

    fun initialPlaylists(now: Long = System.currentTimeMillis()): List<Playlist> = listOf(
        Playlist(
            id = "pl_chill_vibes",
            name = "Chill Vibes",
            description = "Dreamy synths & warm twilight grooves",
            songIds = listOf("song_dreamy_escape", "song_velvet_orbit", "song_coral_horizon"),
            coverResId = R.drawable.img_cover_dreamy_1796965741397,
            createdAt = now - 86_400_000L
        ),
        Playlist(
            id = "pl_night_drive",
            name = "Midnight Drive",
            description = "Neon rhythms & pulsing basslines",
            songIds = listOf("song_neon_pulse", "song_midnight_echo"),
            coverResId = R.drawable.img_cover_neon_pulse_1796965740660,
            createdAt = now - 43_200_000L
        ),
        Playlist(
            id = "pl_deep_focus",
            name = "Deep Focus",
            description = "Weightless ambient waves for flow",
            songIds = listOf("song_aurora_focus", "song_velvet_orbit"),
            coverResId = R.drawable.img_cover_aurora_focus_1796965756787,
            createdAt = now - 21_600_000L
        )
    )
}
