package com.bloom.fitness.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = Rose,
    onPrimary = Color.White,
    primaryContainer = Blush,
    onPrimaryContainer = Plum,
    secondary = Coral,
    onSecondary = Color.White,
    secondaryContainer = CoralSoft,
    onSecondaryContainer = Plum,
    tertiary = Lavender,
    onTertiary = Plum,
    background = Cream,
    onBackground = Plum,
    surface = CreamCard,
    onSurface = Plum,
    surfaceVariant = BlushSoft,
    onSurfaceVariant = PlumSoft,
    outline = Mauve,
    error = Color(0xFFC0455E),
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Rose,
    onPrimary = Color.White,
    primaryContainer = RoseDeep,
    onPrimaryContainer = Color.White,
    secondary = Coral,
    onSecondary = Plum,
    background = DarkBg,
    onBackground = DarkOnBg,
    surface = DarkSurface,
    onSurface = DarkOnBg,
    surfaceVariant = Color(0xFF453539),
    onSurfaceVariant = Color(0xFFE6CDD4),
    outline = Mauve,
)

/** Signature warm gradient used on hero cards and celebration surfaces. */
object BloomGradients {
    val hero = Brush.linearGradient(listOf(Color(0xFFF7A7C0), Rose))
    val coral = Brush.linearGradient(listOf(Peach, Coral))
    val water = Brush.linearGradient(listOf(Color(0xFF9FE0EA), WaterColor))
    val calm = Brush.verticalGradient(listOf(BlushSoft, Cream))
}

@Composable
fun BloomTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colors.background.toArgb()
            window.navigationBarColor = colors.background.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = colors,
        typography = BloomTypography,
        shapes = BloomShapes,
        content = content
    )
}
