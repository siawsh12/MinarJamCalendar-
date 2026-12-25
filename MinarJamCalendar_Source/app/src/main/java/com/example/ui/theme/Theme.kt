package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.data.calendar.AppThemePattern

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF381E72),
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkPrimary,
    onSecondary = DarkBackground,
    tertiary = DarkPrimary,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onBackground = DarkOnBackground,
    onSurface = DarkOnSurface,
    outline = DarkOutline,
    error = HolidayRoseRed
)

private val FloralNatureColorScheme = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF0A140E),
    primaryContainer = Color(0xFF2E7D32),
    onPrimaryContainer = Color(0xFFE8F5E9),
    secondary = Color(0xFFA5D6A7),
    onSecondary = Color(0xFF101C15),
    tertiary = Color(0xFFC8E6C9),
    background = Color(0xFF101C15), // Deep Forest Green
    surface = Color(0xFF192A20),    // Botanical Surface
    surfaceVariant = Color(0xFF233B2C),
    onBackground = Color(0xFFE8F5E9),
    onSurface = Color(0xFFE8F5E9),
    outline = Color(0xFF4C7D5D),
    error = HolidayRoseRed
)

private val TazhibClassicColorScheme = darkColorScheme(
    primary = Color(0xFFFFD700),    // Tazhib Classic Gold
    onPrimary = Color(0xFF1A1400),
    primaryContainer = Color(0xFF332900),
    onPrimaryContainer = Color(0xFFFFF9E6),
    secondary = Color(0xFF4FC3F7),  // Turquoise / Firoozeh
    onSecondary = Color(0xFF0A101C),
    tertiary = Color(0xFF81D4FA),
    background = Color(0xFF0A101C), // Royal Lapis Lazuli Dark Blue
    surface = Color(0xFF131E33),    // Azure Night Surface
    surfaceVariant = Color(0xFF1D2E4D),
    onBackground = Color(0xFFF5F7FF),
    onSurface = Color(0xFFF5F7FF),
    outline = Color(0xFF3D5A80),
    error = HolidayRoseRed
)

private val CalligraphyArtColorScheme = darkColorScheme(
    primary = Color(0xFFFFB74D),    // Warm Amber Calligraphy Gold
    onPrimary = Color(0xFF261605),
    primaryContainer = Color(0xFF4A3319),
    onPrimaryContainer = Color(0xFFFFF3E0),
    secondary = Color(0xFFFFCC80),
    onSecondary = Color(0xFF1A1512),
    tertiary = Color(0xFFFFE0B2),
    background = Color(0xFF1A1512), // Classic Ink / Espresso Dark Brown
    surface = Color(0xFF29221D),    // Warm Mocha Surface
    surfaceVariant = Color(0xFF3B312A),
    onBackground = Color(0xFFFBE9E7),
    onSurface = Color(0xFFFBE9E7),
    outline = Color(0xFF6D5A4C),
    error = HolidayRoseRed
)

@Composable
fun MultiCalendarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep consistent brand colors for calendar theme
    themePattern: AppThemePattern = AppThemePattern.DEFAULT_DARK,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        themePattern == AppThemePattern.FLORAL_NATURE -> FloralNatureColorScheme
        themePattern == AppThemePattern.TAZHIB_CLASSIC -> TazhibClassicColorScheme
        themePattern == AppThemePattern.CALLIGRAPHY_ART -> CalligraphyArtColorScheme
        else -> DarkColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
