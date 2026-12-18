package com.fearless.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = CyanPrimary,
    onPrimary = TextDark,
    primaryContainer = NavyCardElevated,
    onPrimaryContainer = CyanPrimary,
    secondary = CyanGlow,
    onSecondary = TextDark,
    tertiary = TealAccent,
    background = NavyDeep,
    onBackground = TextWhite,
    surface = NavySurface,
    onSurface = TextWhite,
    surfaceVariant = NavyCard,
    onSurfaceVariant = TextMuted,
    outline = NavyBorder
)

@Composable
fun FearLessTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
