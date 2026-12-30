package org.example.lima.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val OlivePrimary = Color(0xFF68785E)
val OliveOnPrimary = Color(0xFFFFFFFF)
val OlivePrimaryContainer = Color(0xFFD4E0CD)
val OliveOnPrimaryContainer = Color(0xFF223419)

val OliveSecondary = Color(0xFF7A8473)
val OliveSecondaryContainer = Color(0xFFE2EBE0)
val OliveOnSecondaryContainer = Color(0xFF161F13)

val OliveBackground = Color(0xFFF7F9F5)
val OliveSurface = Color(0xFFF7F9F5)
val OliveOnSurface = Color(0xFF1A1D18)

val DarkOlivePrimary = Color(0xFF98A88E)
val DarkOliveBackground = Color(0xFF121411)
val DarkOliveSurface = Color(0xFF121411)
val DarkOliveOnSurface = Color(0xFFE2E6DF)

private val LightColorScheme = lightColorScheme(
    primary = OlivePrimary,
    onPrimary = OliveOnPrimary,
    primaryContainer = OlivePrimaryContainer,
    onPrimaryContainer = OliveOnPrimaryContainer,
    secondary = OliveSecondary,
    secondaryContainer = OliveSecondaryContainer,
    onSecondaryContainer = OliveOnSecondaryContainer,
    background = OliveBackground,
    surface = OliveSurface,
    onSurface = OliveOnSurface
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkOlivePrimary,
    onPrimary = Color(0xFF121A0E),
    primaryContainer = Color(0xFF33422A),
    onPrimaryContainer = Color(0xFFD4E0CD),
    background = DarkOliveBackground,
    surface = DarkOliveSurface,
    onSurface = DarkOliveOnSurface
)

@Composable
fun LimaStoreTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
