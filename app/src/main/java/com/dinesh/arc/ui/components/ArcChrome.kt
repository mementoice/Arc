package com.dinesh.arc.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/** Room the floating navigation pill takes above the system navigation bar. */
val ArcNavBarSpace: Dp = 96.dp

/** List padding for a tab: the bars' space above and below, plus side margins. */
@Composable
@ReadOnlyComposable
fun arcListPadding(
    inner: PaddingValues,
    horizontal: Dp = 20.dp,
    top: Dp = 4.dp,
    bottom: Dp = 12.dp
): PaddingValues = PaddingValues(
    start = horizontal,
    end = horizontal,
    top = inner.calculateTopPadding() + top,
    bottom = inner.calculateBottomPadding() + ArcNavBarSpace + bottom
)

/** How strongly the theme colour shows through the header's wash. */
private const val HeaderAccentTint = 0.08f

/**
 * Blur behind a top bar: strongest at the very top, fading out towards its bottom edge. With an
 * [accent], the wash carries a faint cast of the theme colour (8% of it laid over the page
 * colour), so the header reads as part of the theme in light and dark alike.
 */
fun Modifier.arcTopBlur(state: HazeState?, background: Color, accent: Color = Color.Unspecified): Modifier =
    if (state == null) this else hazeEffect(state) {
        val wash = if (accent.isSpecified) accent.copy(alpha = HeaderAccentTint).compositeOver(background) else background
        blurRadius = 16.dp
        noiseFactor = 0f
        backgroundColor = background
        tints = listOf(
            HazeTint(
                Brush.verticalGradient(
                    listOf(wash.copy(alpha = 0.82f), wash.copy(alpha = 0.55f), wash.copy(alpha = 0f))
                )
            )
        )
        progressive = HazeProgressive.verticalGradient(startIntensity = 1f, endIntensity = 0f)
    }

/** Blur behind the navigation area: clear at the top, gently blurred towards the screen edge. */
fun Modifier.arcBottomBlur(state: HazeState?, background: Color): Modifier =
    if (state == null) this else hazeEffect(state) {
        blurRadius = 16.dp
        noiseFactor = 0f
        backgroundColor = background
        tints = listOf(
            HazeTint(
                Brush.verticalGradient(
                    listOf(background.copy(alpha = 0f), background.copy(alpha = 0.5f), background.copy(alpha = 0.8f))
                )
            )
        )
        progressive = HazeProgressive.verticalGradient(startIntensity = 0f, endIntensity = 1f)
    }

/**
 * Frosted pill used by the navigation bar and the reader's icon bar: the same tint as the
 * header blur, blurred a little more, with no shadow.
 */
fun Modifier.arcGlass(state: HazeState?, background: Color): Modifier =
    if (state == null) this else hazeEffect(state) {
        blurRadius = 28.dp
        noiseFactor = 0f
        backgroundColor = background
        tints = listOf(HazeTint(background.copy(alpha = 0.7f)))
    }
