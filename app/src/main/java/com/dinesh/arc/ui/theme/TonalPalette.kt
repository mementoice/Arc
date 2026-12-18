package com.dinesh.arc.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * A Material 3 style tonal palette: fixed hue and chroma, with "tone" equal to CIELAB lightness.
 * Chroma is reduced as needed to stay inside the sRGB gamut.
 */
private class TonalPalette(private val hue: Double, private val chroma: Double) {
    fun tone(t: Int): Color {
        var low = 0.0
        var high = chroma
        var best = lchToSrgb(t.toDouble(), 0.0, hue)!!
        repeat(12) {
            val mid = (low + high) / 2
            val candidate = lchToSrgb(t.toDouble(), mid, hue)
            if (candidate != null) {
                best = candidate
                low = mid
            } else {
                high = mid
            }
        }
        return best
    }
}

private fun lchToSrgb(l: Double, c: Double, h: Double): Color? {
    val rad = Math.toRadians(h)
    val fy = (l + 16) / 116
    val fx = fy + c * cos(rad) / 500
    val fz = fy - c * sin(rad) / 200
    fun inv(f: Double) = if (f * f * f > 0.008856) f * f * f else (f - 16.0 / 116) / 7.787
    val x = 0.95047 * inv(fx)
    val y = inv(fy)
    val z = 1.08883 * inv(fz)
    fun gamma(v: Double) = if (v <= 0.0031308) 12.92 * v else 1.055 * v.pow(1 / 2.4) - 0.055
    val rgb = doubleArrayOf(
        3.2406 * x - 1.5372 * y - 0.4986 * z,
        -0.9689 * x + 1.8758 * y + 0.0415 * z,
        0.0557 * x - 0.2040 * y + 1.0570 * z
    )
    if (rgb.any { it < -0.002 || it > 1.002 }) return null
    val (r, g, b) = rgb.map { gamma(it.coerceIn(0.0, 1.0)).toFloat().coerceIn(0f, 1f) }
    return Color(r, g, b)
}

/**
 * Builds a complete color scheme (every surface and accent role) from one hue.
 * [hue] == null gives the monochrome "Neutral" style.
 */
fun pulseColorScheme(hue: Double?, themeMode: ThemeMode): ColorScheme {
    val h = hue ?: 0.0
    val mono = hue == null
    val p = TonalPalette(h, if (mono) 0.0 else 48.0)
    val s = TonalPalette(h, if (mono) 0.0 else 18.0)
    val t = TonalPalette(h + 60, if (mono) 0.0 else 28.0)
    val n = TonalPalette(h, if (mono) 0.0 else 3.0)
    val nv = TonalPalette(h, if (mono) 0.0 else 8.0)
    val e = TonalPalette(35.0, 75.0)

    if (themeMode == ThemeMode.LIGHT) {
        return lightColorScheme(
            primary = p.tone(if (mono) 10 else 40), onPrimary = p.tone(100),
            primaryContainer = p.tone(90), onPrimaryContainer = p.tone(10),
            inversePrimary = p.tone(80),
            secondary = s.tone(40), onSecondary = s.tone(100),
            secondaryContainer = s.tone(90), onSecondaryContainer = s.tone(10),
            tertiary = t.tone(40), onTertiary = t.tone(100),
            tertiaryContainer = t.tone(90), onTertiaryContainer = t.tone(10),
            background = n.tone(98), onBackground = n.tone(10),
            surface = n.tone(98), onSurface = n.tone(10),
            surfaceVariant = nv.tone(90), onSurfaceVariant = nv.tone(30),
            surfaceTint = p.tone(40),
            inverseSurface = n.tone(20), inverseOnSurface = n.tone(95),
            error = e.tone(40), onError = e.tone(100),
            errorContainer = e.tone(90), onErrorContainer = e.tone(10),
            outline = nv.tone(50), outlineVariant = nv.tone(80),
            surfaceBright = n.tone(98), surfaceDim = n.tone(87),
            surfaceContainerLowest = n.tone(100), surfaceContainerLow = n.tone(96),
            surfaceContainer = n.tone(94), surfaceContainerHigh = n.tone(92),
            surfaceContainerHighest = n.tone(90)
        )
    }

    val dark = darkColorScheme(
        primary = p.tone(if (mono) 92 else 80), onPrimary = p.tone(if (mono) 10 else 20),
        primaryContainer = p.tone(30), onPrimaryContainer = p.tone(90),
        inversePrimary = p.tone(40),
        secondary = s.tone(80), onSecondary = s.tone(20),
        secondaryContainer = s.tone(30), onSecondaryContainer = s.tone(90),
        tertiary = t.tone(80), onTertiary = t.tone(20),
        tertiaryContainer = t.tone(30), onTertiaryContainer = t.tone(90),
        background = n.tone(6), onBackground = n.tone(90),
        surface = n.tone(6), onSurface = n.tone(90),
        surfaceVariant = nv.tone(30), onSurfaceVariant = nv.tone(80),
        surfaceTint = p.tone(80),
        inverseSurface = n.tone(90), inverseOnSurface = n.tone(20),
        error = e.tone(80), onError = e.tone(20),
        errorContainer = e.tone(30), onErrorContainer = e.tone(90),
        outline = nv.tone(60), outlineVariant = nv.tone(30),
        surfaceBright = n.tone(24), surfaceDim = n.tone(6),
        surfaceContainerLowest = n.tone(4), surfaceContainerLow = n.tone(10),
        surfaceContainer = n.tone(12), surfaceContainerHigh = n.tone(17),
        surfaceContainerHighest = n.tone(22)
    )
    return if (themeMode == ThemeMode.AMOLED) dark.toAmoled() else dark
}

/** True black canvas; containers step up gently so cards stay distinguishable. */
fun ColorScheme.toAmoled(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0E0E10),
    surfaceContainer = Color(0xFF141416),
    surfaceContainerHigh = Color(0xFF1C1C1F),
    surfaceContainerHighest = Color(0xFF252528)
)
