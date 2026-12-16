package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val PoissonDarkColorScheme =
  darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = ObsidianBg,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldBright,
    secondary = AmberAccent,
    onSecondary = ObsidianBg,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = AmberAccent,
    tertiary = SkyAway,
    onTertiary = ObsidianBg,
    tertiaryContainer = SkyContainer,
    onTertiaryContainer = SkyAway,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = CardSurface,
    surfaceContainerHigh = CardSurfaceElevated,
    outline = BorderHairline,
    error = CoralError,
    onError = TextPrimary,
    errorContainer = CoralContainer,
    onErrorContainer = CoralError,
  )

private val PoissonShapes =
  Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
  )

@Composable
fun PoissonFootTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = PoissonDarkColorScheme,
    typography = PoissonFootTypography,
    shapes = PoissonShapes,
    content = content,
  )
}
