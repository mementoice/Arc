package com.dinesh.arc.ui.theme

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

/** Pulse's three-step light, dark and black switch, used by the theme button on Home. */
enum class ThemeMode(val displayName: String) {
    LIGHT("Light"),
    DARK("Dark"),
    AMOLED("Black");

    val isDark: Boolean
        get() = this != LIGHT

    fun next(): ThemeMode = when (this) {
        LIGHT -> DARK
        DARK -> AMOLED
        AMOLED -> LIGHT
    }
}

/** Motion tokens from Pulse: spatial springs may overshoot slightly, effects springs never do. */
object PulseMotion {
    fun <T> spatialFast(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.9f, stiffness = 1400f)
    fun <T> spatialDefault(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.9f, stiffness = 700f)
    fun <T> spatialExpressive(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.8f, stiffness = 380f)
    fun <T> effectsFast(): FiniteAnimationSpec<T> = spring(dampingRatio = 1f, stiffness = 3800f)
    fun <T> effectsDefault(): FiniteAnimationSpec<T> = spring(dampingRatio = 1f, stiffness = 1600f)
}

/** Colour aliases the news summary screens use, always taken from the active colour scheme. */
data class PulseColors(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val border: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val divider: Color,
    val accent: Color
)

fun ColorScheme.toPulseColors() = PulseColors(
    background = background,
    surface = surfaceContainerLow,
    surfaceVariant = surfaceContainerHigh,
    border = outlineVariant,
    textPrimary = onSurface,
    textMuted = onSurfaceVariant,
    divider = outlineVariant,
    accent = primary
)

val LocalPulseColors = staticCompositionLocalOf<PulseColors> { error("Theme not applied") }

/** The font used for summary text on Home. */
val LocalContentFontFamily = staticCompositionLocalOf<FontFamily> { FontFamily.SansSerif }

/** Extra text scale for the summary text, as in Pulse. */
val LocalTextScale = staticCompositionLocalOf { 0.85f }
