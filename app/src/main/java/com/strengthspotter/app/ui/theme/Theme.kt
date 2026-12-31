package com.strengthspotter.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Purple600,
    onPrimary = White,
    primaryContainer = Purple100,
    onPrimaryContainer = Purple700,
    secondary = Blue600,
    onSecondary = White,
    secondaryContainer = Blue50,
    onSecondaryContainer = Blue700,
    background = Color(0xFFF8FAFC),
    onBackground = Slate900,
    surface = White,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate700,
    outline = Slate300
)

private val DarkColors = darkColorScheme(
    primary = Purple300,
    onPrimary = Slate900,
    primaryContainer = Purple700,
    onPrimaryContainer = Purple50,
    secondary = Color(0xFF93C5FD),
    onSecondary = Slate900,
    secondaryContainer = Blue700,
    onSecondaryContainer = Blue50,
    background = Slate900,
    onBackground = White,
    surface = Slate800,
    onSurface = White,
    surfaceVariant = Slate700,
    onSurfaceVariant = Slate100,
    outline = Slate500
)

@Composable
fun StrengthSpotterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
