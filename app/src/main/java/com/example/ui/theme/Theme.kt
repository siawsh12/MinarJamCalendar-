package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.data.calendar.AppThemePattern

val LocalIsDarkTheme = staticCompositionLocalOf { true }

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
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = DarkOutline,
    error = HolidayRoseRed
)

private val DefaultLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = Color(0xFF00796B),
    onSecondary = Color.White,
    tertiary = Color(0xFF0277BD),
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightSurfaceVariant,
    onBackground = LightOnBackground,
    onSurface = LightOnSurface,
    onSurfaceVariant = Color(0xFF49454F),
    outline = LightOutline,
    error = LightHolidayRed
)

private val FloralNatureDarkColorScheme = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF0A140E),
    primaryContainer = Color(0xFF2E7D32),
    onPrimaryContainer = Color(0xFFE8F5E9),
    secondary = Color(0xFFA5D6A7),
    onSecondary = Color(0xFF101C15),
    tertiary = Color(0xFFC8E6C9),
    background = Color(0xFF101C15),
    surface = Color(0xFF192A20),
    surfaceVariant = Color(0xFF233B2C),
    onBackground = Color(0xFFE8F5E9),
    onSurface = Color(0xFFE8F5E9),
    onSurfaceVariant = Color(0xFFB9D4C2),
    outline = Color(0xFF4C7D5D),
    error = HolidayRoseRed
)

private val FloralNatureLightColorScheme = lightColorScheme(
    primary = Color(0xFF2E7D32),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF1B5E20),
    secondary = Color(0xFF00897B),
    onSecondary = Color.White,
    tertiary = Color(0xFF558B2F),
    background = Color(0xFFF2F8F3),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE3EFE5),
    onBackground = Color(0xFF102016),
    onSurface = Color(0xFF102016),
    onSurfaceVariant = Color(0xFF3B5242),
    outline = Color(0xFFBBD6C0),
    error = LightHolidayRed
)

private val TazhibClassicDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFD700),
    onPrimary = Color(0xFF1A1400),
    primaryContainer = Color(0xFF332900),
    onPrimaryContainer = Color(0xFFFFF9E6),
    secondary = Color(0xFF4FC3F7),
    onSecondary = Color(0xFF0A101C),
    tertiary = Color(0xFF81D4FA),
    background = Color(0xFF0A101C),
    surface = Color(0xFF131E33),
    surfaceVariant = Color(0xFF1D2E4D),
    onBackground = Color(0xFFF5F7FF),
    onSurface = Color(0xFFF5F7FF),
    onSurfaceVariant = Color(0xFFB8C7E0),
    outline = Color(0xFF3D5A80),
    error = HolidayRoseRed
)

private val TazhibClassicLightColorScheme = lightColorScheme(
    primary = Color(0xFF155799),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFF3CC),
    onPrimaryContainer = Color(0xFF4A3500),
    secondary = Color(0xFFB28704),
    onSecondary = Color.White,
    tertiary = Color(0xFF00838F),
    background = Color(0xFFFAF7F0),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF1EBDC),
    onBackground = Color(0xFF101C33),
    onSurface = Color(0xFF101C33),
    onSurfaceVariant = Color(0xFF424B5E),
    outline = Color(0xFFDCD2BC),
    error = LightHolidayRed
)

private val CalligraphyArtDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFB74D),
    onPrimary = Color(0xFF261605),
    primaryContainer = Color(0xFF4A3319),
    onPrimaryContainer = Color(0xFFFFF3E0),
    secondary = Color(0xFFFFCC80),
    onSecondary = Color(0xFF1A1512),
    tertiary = Color(0xFFFFE0B2),
    background = Color(0xFF1A1512),
    surface = Color(0xFF29221D),
    surfaceVariant = Color(0xFF3B312A),
    onBackground = Color(0xFFFBE9E7),
    onSurface = Color(0xFFFBE9E7),
    onSurfaceVariant = Color(0xFFD7C6B9),
    outline = Color(0xFF6D5A4C),
    error = HolidayRoseRed
)

private val CalligraphyArtLightColorScheme = lightColorScheme(
    primary = Color(0xFF8D4E15),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE0B2),
    onPrimaryContainer = Color(0xFF4E2600),
    secondary = Color(0xFF6D4C41),
    onSecondary = Color.White,
    tertiary = Color(0xFFBF6D1A),
    background = Color(0xFFFAF4EC),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF2E8DA),
    onBackground = Color(0xFF231914),
    onSurface = Color(0xFF231914),
    onSurfaceVariant = Color(0xFF5C4B3E),
    outline = Color(0xFFDFD0BD),
    error = LightHolidayRed
)

@Composable
fun MultiCalendarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    themePattern: AppThemePattern = AppThemePattern.DEFAULT_DARK,
    content: @Composable () -> Unit
) {
    val colorScheme: ColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        themePattern == AppThemePattern.FLORAL_NATURE ->
            if (darkTheme) FloralNatureDarkColorScheme else FloralNatureLightColorScheme
        themePattern == AppThemePattern.TAZHIB_CLASSIC ->
            if (darkTheme) TazhibClassicDarkColorScheme else TazhibClassicLightColorScheme
        themePattern == AppThemePattern.CALLIGRAPHY_ART ->
            if (darkTheme) CalligraphyArtDarkColorScheme else CalligraphyArtLightColorScheme
        else ->
            if (darkTheme) DarkColorScheme else DefaultLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            @Suppress("DEPRECATION")
            window.statusBarColor = colorScheme.surface.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = colorScheme.surface.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
