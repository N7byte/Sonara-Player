package com.example.ui

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PlaybackPreferences
import com.example.data.local.SonaraDatabase
import com.example.data.repository.MusicRepository
import com.example.data.repository.PaletteExtractor
import com.example.domain.model.Album
import com.example.domain.model.Artist
import com.example.domain.model.DynamicPaletteColors
import com.example.domain.model.PlaybackState
import com.example.domain.model.PlaybackTickerState
import com.example.domain.model.Playlist
import com.example.domain.model.RepeatMode
import com.example.domain.model.Song
import com.example.domain.model.SongCategory
import com.example.playback.PlaybackController
import com.example.playback.SonaraAudioEffects
import com.example.playback.SoundPreset
import com.example.playback.StartupSoundPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class MainDestination {
    HOME,
    LIBRARY
}

enum class LibraryTab(val label: String) {
    PLAYLISTS("Playlists"),
    SONGS("Songs"),
    ALBUMS("Albums"),
    ARTISTS("Artists")
}

class SonaraViewModel(application: Application) : AndroidViewModel(application) {

    private val database = SonaraDatabase.getInstance(application)
    private val repository = MusicRepository(application, database.sonaraDao())
    private val preferences = PlaybackPreferences(application)
    private val paletteExtractor = PaletteExtractor(application)
    private val startupSoundPlayer = StartupSoundPlayer(application)

    private val playbackController = PlaybackController(
        context = application,
        scope = viewModelScope,
        onTrackChanged = { song ->
            viewModelScope.launch {
                repository.recordPlay(song.id)
                preferences.saveLastSongId(song.id)
            }
        }
    )

    private val _splashDone = MutableStateFlow(false)
    val splashDone: StateFlow<Boolean> = _splashDone.asStateFlow()

    private val _hasAudioPermission = MutableStateFlow(checkAudioPermission())
    val hasAudioPermission: StateFlow<Boolean> = _hasAudioPermission.asStateFlow()

    private val _isScanningDevice = MutableStateFlow(false)
    val isScanningDevice: StateFlow<Boolean> = _isScanningDevice.asStateFlow()

    private val _currentDestination = MutableStateFlow(MainDestination.HOME)
    val currentDestination: StateFlow<MainDestination> = _currentDestination.asStateFlow()

    private val _isNowPlayingOpen = MutableStateFlow(false)
    val isNowPlayingOpen: StateFlow<Boolean> = _isNowPlayingOpen.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(SongCategory.ALL)
    val selectedCategory: StateFlow<SongCategory> = _selectedCategory.asStateFlow()

    private val _selectedLibraryTab = MutableStateFlow(LibraryTab.SONGS)
    val selectedLibraryTab: StateFlow<LibraryTab> = _selectedLibraryTab.asStateFlow()

    private val _activeSoundPreset = MutableStateFlow(SoundPreset.STUDIO)
    val activeSoundPreset: StateFlow<SoundPreset> = _activeSoundPreset.asStateFlow()

    val playbackState: StateFlow<PlaybackState> = playbackController.state
    val playbackTicker: StateFlow<PlaybackTickerState> = playbackController.ticker

