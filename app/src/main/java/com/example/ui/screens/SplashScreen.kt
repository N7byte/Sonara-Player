package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CoralGlow
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.ElectricLavender
import com.example.ui.theme.MidnightIndigo
import com.example.ui.theme.SonaraCoral
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SonaraSplashScreen(
    onPlayChime: () -> Unit,
    onFinished: () -> Unit,
    logoHeroModifier: Modifier = Modifier
) {
    val logoScale = remember { Animatable(0.42f) }
    val logoAlpha = remember { Animatable(0f) }
    val shockwave = remember { Animatable(0f) }
    val titleProgress = remember { Animatable(0f) }
    val taglineProgress = remember { Animatable(0f) }
    val burstIntensity = remember { Animatable(0f) }

    val loopTransition = rememberInfiniteTransition(label = "splashLoop")
    val eqPhase by loopTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(880, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "eqPhase"
    )
    val orbitAngle by loopTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitAngle"
    )

    val smoothEase = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
    LaunchedEffect(Unit) {
        onPlayChime()
        launch { logoAlpha.animateTo(1f, tween(280, easing = smoothEase)) }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.62f,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            shockwave.animateTo(1f, tween(980, easing = smoothEase))
        }
        launch {
            burstIntensity.animateTo(1f, tween(420, easing = smoothEase))
            delay(820L)
            burstIntensity.animateTo(0.22f, tween(380, easing = smoothEase))
        }
        launch {
            delay(160L)
            titleProgress.animateTo(1f, tween(520, easing = smoothEase))
        }
        launch {
            delay(320L)
            taglineProgress.animateTo(1f, tween(460, easing = smoothEase))
        }
        delay(1680L) // Stays strictly under 1.8s before Hero-transitioning into Home
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepIndigo, Color(0xFF16123E), MidnightIndigo)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Ambient background aurora + particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val bloomRadius = size.minDimension * (0.36f + 0.14f * burstIntensity.value)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SonaraCoral.copy(alpha = 0.36f * logoAlpha.value),
                        ElectricLavender.copy(alpha = 0.18f * logoAlpha.value),
                        Color.Transparent
                    ),
                    center = center,
                    radius = bloomRadius
                ),
                radius = bloomRadius,
                center = center
            )

            // Sonic shockwave ripples radiating from center
            val wave1R = 50.dp.toPx() + 210.dp.toPx() * shockwave.value
            drawCircle(
                color = CoralGlow.copy(alpha = (1f - shockwave.value) * 0.55f),
                radius = wave1R,
                center = center,
                style = Stroke(width = 2.5.dp.toPx())
            )
            val wave2Progress = ((shockwave.value - 0.16f) / 0.84f).coerceIn(0f, 1f)
            if (wave2Progress > 0f) {
                val wave2R = 50.dp.toPx() + 185.dp.toPx() * wave2Progress
                drawCircle(
                    color = ElectricLavender.copy(alpha = (1f - wave2Progress) * 0.40f),
                    radius = wave2R,
                    center = center,
                    style = Stroke(width = 1.8.dp.toPx())
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Centerpiece: 36-bar 360° equalizer crown + counter-rotating orbital arcs + Sonara Emblem
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(250.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val logoR = 62.dp.toPx() * logoScale.value

                    // Counter-rotating orbital light arcs
                    val arc1R = logoR + 14.dp.toPx()
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(Color.Transparent, CoralGlow, SonaraCoral, Color.Transparent)
                        ),
                        startAngle = orbitAngle,
                        sweepAngle = 120f,
                        useCenter = false,
                        topLeft = Offset(cx - arc1R, cy - arc1R),
                        size = Size(arc1R * 2f, arc1R * 2f),
                        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(Color.Transparent, ElectricLavender, CoralGlow, Color.Transparent)
                        ),
                        startAngle = -orbitAngle * 1.25f + 180f,
                        sweepAngle = 110f,
                        useCenter = false,
                        topLeft = Offset(cx - arc1R, cy - arc1R),
                        size = Size(arc1R * 2f, arc1R * 2f),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // 360-degree circular equalizer burst
                    val barCount = 36
                    val innerR = logoR + 22.dp.toPx()
                    for (i in 0 until barCount) {
                        val angleRad = (i.toFloat() / barCount) * (2 * PI).toFloat()
                        val wave = abs(sin(eqPhase + i * 0.45f)) * 0.65f +
                            abs(cos(eqPhase * 1.5f - i * 0.3f)) * 0.35f
                        val barLen = (8.dp.toPx() + 28.dp.toPx() * wave) * burstIntensity.value
                        val start = Offset(
                            x = cx + innerR * cos(angleRad),
                            y = cy + innerR * sin(angleRad)
                        )
                        val end = Offset(
                            x = cx + (innerR + barLen) * cos(angleRad),
                            y = cy + (innerR + barLen) * sin(angleRad)
                        )
                        val barColor = if (i % 3 == 0) ElectricLavender else if (i % 2 == 0) CoralGlow else SonaraCoral
                        drawLine(
                            color = barColor.copy(alpha = 0.85f * logoAlpha.value),
                            start = start,
                            end = end,
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                Box(
                    modifier = logoHeroModifier
                        .size(116.dp)
                        .scale(logoScale.value)
                        .alpha(logoAlpha.value)
                        .shadow(24.dp, CircleShape, ambientColor = SonaraCoral, spotColor = SonaraCoral)
                        .clip(CircleShape)
                        .background(Color(0xFF1E1B48))
                        .border(1.5.dp, Color(0x66FFFFFF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_sonara_logo),
                        contentDescription = "Sonara brand logo",
                        modifier = Modifier.size(114.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val spacing = (9f - 6.8f * titleProgress.value).sp
            Text(
                text = stringResource(id = R.string.app_name).uppercase(),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = spacing
                ),
                color = Color.White,
                modifier = Modifier.alpha(titleProgress.value)
            )

            Spacer(modifier = Modifier.height(8.dp))

            val tagOffsetY = ((1f - taglineProgress.value) * 28f).roundToInt()
            Text(
                text = stringResource(id = R.string.tagline),
                style = MaterialTheme.typography.titleMedium.copy(
                    letterSpacing = 1.2.sp
                ),
                color = CoralGlow.copy(alpha = 0.95f),
                modifier = Modifier
                    .offset { IntOffset(0, tagOffsetY) }
                    .alpha(taglineProgress.value)
            )
        }
    }
}
