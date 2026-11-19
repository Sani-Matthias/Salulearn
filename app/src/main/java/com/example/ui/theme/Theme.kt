package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

val LocalSaluPalette = staticCompositionLocalOf { SaluPalette() }

private val SaluShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SaluLearnTheme(
    equippedThemeId: String? = null,
    content: @Composable () -> Unit
) {
    val palette = paletteForTheme(equippedThemeId)
    val colorScheme = lightColorScheme(
        primary = palette.primary,
        onPrimary = White,
        primaryContainer = palette.primaryLight,
        onPrimaryContainer = White,
        secondary = palette.info,
        onSecondary = White,
        tertiary = palette.success,
        onTertiary = White,
        background = palette.background,
        onBackground = palette.text,
        surface = palette.background,
        onSurface = palette.text,
        surfaceVariant = palette.surface,
        onSurfaceVariant = palette.textMuted,
        outline = palette.border,
        error = CoralPrimary,
        onError = White
    )

    CompositionLocalProvider(LocalSaluPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SaluTypography,
            shapes = SaluShapes,
            content = content
        )
    }
}
