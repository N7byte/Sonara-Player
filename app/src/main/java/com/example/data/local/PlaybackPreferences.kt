package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.RepeatMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sonaraPrefs by preferencesDataStore(name = "sonara_playback_prefs")

data class StoredPlaybackPrefs(
    val lastSongId: String? = null,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF
)

class PlaybackPreferences(private val context: Context) {
    private object Keys {
        val LAST_SONG_ID = stringPreferencesKey("last_song_id")
        val SHUFFLE = booleanPreferencesKey("shuffle_enabled")
        val REPEAT_MODE = stringPreferencesKey("repeat_mode")
    }

    val prefsFlow: Flow<StoredPlaybackPrefs> = context.sonaraPrefs.data.map { prefs ->
        val repeat = prefs[Keys.REPEAT_MODE]?.let {
            runCatching { RepeatMode.valueOf(it) }.getOrNull()
        } ?: RepeatMode.OFF
        StoredPlaybackPrefs(
            lastSongId = prefs[Keys.LAST_SONG_ID],
            shuffleEnabled = prefs[Keys.SHUFFLE] ?: false,
            repeatMode = repeat
        )
    }

    suspend fun saveLastSongId(songId: String) {
        context.sonaraPrefs.edit { it[Keys.LAST_SONG_ID] = songId }
    }

    suspend fun saveShuffle(enabled: Boolean) {
        context.sonaraPrefs.edit { it[Keys.SHUFFLE] = enabled }
    }

    suspend fun saveRepeatMode(mode: RepeatMode) {
        context.sonaraPrefs.edit { it[Keys.REPEAT_MODE] = mode.name }
    }
}
