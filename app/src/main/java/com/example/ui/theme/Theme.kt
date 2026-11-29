package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val LiteTvColorScheme = darkColorScheme(
    primary = CyanAccent,
    onPrimary = ObsidianVoid,
    primaryContainer = ObsidianCardFocused,
    onPrimaryContainer = TextPrimary,
    secondary = TealGlow,
    onSecondary = ObsidianVoid,
    secondaryContainer = ObsidianElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = IndigoTint,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = TextSecondary,
    outline = ObsidianOutline,
    error = CoralAlert,
    onError = ObsidianVoid
)

private val LiteTvShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun LiteTvTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LiteTvColorScheme,
        typography = LiteTvTypography,
        shapes = LiteTvShapes,
        content = content
    )
}
