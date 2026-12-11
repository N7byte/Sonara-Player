package com.example

import com.example.data.local.SonaraCatalog
import com.example.domain.model.RepeatMode
import com.example.domain.model.SongCategory
import com.example.playback.SoundPreset
import com.example.ui.components.formatDurationMs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun formatDurationMs_formatsMinutesAndSeconds() {
        assertEquals("0:00", formatDurationMs(0L))
        assertEquals("0:00", formatDurationMs(-500L))
        assertEquals("0:22", formatDurationMs(22_000L))
        assertEquals("3:05", formatDurationMs(185_000L))
    }

    @Test
    fun initialPlaylists_arePopulatedWithValidSongIds() {
        val playlists = SonaraCatalog.initialPlaylists(now = 1_000_000L)
        assertEquals(3, playlists.size)
        assertTrue(playlists.all { it.songIds.isNotEmpty() && it.name.isNotBlank() })
    }

    @Test
    fun soundPresets_haveValidBandCurvesAndBassStrength() {
        SoundPreset.entries.forEach { preset ->
            assertEquals(5, preset.bandGainsDb.size)
            assertTrue(preset.bassStrength in 0..1000)
            assertTrue(preset.bandGainsDb.all { it in -1f..1f })
        }
    }

    @Test
    fun repeatMode_cyclesCorrectly() {
        val order = listOf(RepeatMode.OFF, RepeatMode.ALL, RepeatMode.ONE)
        assertEquals(RepeatMode.ALL, order[(order.indexOf(RepeatMode.OFF) + 1) % order.size])
        assertEquals(RepeatMode.ONE, order[(order.indexOf(RepeatMode.ALL) + 1) % order.size])
        assertEquals(RepeatMode.OFF, order[(order.indexOf(RepeatMode.ONE) + 1) % order.size])
    }

    @Test
    fun songCategories_containAllExpectedMoods() {
        val labels = SongCategory.entries.map { it.label }
        assertEquals(listOf("All", "Pop", "Chill", "Workout", "Party", "Focus"), labels)
    }
}
