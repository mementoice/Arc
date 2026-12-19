package com.dinesh.arc.ui.news.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.dinesh.arc.ui.theme.PhosphorIcons
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.dinesh.arc.ui.theme.PulseMotion
import com.dinesh.arc.ui.theme.ThemeMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Material 3 Expressive organic scalloped/flower shape.
 */
class ScallopedShape(
    private val lobes: Int = 8,
    private val amplitudeRatio: Float = 0.085f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseRadius = minOf(cx, cy) * (1f - amplitudeRatio)
        val amp = minOf(cx, cy) * amplitudeRatio
        val steps = 96
        val path = Path()
        for (i in 0..steps) {
            val angle = (2.0 * PI * i) / steps
            val r = baseRadius + amp * cos(lobes * angle).toFloat()
            val x = cx + r * cos(angle).toFloat()
            val y = cy + r * sin(angle).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

val ExpressiveScallopShape: Shape = ScallopedShape(lobes = 8, amplitudeRatio = 0.09f)

@Composable
fun WavyExpressiveDivider(
    color: Color = MaterialTheme.colorScheme.outlineVariant,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
    ) {
        val waveLength = 28.dp.toPx()
        val amplitude = 2.6.dp.toPx()
        val centerY = size.height / 2f
        val path = Path().apply {
            moveTo(0f, centerY)
            var x = 0f
            while (x < size.width) {
                val nextX = (x + waveLength).coerceAtMost(size.width)
                val midX = (x + nextX) / 2f
                quadraticTo(
                    x + (midX - x) * 0.5f,
                    centerY - amplitude,
                    midX,
                    centerY
                )
                quadraticTo(
                    midX + (nextX - midX) * 0.5f,
                    centerY + amplitude,
                    nextX,
                    centerY
                )
                x = nextX
            }
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

/** Shared screen header. The container color eases to a tonal surface once content scrolls under it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PulseTopBar(
    title: String,
    scrollBehavior: TopAppBarScrollBehavior,
    actions: @Composable () -> Unit
) {
    TopAppBar(
        title = { Text(title, style = MaterialTheme.typography.displaySmall) },
        actions = {
            actions()
            Spacer(modifier = Modifier.size(8.dp))
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        scrollBehavior = scrollBehavior
    )
}

@Composable
fun ExpressiveThemeToggleButton(
    themeMode: ThemeMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilledTonalIconButton(onClick = onClick, modifier = modifier) {
        AnimatedContent(
            targetState = themeMode,
            transitionSpec = {
                (fadeIn(PulseMotion.effectsDefault()) +
                    scaleIn(PulseMotion.spatialExpressive(), initialScale = 0.6f)) togetherWith
                    (fadeOut(PulseMotion.effectsFast()) +
                        scaleOut(PulseMotion.effectsFast(), targetScale = 0.6f))
            },
            label = "theme_toggle_icon"
        ) { mode ->
            Icon(
                imageVector = when (mode) {
                    ThemeMode.LIGHT -> ImageVector.vectorResource(PhosphorIcons.Sun)
                    ThemeMode.DARK -> ImageVector.vectorResource(PhosphorIcons.Moon)
                    ThemeMode.AMOLED -> ImageVector.vectorResource(PhosphorIcons.Eclipse)
                },
                contentDescription = "Current theme: ${mode.displayName}. Tap to change.",
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun ExpressiveRefreshButton(
    isBusy: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "Refresh"
) {
    FilledTonalIconButton(onClick = onClick, enabled = !isBusy, modifier = modifier) {
        if (isBusy) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                strokeCap = StrokeCap.Round
            )
        } else {
            Icon(
                imageVector = ImageVector.vectorResource(PhosphorIcons.RefreshCw),
                contentDescription = contentDescription,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun PulseExpressiveLoading(
    message: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scallop_loading")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scallop_rot"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scallop_pulse"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(76.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .graphicsLayer {
                        rotationZ = rotation
                        scaleX = pulse
                        scaleY = pulse
                    }
                    .clip(ExpressiveScallopShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
            )
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.16f),
                strokeWidth = 3.dp,
                strokeCap = StrokeCap.Round
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ExpressivePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(onClick = onClick, modifier = modifier.height(48.dp)) {
        Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun ExpressiveTonalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilledTonalButton(onClick = onClick, modifier = modifier.height(48.dp)) {
        Text(text, maxLines = 1)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> ExpressiveSegmentedRow(
    items: List<T>,
    selectedItem: T,
    onItemSelected: (T) -> Unit,
    labelProvider: (T) -> String,
    modifier: Modifier = Modifier
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        items.forEachIndexed { index, item ->
            SegmentedButton(
                selected = item == selectedItem,
                onClick = { onItemSelected(item) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = items.size),
                icon = {},
                label = { Text(labelProvider(item), maxLines = 1, overflow = TextOverflow.Ellipsis) }
            )
        }
    }
}
