package com.dinesh.arc.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.core.view.WindowCompat
import com.dinesh.arc.data.model.AppThemeMode

private val LightColorScheme = lightColorScheme(
    primary = ArcLightInk,
    onPrimary = ArcLightSurface,
    primaryContainer = ArcLightInk,
    onPrimaryContainer = ArcLightSurface,
    secondary = ArcLightBlueAccent,
    onSecondary = Color.White,
    secondaryContainer = ArcLightBlueAccent,
    onSecondaryContainer = Color.White,
    background = ArcLightBackground,
    onBackground = ArcLightInk,
    surface = ArcLightSurface,
    onSurface = ArcLightInk,
    surfaceVariant = ArcLightSurfaceVariant,
    onSurfaceVariant = ArcLightBodyMuted,
    outline = ArcLightHairline,
    outlineVariant = ArcLightSurfaceHigh,
    error = Color(0xFFBA1A1A),
    onError = Color.White
)

private val SepiaColorScheme = lightColorScheme(
    primary = ArcSepiaInk,
    onPrimary = ArcSepiaSurface,
    primaryContainer = ArcSepiaInk,
    onPrimaryContainer = ArcSepiaSurface,
    secondary = ArcSepiaAccent,
    onSecondary = Color.White,
    secondaryContainer = ArcSepiaSurfaceHigh,
    onSecondaryContainer = ArcSepiaInk,
    background = ArcSepiaBackground,
    onBackground = ArcSepiaInk,
    surface = ArcSepiaSurface,
    onSurface = ArcSepiaInk,
    surfaceVariant = ArcSepiaSurfaceVariant,
    onSurfaceVariant = ArcSepiaBodyMuted,
    outline = ArcSepiaHairline,
    outlineVariant = ArcSepiaSurfaceHigh,
    error = Color(0xFFBA1A1A),
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = ArcDarkInk,
    onPrimary = ArcDarkBackground,
    primaryContainer = ArcDarkSurfaceHigh,
    onPrimaryContainer = ArcDarkInk,
    secondary = ArcDarkBlueAccent,
    onSecondary = ArcDarkBackground,
    secondaryContainer = ArcDarkBlueAccent,
    onSecondaryContainer = ArcDarkBackground,
    background = ArcDarkBackground,
    onBackground = ArcDarkInk,
    surface = ArcDarkSurface,
    onSurface = ArcDarkInk,
    surfaceVariant = ArcDarkSurfaceVariant,
    onSurfaceVariant = ArcDarkBodyMuted,
    outline = ArcDarkHairline,
    outlineVariant = ArcDarkSurfaceHigh,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun MyApplicationTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    appFontFamily: FontFamily = FontFamily.SansSerif,
    content: @Composable () -> Unit,
) {
    val systemIsDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SEPIA -> false
        AppThemeMode.SYSTEM -> systemIsDark
    }

    val colorScheme = when (themeMode) {
        AppThemeMode.LIGHT -> LightColorScheme
        AppThemeMode.DARK -> DarkColorScheme
        AppThemeMode.SEPIA -> SepiaColorScheme
        AppThemeMode.SYSTEM -> if (systemIsDark) DarkColorScheme else LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            try {
                val window = (view.context as? Activity)?.window
                if (window != null) {
                    val insetsController = WindowCompat.getInsetsController(window, view)
                    // When in light or sepia theme: isAppearanceLightStatusBars = true gives dark status bar icons
                    // When in dark theme: isAppearanceLightStatusBars = false gives white status bar icons
                    insetsController.isAppearanceLightStatusBars = !isDark
                    insetsController.isAppearanceLightNavigationBars = !isDark
                }
            } catch (_: Exception) {
            }
        }
    }

    val dynamicTypography = getAppTypography(appFontFamily)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = dynamicTypography,
        content = content
    )
}