    val allSongs: StateFlow<List<Song>> = repository.allSongs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val recentlyPlayed: StateFlow<List<Song>> = repository.recentlyPlayed.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val playlists: StateFlow<List<Playlist>> = repository.playlists.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val albums: StateFlow<List<Album>> = repository.albums.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val artists: StateFlow<List<Artist>> = repository.artists.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val filteredSongs: StateFlow<List<Song>> = combine(
        allSongs,
        _searchQuery,
        _selectedCategory
    ) { songs, query, category ->
        songs.filter { song ->
            val matchesCategory = category == SongCategory.ALL || song.category == category
            val q = query.trim()
            val matchesQuery = q.isEmpty() ||
                song.title.contains(q, ignoreCase = true) ||
                song.artist.contains(q, ignoreCase = true) ||
                song.album.contains(q, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _dynamicPalette = MutableStateFlow(
        DynamicPaletteColors(
            primaryGlow = androidx.compose.ui.graphics.Color(0xFFFF7A45),
            secondaryGlow = androidx.compose.ui.graphics.Color(0xFF8B5CF6),
            deepBackdrop = androidx.compose.ui.graphics.Color(0xFFEDE9FF),
            accentColor = androidx.compose.ui.graphics.Color(0xFFFF6D38)
        )
    )
    val dynamicPalette: StateFlow<DynamicPaletteColors> = _dynamicPalette.asStateFlow()

    init {
        playbackController.connect { allSongs.value }
        viewModelScope.launch {
            repository.removeDemoData()
            val storedPrefs = preferences.prefsFlow.first()
            if (!playbackController.hasActiveSession()) {
                playbackController.setInitialModes(storedPrefs.shuffleEnabled, storedPrefs.repeatMode)
            }
            if (checkAudioPermission()) {
                _hasAudioPermission.value = true
                scanDeviceMp3sInternal(storedPrefs.lastSongId)
            } else {
                val existingLocal = repository.allSongs.first()
                if (!playbackController.hasActiveSession() && existingLocal.isNotEmpty()) {
                    val startIdx = storedPrefs.lastSongId
                        ?.let { savedId -> existingLocal.indexOfFirst { it.id == savedId } }
                        ?.takeIf { it >= 0 } ?: 0
                    playbackController.setQueueAndPlay(existingLocal, startIdx, autoPlay = false)
                }
            }
        }
        viewModelScope.launch {
            playbackController.state.collect { state ->
                val song = state.currentSong
                if (song != null) {
                    _dynamicPalette.value = paletteExtractor.extractForSong(song)
                }
            }
        }
        viewModelScope.launch {
            allSongs.collect { songs ->
                val curId = playbackController.state.value.currentSong?.id ?: return@collect
                songs.firstOrNull { it.id == curId }?.let { updated ->
                    playbackController.updateCurrentSongMetadata(updated)
                }
            }
        }
    }

    fun requiredAudioPermission(): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

    fun checkAudioPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            getApplication(),
            requiredAudioPermission()
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun onAudioPermissionResult(granted: Boolean) {
        val actuallyGranted = granted || checkAudioPermission()
        _hasAudioPermission.value = actuallyGranted
        if (actuallyGranted) {
            rescanDeviceMusic()
        }
    }

    fun rescanDeviceMusic() {
        viewModelScope.launch {
            val storedPrefs = preferences.prefsFlow.first()
            scanDeviceMp3sInternal(storedPrefs.lastSongId)
        }
    }

    private suspend fun scanDeviceMp3sInternal(savedLastSongId: String?) {
        _isScanningDevice.value = true
        try {
            repository.syncDeviceAudioLibrary()
            val songs = repository.allSongs.first()
            if (!playbackController.hasActiveSession() && songs.isNotEmpty()) {
                val startIdx = savedLastSongId
                    ?.let { savedId -> songs.indexOfFirst { it.id == savedId } }
                    ?.takeIf { it >= 0 } ?: 0
                playbackController.setQueueAndPlay(songs, startIdx, autoPlay = false)
            }
        } finally {
            _isScanningDevice.value = false
        }
    }

    fun playStartupChimeOnce() {
        startupSoundPlayer.playOnceRespectingSilentMode()
    }

    fun finishSplash() {
        _splashDone.value = true
    }

    fun greetingForTimeOfDay(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    fun selectDestination(destination: MainDestination) {
        _currentDestination.value = destination
    }

    fun openNowPlaying() {
        if (playbackState.value.currentSong == null && allSongs.value.isNotEmpty()) {
            playbackController.setQueueAndPlay(allSongs.value, 0, autoPlay = false)
        }
        _isNowPlayingOpen.value = true
    }

    fun closeNowPlaying() {
        _isNowPlayingOpen.value = false
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: SongCategory) {
        _selectedCategory.value = category
    }

    fun selectLibraryTab(tab: LibraryTab) {
        _selectedLibraryTab.value = tab
    }

    fun playSong(song: Song, queue: List<Song> = allSongs.value) {
        val list = if (queue.isEmpty()) listOf(song) else queue
        val idx = list.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
        playbackController.setQueueAndPlay(list, idx, autoPlay = true)
    }

    fun playPlaylist(playlist: Playlist) {
        val map = allSongs.value.associateBy { it.id }
        val songs = playlist.songIds.mapNotNull { map[it] }
        if (songs.isNotEmpty()) {
            playbackController.setQueueAndPlay(songs, 0, autoPlay = true)
            _isNowPlayingOpen.value = true
        }
    }

    fun togglePlayPause() {
        playbackController.togglePlayPause()
    }

    fun seekToFraction(fraction: Float) {
        playbackController.seekToFraction(fraction)
    }

    fun nextTrack() {
        playbackController.next()
    }

    fun previousTrack() {
        playbackController.previous()
    }

    fun toggleShuffle() {
        val enabled = playbackController.toggleShuffle()
        viewModelScope.launch {
            preferences.saveShuffle(enabled)
        }
    }

    fun cycleRepeatMode() {
        val mode = playbackController.cycleRepeatMode()
        viewModelScope.launch {
            preferences.saveRepeatMode(mode)
        }
    }

    fun toggleLike(song: Song) {
        viewModelScope.launch {
            repository.toggleLike(song.id, song.isLiked)
        }
    }

    fun createPlaylist(name: String, description: String, songIds: List<String>) {
        viewModelScope.launch {
            repository.createPlaylist(name, description, songIds)
        }
    }

    fun addSongToPlaylist(playlistId: String, songId: String) {
        viewModelScope.launch {
            repository.addSongToPlaylist(playlistId, songId)
        }
    }

    fun deletePlaylist(playlistId: String) {
        viewModelScope.launch {
            repository.deletePlaylist(playlistId)
        }
    }

    fun importLocalAudio(uri: Uri) {
        viewModelScope.launch {
            val imported = repository.importLocalAudio(uri)
            if (imported != null) {
                playSong(imported, listOf(imported) + allSongs.value)
            }
        }
    }

    fun selectSoundPreset(preset: SoundPreset) {
        _activeSoundPreset.value = preset
        SonaraAudioEffects.applyPreset(preset)
    }

    override fun onCleared() {
        playbackController.disconnect()
        super.onCleared()
    }
}
