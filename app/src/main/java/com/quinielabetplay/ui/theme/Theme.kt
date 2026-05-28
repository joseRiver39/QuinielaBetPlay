package com.quinielabetplay.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Responsabilidad: Configuración del tema MaterialTheme (paleta de colores, tipografía y estilo global de la UI).

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryGreen,
    secondary = SecondaryYellow,
    background = BackgroundDark,
    surface = SurfaceColorDark,
    onPrimary = OnPrimary,
    onSecondary = OnSecondary,
    onBackground = OnBackgroundDark,
    onSurface = OnSurfaceDark
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    secondary = SecondaryYellow,
    background = BackgroundLight,
    surface = SurfaceColorLight,
    onPrimary = OnPrimary,
    onSecondary = OnSecondary,
    onBackground = OnBackgroundLight,
    onSurface = OnSurfaceLight
)

@Composable
fun QuinielaBetPlayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Soporte dinámico desactivado intencionalmente para mantener la identidad de marca verde/amarilla de la app
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Cambia el color de la barra de estado para que coincida con el verde oscuro del fútbol colombiano
            window.statusBarColor = colorScheme.primary.toArgb()
            
            val insetsController = WindowCompat.getInsetsController(window, view)
            // Ajusta la visibilidad de los íconos en la barra de estado según el modo (oscuro o claro)
            insetsController.isAppearanceLightStatusBars = false // Siempre iconos claros sobre verde oscuro
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}