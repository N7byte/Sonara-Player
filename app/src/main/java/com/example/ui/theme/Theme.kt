package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SonaraColorScheme = darkColorScheme(
    primary = SonaraCoral,
    onPrimary = Color(0xFF1A0A04),
    primaryContainer = Color(0xFF4A2518),
    onPrimaryContainer = CoralGlow,
    secondary = ElectricLavender,
    onSecondary = MidnightIndigo,
    secondaryContainer = VelvetPlum,
    onSecondaryContainer = TextPrimary,
    tertiary = AuroraTeal,
    onTertiary = MidnightIndigo,
    background = MidnightIndigo,
    onBackground = TextPrimary,
    surface = DeepIndigo,
    onSurface = TextPrimary,
    surfaceVariant = TwilightIndigo,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    outlineVariant = GlassBorderSubtle
)

val SonaraShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun SonaraTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SonaraColorScheme,
        typography = SonaraTypography,
        shapes = SonaraShapes,
        content = content
    )
}
