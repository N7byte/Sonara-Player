package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.domain.model.DynamicPaletteColors
import com.example.domain.model.PlaybackState
import com.example.domain.model.PlaybackTickerState
import com.example.domain.model.Playlist
import com.example.domain.model.RepeatMode
import com.example.domain.model.Song
import com.example.playback.SoundPreset
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.HarmonicAuraHalo
import com.example.ui.components.SongArtworkImage
import com.example.ui.components.WaveformSeekbar
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.CoralGlow
import com.example.ui.theme.ElectricLavender
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.LightMistTop
import com.example.ui.theme.LightSheetSurface
import com.example.ui.theme.SonaraCoral
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
    playbackState: PlaybackState,
    tickerFlow: StateFlow<PlaybackTickerState>,
    palette: DynamicPaletteColors,
    playlists: List<Playlist>,
    activeSoundPreset: SoundPreset,
    onSelectSoundPreset: (SoundPreset) -> Unit,
    onClose: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Float) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleLike: (Song) -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onAddSongToPlaylist: (String, String) -> Unit,
    artworkHeroModifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val song = playbackState.currentSong ?: return
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showQueueSheet by remember { mutableStateOf(false) }
    var showAddPlaylistSheet by remember { mutableStateOf(false) }
    var showSoundPresetSheet by remember { mutableStateOf(false) }
    val dragOffsetY = remember { Animatable(0f) }

    val likeScale by animateFloatAsState(
        targetValue = if (song.isLiked) 1.15f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "nowLikeBounce"
    )
    val likeTint by animateColorAsState(
        targetValue = if (song.isLiked) SonaraCoral else TextPrimary,
        animationSpec = tween(240),
        label = "nowLikeTint"
    )
    val shuffleTint by animateColorAsState(
        targetValue = if (playbackState.shuffleEnabled) SonaraCoral else TextMuted,
        animationSpec = tween(220),
        label = "shuffleTint"
    )
    val repeatTint by animateColorAsState(
        targetValue = if (playbackState.repeatMode == RepeatMode.OFF) TextMuted else SonaraCoral,
        animationSpec = tween(220),
        label = "repeatTint"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationY = dragOffsetY.value
                val p = (dragOffsetY.value / 720f).coerceIn(0f, 1f)
                val s = 1f - p * 0.055f
                scaleX = s
                scaleY = s
                alpha = 1f - p * 0.35f
            }
            .background(LightMistTop)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            val next = (dragOffsetY.value + dragAmount).coerceAtLeast(0f)
                            dragOffsetY.snapTo(next)
                        }
                    },
                    onDragEnd = {
                        val shouldDismiss = dragOffsetY.value > 180f
                        scope.launch {
                            if (shouldDismiss) {
                                onClose()
                            } else {
                                dragOffsetY.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.82f,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )
                            }
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            dragOffsetY.animateTo(0f, spring(dampingRatio = 0.82f))
                        }
                    }
                )
            }
    ) {
        // Soft blurred album-art color wash on Light Mode canvas
        val artModel: Any = song.artworkUri ?: song.artworkResId ?: R.drawable.img_cover_dreamy_1796965741397
        val fallbackPainter = painterResource(id = R.drawable.img_cover_dreamy_1796965741397)
        AsyncImage(
            model = ImageRequest.Builder(context).data(artModel).crossfade(350).build(),
            placeholder = fallbackPainter,
            error = fallbackPainter,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .blur(62.dp)
                .alpha(0.28f)
        )
        AtmosphericBackdrop(
            palette = palette,
            tickerFlow = tickerFlow,
            modifier = Modifier.alpha(0.84f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x55FAF8FF),
                            Color(0x28F4F1FF),
                            Color(0xA6FFF3EB)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 10.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FrostedGlassCard(
                    shape = CircleShape,
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("now_playing_close_button")
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Minimize Now Playing",
                            tint = TextPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "NOW PLAYING",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp
                        ),
                        color = SonaraCoral
                    )
                    Text(
                        text = song.album,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FrostedGlassCard(
                    shape = CircleShape,
                    onClick = { showAddPlaylistSheet = true },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("now_playing_add_playlist_button")
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.PlaylistAdd,
                            contentDescription = "Add to playlist",
                            tint = TextPrimary
                        )
                    }
                }
            }

            // Living Harmonic Aura Halo + Bass-Pulsing Album Art
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                contentAlignment = Alignment.Center
            ) {
                HarmonicAuraHalo(
                    isPlaying = playbackState.isPlaying,
                    tickerFlow = tickerFlow,
                    primaryGlow = palette.primaryGlow,
                    secondaryGlow = palette.secondaryGlow,
                    peaks = song.waveformPeaks,
                    modifier = Modifier.size(336.dp)
                )

                BassPulseArtwork(
                    song = song,
                    isPlaying = playbackState.isPlaying,
                    tickerFlow = tickerFlow,
                    glowColor = palette.primaryGlow,
                    artworkHeroModifier = artworkHeroModifier
                )
            }

            // Track Info + Heart
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${song.artist} • ${song.category.label}",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                FrostedGlassCard(
                    shape = CircleShape,
                    glowColor = if (song.isLiked) SonaraCoral else null,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleLike(song)
                    },
                    modifier = Modifier
                        .size(50.dp)
                        .testTag("now_playing_like_button")
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (song.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (song.isLiked) "Unlike song" else "Like song",
                            tint = likeTint,
                            modifier = Modifier.graphicsLayer {
                                scaleX = likeScale
                                scaleY = likeScale
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Real Interactive Waveform Seekbar + Monospace Timestamps
            Column(modifier = Modifier.fillMaxWidth()) {
                WaveformSeekbar(
                    peaks = song.waveformPeaks,
                    isPlaying = playbackState.isPlaying,
                    tickerFlow = tickerFlow,
                    accentColor = palette.accentColor,
                    onSeek = onSeek
                )
                Spacer(modifier = Modifier.height(4.dp))
                NowPlayingTimeRow(
                    bpm = song.bpm,
                    fallbackDurationMs = playbackState.durationMs,
                    tickerFlow = tickerFlow
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Transport Controls with Luminous Glassmorphic Play/Pause Orb
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleShuffle()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("now_playing_shuffle_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shuffle,
                        contentDescription = "Toggle shuffle",
                        tint = shuffleTint
                    )
                }

                FrostedGlassCard(
                    shape = CircleShape,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPrevious()
                    },
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("now_playing_prev_button")
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.SkipPrevious,
                            contentDescription = "Previous track",
                            tint = TextPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(90.dp)
                ) {
                    PlayOrbBassHalo(
                        isPlaying = playbackState.isPlaying,
                        tickerFlow = tickerFlow,
                        accentColor = palette.accentColor
                    )
                    Surface(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onTogglePlayPause()
                        },
                        shape = CircleShape,
                        color = SonaraCoral,
                        shadowElevation = 18.dp,
                        modifier = Modifier
                            .size(72.dp)
                            .testTag("now_playing_play_pause_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(CoralGlow, SonaraCoral, Color(0xFFE85D2A))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedContent(
                                targetState = playbackState.isPlaying,
                                transitionSpec = {
                                    (scaleIn(spring(dampingRatio = 0.68f)) + fadeIn(tween(150))) togetherWith
                                        (scaleOut(tween(120)) + fadeOut(tween(120)))
                                },
                                label = "nowPlayingPlayIcon"
                            ) { playing ->
                                Icon(
                                    imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (playing) "Pause" else "Play",
                                    tint = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                    }
                }

                FrostedGlassCard(
                    shape = CircleShape,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onNext()
                    },
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("now_playing_next_button")
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = "Next track",
                            tint = TextPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onCycleRepeat()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("now_playing_repeat_button")
                ) {
                    val repeatIcon = if (playbackState.repeatMode == RepeatMode.ONE) {
                        Icons.Filled.RepeatOne
                    } else Icons.Filled.Repeat
                    Icon(
                        imageVector = repeatIcon,
                        contentDescription = "Cycle repeat mode",
                        tint = repeatTint
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Frosted Utility Dock (Sound FX / EQ + Queue)
            FrostedGlassCard(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        onClick = { showSoundPresetSheet = true },
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0x9EFFFFFF),
                        border = BorderStroke(1.dp, GlassBorderSubtle),
                        modifier = Modifier.testTag("now_playing_sound_fx_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Equalizer,
                                contentDescription = "Sound FX Presets",
                                tint = SonaraCoral,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Vibe: ${activeSoundPreset.label}",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                        }
                    }

                    Surface(
                        onClick = { showQueueSheet = true },
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0x9EFFFFFF),
                        border = BorderStroke(1.dp, GlassBorderSubtle),
                        modifier = Modifier.testTag("now_playing_queue_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                                contentDescription = "Up Next Queue",
                                tint = ElectricLavender,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Queue (${playbackState.queue.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSoundPresetSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSoundPresetSheet = false },
            containerColor = LightSheetSurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Sound Vibe & Bass Boost",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Shape the live equalizer and sub-bass warmth",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                FrostedGlassCard(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 18.dp)
                    ) {
                        val pts = activeSoundPreset.bandGainsDb
                        val midY = size.height * 0.58f
                        val path = Path()
                        pts.forEachIndexed { idx, gain ->
                            val x = (idx.toFloat() / (pts.size - 1)) * size.width
                            val y = (midY - gain * size.height * 0.44f).coerceIn(4f, size.height - 4f)
                            if (idx == 0) path.moveTo(x, y) else {
                                val prevX = ((idx - 1).toFloat() / (pts.size - 1)) * size.width
                                val prevY = (midY - pts[idx - 1] * size.height * 0.44f).coerceIn(4f, size.height - 4f)
                                path.cubicTo((prevX + x) / 2f, prevY, (prevX + x) / 2f, y, x, y)
                            }
                        }
                        drawLine(
                            color = Color(0x281E1B4B),
                            start = Offset(0f, midY),
                            end = Offset(size.width, midY),
                            strokeWidth = 1.dp.toPx()
                        )
                        drawPath(
                            path = path,
                            brush = Brush.horizontalGradient(listOf(ElectricLavender, SonaraCoral, CoralGlow)),
                            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                SoundPreset.entries.forEach { preset ->
                    val selected = preset == activeSoundPreset
                    FrostedGlassCard(
                        shape = RoundedCornerShape(18.dp),
                        glowColor = if (selected) SonaraCoral else null,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectSoundPreset(preset)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) SonaraCoral else GlassBorder,
                                shape = RoundedCornerShape(18.dp)
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) SonaraCoral else TextPrimary
                                )
                                Text(
                                    text = preset.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                            Text(
                                text = "Bass +${preset.bassStrength / 10}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) SonaraCoral else TextMuted
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showQueueSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQueueSheet = false },
            containerColor = LightSheetSurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Playing Queue",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(340.dp)
                ) {
                    items(playbackState.queue, key = { it.id }) { item ->
                        val active = item.id == song.id
                        TrackGlassRow(
                            song = item,
                            isCurrent = active,
                            isPlaying = active && playbackState.isPlaying,
                            onPlayClick = {
                                onPlaySong(item, playbackState.queue)
                                showQueueSheet = false
                            },
                            onToggleLike = { onToggleLike(item) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showAddPlaylistSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddPlaylistSheet = false },
            containerColor = LightSheetSurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Add \"${song.title}\" to Playlist",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(14.dp))
                if (playlists.isEmpty()) {
                    Text(
                        text = "Create a playlist in Library first.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.height(280.dp)
                    ) {
                        items(playlists, key = { it.id }) { pl ->
                            FrostedGlassCard(
                                onClick = {
                                    onAddSongToPlaylist(pl.id, song.id)
                                    showAddPlaylistSheet = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = pl.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "${pl.songIds.size} songs",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.PlaylistAdd,
                                        contentDescription = "Add to ${pl.name}",
                                        tint = SonaraCoral
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun BassPulseArtwork(
    song: Song,
    isPlaying: Boolean,
    tickerFlow: StateFlow<PlaybackTickerState>,
    glowColor: Color,
    artworkHeroModifier: Modifier
) {
    val basePlayScale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.955f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "artPlayRestScale"
    )
    val ticker by tickerFlow.collectAsStateWithLifecycle()

    SongArtworkImage(
        artworkResId = song.artworkResId,
        artworkUri = song.artworkUri,
        contentDescription = "${song.title} album art",
        cornerRadius = 34.dp,
        modifier = artworkHeroModifier
            .size(258.dp)
            .graphicsLayer {
                val bassLift = if (isPlaying) ticker.bassEnergy * 0.048f else 0f
                val s = basePlayScale + bassLift
                scaleX = s
                scaleY = s
            }
            .shadow(
                elevation = 28.dp,
                shape = RoundedCornerShape(34.dp),
                ambientColor = glowColor,
                spotColor = glowColor
            )
            .border(2.dp, Color.White, RoundedCornerShape(34.dp))
    )
}

@Composable
private fun NowPlayingTimeRow(
    bpm: Int,
    fallbackDurationMs: Long,
    tickerFlow: StateFlow<PlaybackTickerState>
) {
    val ticker by tickerFlow.collectAsStateWithLifecycle()
    val duration = if (ticker.durationMs > 0L) ticker.durationMs else fallbackDurationMs

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = formatDurationMs(ticker.positionMs),
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
        Surface(
            shape = RoundedCornerShape(50),
            color = Color(0xAAFFFFFF),
            border = BorderStroke(1.dp, GlassBorder)
        ) {
            Text(
                text = "$bpm BPM • HI-FI",
                style = MaterialTheme.typography.labelSmall,
                color = SonaraCoral,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
            )
        }
        Text(
            text = formatDurationMs(duration),
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
    }
}

@Composable
private fun PlayOrbBassHalo(
    isPlaying: Boolean,
    tickerFlow: StateFlow<PlaybackTickerState>,
    accentColor: Color
) {
    val baseRingScale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.90f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "playOrbRestScale"
    )
    val ticker by tickerFlow.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .size(84.dp)
            .graphicsLayer {
                val s = baseRingScale + (if (isPlaying) ticker.bassEnergy * 0.11f else 0f)
                scaleX = s
                scaleY = s
            }
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(
                        accentColor.copy(alpha = 0.35f),
                        Color(0x44FFFFFF),
                        Color.Transparent
                    )
                )
            )
            .border(1.5.dp, Color.White, CircleShape)
    )
}
