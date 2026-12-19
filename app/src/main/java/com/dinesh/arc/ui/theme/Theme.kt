package com.dinesh.arc.ui.theme

import com.dinesh.arc.data.model.AppAccent
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.core.view.WindowCompat
import com.dinesh.arc.data.model.AppColorStyle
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
    onError = Color.White,
    surfaceBright = ArcLightSurface,
    surfaceDim = ArcLightSurfaceHigh,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = ArcLightSurface,
    surfaceContainer = ArcLightSurfaceVariant,
    surfaceContainerHigh = ArcLightSurfaceHigh,
    surfaceContainerHighest = Color(0xFFDEDEDE)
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
    onError = Color.White,
    surfaceBright = ArcSepiaSurface,
    surfaceDim = ArcSepiaSurfaceHigh,
    surfaceContainerLowest = ArcSepiaSurface,
    surfaceContainerLow = ArcSepiaSurface,
    surfaceContainer = ArcSepiaSurfaceVariant,
    surfaceContainerHigh = ArcSepiaSurfaceHigh,
    surfaceContainerHighest = Color(0xFFE2D3B8)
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
    onError = Color(0xFF690005),
    surfaceBright = ArcDarkSurfaceHigh,
    surfaceDim = ArcDarkBackground,
    surfaceContainerLowest = Color(0xFF0E0E0E),
    surfaceContainerLow = ArcDarkSurface,
    surfaceContainer = ArcDarkSurfaceVariant,
    surfaceContainerHigh = ArcDarkSurfaceHigh,
    surfaceContainerHighest = Color(0xFF353538)
)

/** Arc's dark palette on a true black canvas, for Black mode. Outlines stay so cards keep an edge. */
private val BlackColorScheme = DarkColorScheme.toAmoled()

@Composable
fun MyApplicationTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    colorStyle: AppColorStyle = AppColorStyle.NEUTRAL,
    accent: AppAccent = AppAccent.RED,
    appFontFamily: FontFamily = FontFamily.SansSerif,
    content: @Composable () -> Unit,
) {
    val systemIsDark = isSystemInDarkTheme()
    val context = LocalContext.current

    // Light, dark or black, as Pulse's palette builder understands it. Sepia keeps its own paper colours.
    val paletteMode = when (themeMode) {
        AppThemeMode.LIGHT, AppThemeMode.SEPIA -> ThemeMode.LIGHT
        AppThemeMode.DARK -> ThemeMode.DARK
        AppThemeMode.BLACK -> ThemeMode.AMOLED
        AppThemeMode.SYSTEM -> if (systemIsDark) ThemeMode.DARK else ThemeMode.LIGHT
    }
    val isDark = paletteMode.isDark

    val colorScheme = remember(themeMode, colorStyle, accent, paletteMode, context) {
        val dynamic = colorStyle == AppColorStyle.DYNAMIC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        val base = when {
            dynamic -> when (paletteMode) {
                ThemeMode.LIGHT -> dynamicLightColorScheme(context)
                ThemeMode.DARK -> dynamicDarkColorScheme(context)
                ThemeMode.AMOLED -> dynamicDarkColorScheme(context).toAmoled()
            }
            themeMode == AppThemeMode.SEPIA -> SepiaColorScheme
            else -> when (paletteMode) {
                ThemeMode.LIGHT -> LightColorScheme
                ThemeMode.DARK -> DarkColorScheme
                ThemeMode.AMOLED -> BlackColorScheme
            }
        }
        when {
            dynamic -> base
            themeMode == AppThemeMode.SEPIA -> base.neutralized()
            accent == AppAccent.NONE -> base.neutralized()
            else -> base.neutralized().withAccent(accent, paletteMode.isDark)
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            try {
                val window = (view.context as? Activity)?.window
                if (window != null) {
                    val insetsController = WindowCompat.getInsetsController(window, view)
                    insetsController.isAppearanceLightStatusBars = !isDark
                    insetsController.isAppearanceLightNavigationBars = !isDark
                }
            } catch (_: Exception) {
            }
        }
    }

    val dynamicTypography = getAppTypography(appFontFamily)
    val pulseColors = remember(colorScheme) { colorScheme.toPulseColors() }

    CompositionLocalProvider(
        LocalPulseColors provides pulseColors,
        LocalContentFontFamily provides appFontFamily
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = dynamicTypography,
            shapes = SharpShapes,
            content = content
        )
    }
}

/** Sharp corners for every Material component; round shapes are kept only as small accents. */
private val SharpShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp)
)

/** Takes the colour out of everything but the main accent, so the pop colour stays rare. */
private fun ColorScheme.neutralized(): ColorScheme = copy(
    primaryContainer = surfaceContainerHigh,
    onPrimaryContainer = onSurface,
    secondary = onSurfaceVariant,
    onSecondary = surface,
    secondaryContainer = surfaceContainerHigh,
    onSecondaryContainer = onSurface,
    tertiary = onSurfaceVariant,
    onTertiary = surface,
    tertiaryContainer = surfaceContainerHigh,
    onTertiaryContainer = onSurface
)

/** Puts the chosen pop colour on the neutral palette, for buttons, links and selection outlines. */
private fun ColorScheme.withAccent(accent: AppAccent, dark: Boolean): ColorScheme {
    val main = Color(if (dark) accent.dark else accent.light)
    val on = Color(if (dark) accent.onDark else accent.onLight)
    return copy(
        primary = main,
        onPrimary = on,
        inversePrimary = main,
        surfaceTint = main
    )
}
