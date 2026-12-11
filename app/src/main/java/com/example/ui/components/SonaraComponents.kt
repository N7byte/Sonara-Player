package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.domain.model.DynamicPaletteColors
import com.example.domain.model.PlaybackTickerState
import com.example.domain.model.Song
import com.example.ui.theme.CoralGlow
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.ElectricLavender
import com.example.ui.theme.LightLavenderBase
import com.example.ui.theme.LightMistTop
import com.example.ui.theme.LightPeachWash
import com.example.ui.theme.SonaraCoral
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun AtmosphericBackdrop(
    palette: DynamicPaletteColors,
    tickerFlow: StateFlow<PlaybackTickerState>,
    modifier: Modifier = Modifier
) {
    val primaryGlow by animateColorAsState(
        targetValue = palette.primaryGlow,
        animationSpec = tween(750, easing = FastOutSlowInEasing),
        label = "primaryGlow"
    )
    val secondaryGlow by animateColorAsState(
        targetValue = palette.secondaryGlow,
        animationSpec = tween(750, easing = FastOutSlowInEasing),
        label = "secondaryGlow"
    )
    val softMid by animateColorAsState(
        targetValue = palette.deepBackdrop,
        animationSpec = tween(750, easing = FastOutSlowInEasing),
        label = "deepBase"
    )

    val driftTransition = rememberInfiniteTransition(label = "nebulaDrift")
    val drift by driftTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(18_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "driftAngle"
    )

    val ticker by tickerFlow.collectAsStateWithLifecycle()

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    LightMistTop,
                    softMid,
                    LightLavenderBase,
                    LightPeachWash
                )
            )
        )

        val bassEnergy = ticker.bassEnergy
        val pulseBoost = 1f + bassEnergy * 0.20f
        val orb1Center = Offset(
            x = size.width * (0.84f + 0.08f * cos(drift)),
            y = size.height * (0.14f + 0.05f * sin(drift))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryGlow.copy(alpha = (0.30f + bassEnergy * 0.14f).coerceIn(0f, 0.48f)),
                    primaryGlow.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = orb1Center,
                radius = size.width * 0.88f * pulseBoost
            ),
            radius = size.width * 0.88f * pulseBoost,
            center = orb1Center
        )

        val orb2Center = Offset(
            x = size.width * (0.12f + 0.06f * sin(drift * 0.8f)),
            y = size.height * (0.46f + 0.06f * cos(drift * 0.8f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ElectricLavender.copy(alpha = 0.24f + bassEnergy * 0.08f),
                    secondaryGlow.copy(alpha = 0.10f),
                    Color.Transparent
                ),
                center = orb2Center,
                radius = size.width * 0.84f * pulseBoost
            ),
            radius = size.width * 0.84f * pulseBoost,
            center = orb2Center
        )

        val orb3Center = Offset(
            x = size.width * (0.72f - 0.08f * cos(drift * 1.2f)),
            y = size.height * (0.86f + 0.04f * sin(drift))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    CoralGlow.copy(alpha = 0.24f + bassEnergy * 0.10f),
                    Color.Transparent
                ),
                center = orb3Center,
                radius = size.width * 0.78f * pulseBoost
            ),
            radius = size.width * 0.78f * pulseBoost,
            center = orb3Center
        )
    }
}

@Composable
fun FrostedGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    glowColor: Color? = null,
    tintAlpha: Float = 0.72f,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val topAlpha = (tintAlpha + 0.56f).coerceIn(0.68f, 0.92f)
    val midAlpha = (tintAlpha + 0.44f).coerceIn(0.56f, 0.82f)
    val cardModifier = modifier
        .shadow(
            elevation = if (glowColor != null) 16.dp else 10.dp,
            shape = shape,
            ambientColor = (glowColor ?: DeepIndigo).copy(alpha = if (glowColor != null) 0.28f else 0.12f),
            spotColor = (glowColor ?: DeepIndigo).copy(alpha = if (glowColor != null) 0.32f else 0.14f)
        )
        .clip(shape)
        .background(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = topAlpha),
                    Color(0xFFF5F2FF).copy(alpha = midAlpha),
                    Color.White.copy(alpha = topAlpha * 0.92f)
                )
            )
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xF5FFFFFF),
                    Color(0xA6FFFFFF),
                    Color(0x55FFFFFF)
                )
            ),
            shape = shape
        )
        .then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        )

    Box(modifier = cardModifier, content = content)
}

