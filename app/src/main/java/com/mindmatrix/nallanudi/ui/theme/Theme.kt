package com.mindmatrix.nallanudi.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.runtime.CompositionLocalProvider

private val LightColors = lightColorScheme(
    primary = Color(0xFF1565C0),
    secondary = Color(0xFF2E7D32),
    tertiary = Color(0xFF00796B),
    background = Color(0xFFF7FBFF),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE8F2F7),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF17212B),
    onSurface = Color(0xFF17212B)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF90CAF9),
    secondary = Color(0xFFA5D6A7),
    tertiary = Color(0xFF80CBC4),
    background = Color(0xFF0F1720),
    surface = Color(0xFF17212B),
    surfaceVariant = Color(0xFF243241),
    onPrimary = Color(0xFF06213F),
    onSecondary = Color(0xFF0D2E12),
    onBackground = Color(0xFFEAF2F8),
    onSurface = Color(0xFFEAF2F8)
)

@Composable
fun NallaNudiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    textScale: Float = 1f,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, density.fontScale * textScale.coerceIn(0.9f, 1.4f))
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = NallaNudiTypography,
            content = content
        )
    }
}
