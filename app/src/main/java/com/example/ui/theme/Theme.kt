package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SonaraLightColorScheme = lightColorScheme(
    primary = SonaraCoral,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5DA),
    onPrimaryContainer = Color(0xFF6B2208),
    secondary = ElectricLavender,
    onSecondary = Color.White,
    secondaryContainer = VelvetPlum,
    onSecondaryContainer = DeepIndigo,
    tertiary = AuroraTeal,
    onTertiary = Color.White,
    background = LightMistTop,
    onBackground = TextPrimary,
    surface = LightSheetSurface,
    onSurface = TextPrimary,
    surfaceVariant = LightLavenderBase,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorderSubtle,
    outlineVariant = GlassBorder
)

private val SonaraDarkColorScheme = darkColorScheme(
    primary = SonaraCoral,
    onPrimary = Color(0xFF1A0A04),
    primaryContainer = Color(0xFF4A2518),
    onPrimaryContainer = CoralGlow,
    secondary = ElectricLavender,
    onSecondary = MidnightIndigo,
    secondaryContainer = Color(0xFF3E2B7A),
    onSecondaryContainer = Color.White,
    tertiary = AuroraTeal,
    onTertiary = MidnightIndigo,
    background = Color(0xFF0E0C28),
    onBackground = Color(0xFFF8FAFC),
    surface = DeepIndigo,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = TwilightIndigo,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0x3DFFFFFF),
    outlineVariant = Color(0x22FFFFFF)
)

val SonaraShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun SonaraTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) SonaraDarkColorScheme else SonaraLightColorScheme,
        typography = SonaraTypography,
        shapes = SonaraShapes,
        content = content
    )
}