@Composable
fun SongArtworkImage(
    artworkResId: Int?,
    artworkUri: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp
) {
    val context = LocalContext.current
    val model: Any = artworkUri ?: artworkResId ?: R.drawable.img_cover_dreamy_1796965741397
    val fallbackPainter = painterResource(id = R.drawable.img_cover_dreamy_1796965741397)
    val request = remember(model) {
        ImageRequest.Builder(context)
            .data(model)
            .crossfade(260)
            .build()
    }
    AsyncImage(
        model = request,
        placeholder = fallbackPainter,
        error = fallbackPainter,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(RoundedCornerShape(cornerRadius))
    )
}

@Composable
fun HarmonicAuraHalo(
    isPlaying: Boolean,
    tickerFlow: StateFlow<PlaybackTickerState>,
    primaryGlow: Color,
    secondaryGlow: Color,
    peaks: List<Float>,
    modifier: Modifier = Modifier
) {
    val animatedPrimary by animateColorAsState(
        targetValue = primaryGlow,
        animationSpec = tween(600),
        label = "haloPrimary"
    )
    val animatedSecondary by animateColorAsState(
        targetValue = secondaryGlow,
        animationSpec = tween(600),
        label = "haloSecondary"
    )

    val playIntensity by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "haloPlayIntensity"
    )

    val transition = rememberInfiniteTransition(label = "haloSpin")
    val spinAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "haloAngle"
    )
    val breathe by transition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloBreathe"
    )

    val ticker by tickerFlow.collectAsStateWithLifecycle()

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseRadius = size.minDimension * 0.39f
        val bassEnergy = ticker.bassEnergy * playIntensity
        val activeBreathe = 1f + (breathe - 1f) * playIntensity

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    animatedPrimary.copy(alpha = 0.28f + bassEnergy * 0.24f),
                    animatedSecondary.copy(alpha = 0.14f + bassEnergy * 0.12f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = size.minDimension * (0.48f + bassEnergy * 0.08f)
            ),
            radius = size.minDimension * (0.48f + bassEnergy * 0.08f),
            center = Offset(cx, cy)
        )

        val ring1Radius = baseRadius * (1.07f + bassEnergy * 0.09f) * activeBreathe
        drawCircle(
            color = animatedPrimary.copy(alpha = 0.22f + (0.20f + bassEnergy * 0.24f) * playIntensity),
            radius = ring1Radius,
            center = Offset(cx, cy),
            style = Stroke(width = 1.6.dp.toPx())
        )
        val ring2Radius = baseRadius * (1.16f + bassEnergy * 0.12f)
        drawCircle(
            color = animatedSecondary.copy(alpha = 0.14f + (0.16f + bassEnergy * 0.20f) * playIntensity),
            radius = ring2Radius,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2.dp.toPx())
        )

        val rayCount = 48
        val safePeaks = if (peaks.isNotEmpty()) peaks else List(rayCount) { 0.5f }
        for (i in 0 until rayCount) {
            val angle = (i.toFloat() / rayCount) * (2 * PI).toFloat() + spinAngle * 0.32f * playIntensity
            val peak = safePeaks[i % safePeaks.size]
            val idleWave = peak * 0.22f
            val activeWave = (0.35f + 0.65f * peak) * (0.4f + bassEnergy * 0.85f) * abs(sin(spinAngle * 2f + i * 0.55f))
            val dynamicWave = idleWave + (activeWave - idleWave) * playIntensity
            val innerR = baseRadius * 1.04f
            val outerR = innerR + (6.dp.toPx() + 18.dp.toPx() * dynamicWave)
            val start = Offset(cx + innerR * cos(angle), cy + innerR * sin(angle))
            val end = Offset(cx + outerR * cos(angle), cy + outerR * sin(angle))
            val rayColor = if (i % 2 == 0) animatedPrimary else SonaraCoral
            drawLine(
                color = rayColor.copy(alpha = 0.26f + 0.38f * playIntensity),
                start = start,
                end = end,
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun WaveformSeekbar(
    peaks: List<Float>,
    isPlaying: Boolean,
    tickerFlow: StateFlow<PlaybackTickerState>,
    accentColor: Color,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val currentOnSeek by rememberUpdatedState(onSeek)
    val ticker by tickerFlow.collectAsStateWithLifecycle()

    val progress = if (ticker.durationMs > 0L) {
        (ticker.positionMs.toFloat() / ticker.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    var isDragging by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(progress) }
    val activeProgress = if (isDragging) dragProgress else progress

    val animatedAccent by animateColorAsState(
        targetValue = accentColor,
        animationSpec = tween(500),
        label = "seekbarAccent"
    )
    val playMix by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "wavePlayMix"
    )
    val headGlowScale by animateFloatAsState(
        targetValue = if (isDragging) 1.45f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "headGlowScale"
    )

    val phaseTransition = rememberInfiniteTransition(label = "wavePhase")
    val wavePhase by phaseTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhaseAngle"
    )

    val safePeaks = if (peaks.isNotEmpty()) peaks else remember { List(52) { 0.5f } }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val badgeOffsetY = with(density) { (-24).dp.roundToPx() }
        val scrubTimeText = formatDurationMs((activeProgress * ticker.durationMs).toLong())

        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .testTag("waveform_seekbar")
                    .semantics { contentDescription = "Audio waveform seekbar" }
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            currentOnSeek(frac)
                        }
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                isDragging = true
                                dragProgress = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                dragProgress = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                            },
                            onDragEnd = {
                                isDragging = false
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                currentOnSeek(dragProgress)
                            },
                            onDragCancel = {
                                isDragging = false
                            }
                        )
                    }
            ) {
                val count = safePeaks.size
                val gapRatio = 0.36f
                val slotWidth = size.width / count
                val barWidth = (slotWidth * (1f - gapRatio)).coerceAtLeast(2.4.dp.toPx())
                val corner = CornerRadius(barWidth / 2f, barWidth / 2f)
                val centerY = size.height / 2f
                val maxBarHeight = size.height * 0.88f
                val bass = ticker.bassEnergy * playMix

                for (i in 0 until count) {
                    val normX = (i + 0.5f) / count
                    val isPlayed = normX <= activeProgress
                    val distanceToHead = abs(normX - activeProgress)
                    val headProximity = (1f - (distanceToHead * 5.5f)).coerceIn(0f, 1f)
                    val ripple = 0.10f * sin(wavePhase + i * 0.48f) * playMix
                    val reactiveBoost = (bass * 0.34f * headProximity + ripple).coerceIn(-0.08f, 0.38f)

                    val heightFraction = (safePeaks[i] + reactiveBoost).coerceIn(0.16f, 1.0f)
                    val barH = maxBarHeight * heightFraction
                    val left = i * slotWidth + (slotWidth - barWidth) / 2f
                    val top = centerY - barH / 2f

                    val barColor = when {
                        distanceToHead < 0.022f -> DeepIndigo
                        isPlayed -> animatedAccent
                        else -> Color(0x331E1B4B)
                    }

                    if (isPlayed && playMix > 0.05f) {
                        drawRoundRect(
                            color = animatedAccent.copy(alpha = 0.18f * playMix),
                            topLeft = Offset(left - 1.dp.toPx(), top - 1.5.dp.toPx()),
                            size = Size(barWidth + 2.dp.toPx(), barH + 3.dp.toPx()),
                            cornerRadius = corner
                        )
                    }

                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barH),
                        cornerRadius = corner
                    )
                }

                // Glowing playhead cursor
                val headX = (activeProgress * size.width).coerceIn(4.dp.toPx(), size.width - 4.dp.toPx())
                drawCircle(
                    color = animatedAccent.copy(alpha = 0.38f),
                    radius = 9.dp.toPx() * headGlowScale,
                    center = Offset(headX, centerY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 4.5.dp.toPx() * (0.95f + (headGlowScale - 1f) * 0.6f),
                    center = Offset(headX, centerY)
                )
                drawCircle(
                    color = animatedAccent,
                    radius = 2.4.dp.toPx(),
                    center = Offset(headX, centerY)
                )
            }

            if (isDragging) {
                val pillOffsetX = ((activeProgress * widthPx) - 54f)
                    .coerceIn(0f, (widthPx - 120f).coerceAtLeast(0f))
                    .roundToInt()
                Surface(
                    shape = RoundedCornerShape(50),
                    color = DeepIndigo,
                    border = androidx.compose.foundation.BorderStroke(1.dp, CoralGlow),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .offset { IntOffset(pillOffsetX, badgeOffsetY) }
                ) {
                    Text(
                        text = scrubTimeText,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MiniPlayerBar(
    song: Song,
    isPlaying: Boolean,
    tickerFlow: StateFlow<PlaybackTickerState>,
    palette: DynamicPaletteColors,
    onTogglePlay: () -> Unit,
    onToggleLike: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    modifier: Modifier = Modifier,
    artworkModifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val dragOffsetY = remember { Animatable(0f) }

    val likeScale by animateFloatAsState(
        targetValue = if (song.isLiked) 1.15f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "miniLikeBounce"
    )

    FrostedGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationY = dragOffsetY.value
                val liftProgress = (-dragOffsetY.value / 110f).coerceIn(0f, 1f)
                val s = 1f + liftProgress * 0.025f
                scaleX = s
                scaleY = s
            }
            .testTag("mini_player_bar")
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            val next = (dragOffsetY.value + dragAmount).coerceIn(-110f, 18f)
                            dragOffsetY.snapTo(next)
                        }
                    },
                    onDragEnd = {
                        val shouldOpen = dragOffsetY.value < -40f
                        scope.launch {
                            if (shouldOpen) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenNowPlaying()
                            }
                            dragOffsetY.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = 0.78f,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            dragOffsetY.animateTo(0f, spring(dampingRatio = 0.8f))
                        }
                    }
                )
            },
        shape = RoundedCornerShape(24.dp),
        glowColor = palette.primaryGlow,
        tintAlpha = 0.34f,
        onClick = onOpenNowPlaying
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isPlaying) {
                        MiniArtworkBassGlow(
                            tickerFlow = tickerFlow,
                            glowColor = palette.primaryGlow
                        )
                    }
                    SongArtworkImage(
                        artworkResId = song.artworkResId,
                        artworkUri = song.artworkUri,
                        contentDescription = "${song.title} album art",
                        modifier = artworkModifier.size(48.dp),
                        cornerRadius = 14.dp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isPlaying) {
                            EqualizerMiniBars(
                                isPlaying = true,
                                tint = SonaraCoral,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                        }
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleLike()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("mini_like_button")
                ) {
                    val likeTint by animateColorAsState(
                        targetValue = if (song.isLiked) SonaraCoral else TextSecondary,
                        animationSpec = tween(240),
                        label = "miniLikeTint"
                    )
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
                Surface(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTogglePlay()
                    },
                    shape = CircleShape,
                    color = SonaraCoral,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("mini_play_pause_button")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(listOf(CoralGlow, SonaraCoral))),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = isPlaying,
                            transitionSpec = {
                                (scaleIn(spring(dampingRatio = 0.7f)) + fadeIn(tween(140))) togetherWith
                                    (scaleOut(tween(120)) + fadeOut(tween(120)))
                            },
                            label = "miniPlayIcon"
                        ) { playing ->
                            Icon(
                                imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (playing) "Pause" else "Play",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
            MiniProgressStrip(tickerFlow = tickerFlow)
        }
    }
}

