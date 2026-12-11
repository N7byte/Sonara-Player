package com.example.playback

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.domain.model.PlaybackState
import com.example.domain.model.PlaybackTickerState
import com.example.domain.model.RepeatMode
import com.example.domain.model.Song
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.exp

class PlaybackController(
    private val context: Context,
    private val scope: CoroutineScope,
    private val onTrackChanged: (Song) -> Unit
) {
    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val _ticker = MutableStateFlow(PlaybackTickerState())
    val ticker: StateFlow<PlaybackTickerState> = _ticker.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var tickerJob: Job? = null
    private var pendingQueue: List<Song>? = null
    private var pendingIndex: Int = 0
    private var pendingAutoPlay: Boolean = false
    private var lastRecordedPlayId: String? = null
    private var smoothedBass: Float = 0f

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying) }
            if (isPlaying) {
                startTicker()
                _state.value.currentSong?.let { recordPlayIfNew(it) }
            } else {
                stopTicker()
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val id = mediaItem?.mediaId ?: return
            val matched = _state.value.queue.firstOrNull { it.id == id } ?: return
            _state.update {
                it.copy(
                    currentSong = matched,
                    durationMs = matched.durationMs
                )
            }
            _ticker.update {
                it.copy(
                    positionMs = 0L,
                    durationMs = matched.durationMs
                )
            }
            if (mediaController?.playWhenReady == true || mediaController?.isPlaying == true) {
                recordPlayIfNew(matched)
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val controller = mediaController ?: return
            val duration = controller.duration.takeIf { it > 0 } ?: _state.value.currentSong?.durationMs ?: 0L
            if (playbackState == Player.STATE_ENDED) {
                stopTicker()
                _state.update {
                    it.copy(
                        isPlaying = false,
                        durationMs = duration
                    )
                }
                _ticker.update {
                    it.copy(
                        positionMs = duration,
                        durationMs = duration,
                        bassEnergy = 0f
                    )
                }
            } else {
                _state.update { it.copy(durationMs = duration) }
                _ticker.update { it.copy(durationMs = duration) }
            }
        }
    }

    private fun recordPlayIfNew(song: Song) {
        if (lastRecordedPlayId != song.id) {
            lastRecordedPlayId = song.id
            onTrackChanged(song)
        }
    }

    fun hasActiveSession(): Boolean {
        val controller = mediaController
        return (controller != null && controller.mediaItemCount > 0) || _state.value.currentSong != null
    }

    fun connect(knownSongsProvider: () -> List<Song> = { emptyList() }) {
        if (controllerFuture != null) return
        val sessionToken = SessionToken(context, ComponentName(context, SonaraPlaybackService::class.java))
        val future = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture = future
        future.addListener({
            runCatching {
                val controller = future.get()
                mediaController = controller
                controller.addListener(playerListener)
                val queue = pendingQueue
                if (controller.mediaItemCount > 0 && queue == null) {
                    val catalog = _state.value.queue.ifEmpty { knownSongsProvider() }
                    val activeId = controller.currentMediaItem?.mediaId
                    val matched = catalog.firstOrNull { it.id == activeId } ?: _state.value.currentSong
                    val repeat = when (controller.repeatMode) {
                        Player.REPEAT_MODE_ONE -> RepeatMode.ONE
                        Player.REPEAT_MODE_ALL -> RepeatMode.ALL
                        else -> RepeatMode.OFF
                    }
                    val dur = controller.duration.takeIf { d -> d > 0 } ?: matched?.durationMs ?: 0L
                    _state.update {
                        it.copy(
                            queue = catalog.ifEmpty { it.queue },
                            currentSong = matched,
                            isPlaying = controller.isPlaying,
                            durationMs = dur,
                            shuffleEnabled = controller.shuffleModeEnabled,
                            repeatMode = repeat
                        )
                    }
                    _ticker.update {
                        it.copy(
                            positionMs = controller.currentPosition.coerceAtLeast(0L),
                            durationMs = dur
                        )
                    }
                    if (controller.isPlaying) startTicker()
                } else {
                    applyShuffleAndRepeat(controller)
                    if (queue != null && queue.isNotEmpty()) {
                        setQueueInternal(controller, queue, pendingIndex, pendingAutoPlay)
                        pendingQueue = null
                    }
                }
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun disconnect() {
        stopTicker()
        mediaController?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        mediaController = null
    }

    fun setQueueAndPlay(songs: List<Song>, startIndex: Int = 0, autoPlay: Boolean = true) {
        if (songs.isEmpty()) return
        val safeIndex = startIndex.coerceIn(0, songs.lastIndex)
        val song = songs[safeIndex]
        lastRecordedPlayId = null
        _state.update {
            it.copy(
                queue = songs,
                currentSong = song,
                durationMs = song.durationMs
            )
        }
        _ticker.update {
            it.copy(
                positionMs = 0L,
                durationMs = song.durationMs
            )
        }
        val controller = mediaController
        if (controller != null) {
            setQueueInternal(controller, songs, safeIndex, autoPlay)
        } else {
            pendingQueue = songs
            pendingIndex = safeIndex
            pendingAutoPlay = autoPlay
        }
    }

    private fun setQueueInternal(
        controller: MediaController,
        songs: List<Song>,
        startIndex: Int,
        autoPlay: Boolean
    ) {
        val mediaItems = songs.map { song ->
            val artworkUri = when {
                song.artworkUri != null -> Uri.parse(song.artworkUri)
                song.artworkResId != null -> Uri.parse("android.resource://${context.packageName}/${song.artworkResId}")
                else -> null
            }
            val metadata = MediaMetadata.Builder()
                .setTitle(song.title)
                .setArtist(song.artist)
                .setAlbumTitle(song.album)
                .setArtworkUri(artworkUri)
                .build()
            MediaItem.Builder()
                .setMediaId(song.id)
                .setUri(Uri.parse(song.audioUri))
                .setMediaMetadata(metadata)
                .build()
        }
        controller.setMediaItems(mediaItems, startIndex, 0L)
        applyShuffleAndRepeat(controller)
        controller.prepare()
        if (autoPlay) {
            controller.play()
        }
    }

    fun togglePlayPause() {
        val controller = mediaController
        if (controller != null) {
            if (controller.mediaItemCount == 0 && _state.value.queue.isNotEmpty()) {
                val idx = _state.value.queue.indexOfFirst { it.id == _state.value.currentSong?.id }.coerceAtLeast(0)
                setQueueInternal(controller, _state.value.queue, idx, true)
            } else if (controller.isPlaying) {
                controller.pause()
            } else {
                if (controller.playbackState == Player.STATE_ENDED) {
                    controller.seekTo(0, 0L)
                }
                controller.play()
            }
        } else {
            val nextPlaying = !_state.value.isPlaying
            _state.update { it.copy(isPlaying = nextPlaying) }
            if (nextPlaying) startTicker() else stopTicker()
        }
    }

    fun seekToFraction(fraction: Float) {
        val duration = _state.value.durationMs.coerceAtLeast(1L)
        val targetMs = (fraction.coerceIn(0f, 1f) * duration).toLong()
        _ticker.update { it.copy(positionMs = targetMs, durationMs = duration) }
        mediaController?.seekTo(targetMs)
    }

    fun next() {
        val controller = mediaController
        if (controller != null && controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
            if (!controller.isPlaying) controller.play()
        } else {
            val queue = _state.value.queue
            if (queue.isNotEmpty()) {
                val curIdx = queue.indexOfFirst { it.id == _state.value.currentSong?.id }.coerceAtLeast(0)
                val nextIdx = (curIdx + 1) % queue.size
                setQueueAndPlay(queue, nextIdx, autoPlay = true)
            }
        }
    }

    fun previous() {
        val controller = mediaController
        if (controller != null && controller.currentPosition > 3_000L) {
            controller.seekTo(0L)
            _ticker.update { it.copy(positionMs = 0L) }
            return
        }
        if (controller != null && controller.hasPreviousMediaItem()) {
            controller.seekToPreviousMediaItem()
            if (!controller.isPlaying) controller.play()
        } else {
            val queue = _state.value.queue
            if (queue.isNotEmpty()) {
                val curIdx = queue.indexOfFirst { it.id == _state.value.currentSong?.id }.coerceAtLeast(0)
                val prevIdx = if (curIdx - 1 < 0) queue.lastIndex else curIdx - 1
                setQueueAndPlay(queue, prevIdx, autoPlay = true)
            }
        }
    }

    fun toggleShuffle(): Boolean {
        val newShuffle = !_state.value.shuffleEnabled
        _state.update { it.copy(shuffleEnabled = newShuffle) }
        mediaController?.shuffleModeEnabled = newShuffle
        return newShuffle
    }

    fun cycleRepeatMode(): RepeatMode {
        val next = when (_state.value.repeatMode) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        _state.update { it.copy(repeatMode = next) }
        mediaController?.let { applyShuffleAndRepeat(it) }
        return next
    }

    fun setInitialModes(shuffle: Boolean, repeatMode: RepeatMode) {
        _state.update { it.copy(shuffleEnabled = shuffle, repeatMode = repeatMode) }
        mediaController?.let { applyShuffleAndRepeat(it) }
    }

    fun updateCurrentSongMetadata(song: Song) {
        _state.update { state ->
            val updatedQueue = state.queue.map { if (it.id == song.id) song else it }
            val updatedCurrent = if (state.currentSong?.id == song.id) song else state.currentSong
            state.copy(queue = updatedQueue, currentSong = updatedCurrent)
        }
    }

    private fun applyShuffleAndRepeat(controller: MediaController) {
        controller.shuffleModeEnabled = _state.value.shuffleEnabled
        controller.repeatMode = when (_state.value.repeatMode) {
            RepeatMode.OFF -> Player.REPEAT_MODE_OFF
            RepeatMode.ALL -> Player.REPEAT_MODE_ALL
            RepeatMode.ONE -> Player.REPEAT_MODE_ONE
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch(Dispatchers.Main) {
            while (isActive) {
                val controller = mediaController
                val currentSong = _state.value.currentSong
                val pos = controller?.currentPosition ?: _ticker.value.positionMs
                val dur = (controller?.duration?.takeIf { it > 0 } ?: currentSong?.durationMs ?: 1L)
                val bpm = (currentSong?.bpm ?: 96).coerceIn(60, 180)
                val beatMs = 60_000.0 / bpm
                val beatPhase = ((pos % beatMs) / beatMs).toFloat()
                val rawPeaks = currentSong?.waveformPeaks
                val peakBoost = if (!rawPeaks.isNullOrEmpty()) {
                    val idx = ((pos.toFloat() / dur) * (rawPeaks.size - 1)).toInt()
                        .coerceIn(0, rawPeaks.lastIndex)
                    rawPeaks[idx]
                } else 0.7f
                val rawBass = (exp(-beatPhase * 4.2f) * (0.55f + 0.45f * peakBoost)).coerceIn(0f, 1f)
                // Low-pass filter for silky-smooth organic rise and decay
                smoothedBass = smoothedBass * 0.68f + rawBass * 0.32f

                _ticker.update {
                    it.copy(
                        positionMs = pos,
                        durationMs = dur,
                        bassEnergy = smoothedBass
                    )
                }
                delay(16L)
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
        smoothedBass = 0f
        _ticker.update { it.copy(bassEnergy = 0f) }
    }
}