@Composable
private fun MiniArtworkBassGlow(
    tickerFlow: StateFlow<PlaybackTickerState>,
    glowColor: Color
) {
    val ticker by tickerFlow.collectAsStateWithLifecycle()
    Box(
        modifier = Modifier
            .size(50.dp)
            .graphicsLayer {
                val s = 1f + ticker.bassEnergy * 0.14f
                scaleX = s
                scaleY = s
                alpha = 0.28f + ticker.bassEnergy * 0.24f
            }
            .clip(RoundedCornerShape(16.dp))
            .background(glowColor)
    )
}

@Composable
private fun MiniProgressStrip(tickerFlow: StateFlow<PlaybackTickerState>) {
    val ticker by tickerFlow.collectAsStateWithLifecycle()
    val progress = if (ticker.durationMs > 0L) {
        (ticker.positionMs.toFloat() / ticker.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(3.dp)
    ) {
        drawRect(color = Color(0x1E1E1B4B))
        if (progress > 0f) {
            drawRect(
                brush = Brush.horizontalGradient(
                    listOf(ElectricLavender, SonaraCoral, CoralGlow)
                ),
                size = Size(width = size.width * progress, height = size.height)
            )
        }
    }
}

@Composable
fun EqualizerMiniBars(
    isPlaying: Boolean,
    tint: Color = SonaraCoral,
    modifier: Modifier = Modifier
) {
    val playMix by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = tween(260),
        label = "eqBarsMix"
    )
    val transition = rememberInfiniteTransition(label = "miniEq")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(920, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "miniEqPhase"
    )

    Canvas(
        modifier = modifier
            .width(21.dp)
            .height(18.dp)
    ) {
        val barWidth = 3.dp.toPx()
        val gap = 3.dp.toPx()
        val corner = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        for (i in 0..3) {
            val dynamicH = (6.dp.toPx() + 12.dp.toPx() * abs(sin(phase + i * 1.1f)))
            val barH = 6.dp.toPx() + (dynamicH - 6.dp.toPx()) * playMix
            val left = i * (barWidth + gap)
            drawRoundRect(
                color = tint,
                topLeft = Offset(left, size.height - barH),
                size = Size(barWidth, barH),
                cornerRadius = corner
            )
        }
    }
}

fun formatDurationMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%d:%02d".format(min, sec)
}
