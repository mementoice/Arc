package com.dinesh.arc.ui.news

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dinesh.arc.ui.theme.PhosphorIcons
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.dinesh.arc.ui.theme.LocalContentFontFamily
import com.dinesh.arc.ui.theme.LocalPulseColors
import com.dinesh.arc.ui.theme.LocalTextScale
import com.dinesh.arc.ui.theme.PulseColors

/**
 * Creates an animated light shader brush that sweeps a luminous beam
 * diagonally across skeleton elements while the API call is in flight.
 */
@Composable
fun rememberLightShaderBrush(
    colors: PulseColors,
    widthRange: Float = 1400f
): Brush {
    val transition = rememberInfiniteTransition(label = "light_shader_transition")
    val translateAnim by transition.animateFloat(
        initialValue = -600f,
        targetValue = widthRange + 600f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "light_beam_translation"
    )

    val isDark = colors.background.luminance() < 0.5f

    val baseColor = if (isDark) {
        colors.surfaceVariant.copy(alpha = 0.55f)
    } else {
        colors.surfaceVariant.copy(alpha = 0.85f)
    }

    val glowTint = if (isDark) {
        colors.accent.copy(alpha = 0.22f)
    } else {
        colors.accent.copy(alpha = 0.16f)
    }

    val beamCore = if (isDark) {
        Color.White.copy(alpha = 0.38f)
    } else {
        Color.White.copy(alpha = 0.92f)
    }

    return Brush.linearGradient(
        colors = listOf(
            baseColor,
            baseColor,
            glowTint,
            beamCore,
            glowTint,
            baseColor,
            baseColor
        ),
        start = Offset(translateAnim, translateAnim * 0.35f),
        end = Offset(translateAnim + 450f, (translateAnim + 450f) * 0.35f)
    )
}

/**
 * Animated hairline beam running at the top of the feed during loading.
 */
@Composable
fun LightShaderBeamBar(
    modifier: Modifier = Modifier
) {
    val colors = LocalPulseColors.current
    val transition = rememberInfiniteTransition(label = "beam_bar_transition")
    val offsetAnim by transition.animateFloat(
        initialValue = -300f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "beam_bar_offset"
    )

    val beamBrush = Brush.horizontalGradient(
        colors = listOf(
            Color.Transparent,
            colors.accent.copy(alpha = 0.3f),
            colors.accent,
            Color.White.copy(alpha = 0.8f),
            colors.accent,
            colors.accent.copy(alpha = 0.3f),
            Color.Transparent
        ),
        startX = offsetAnim,
        endX = offsetAnim + 400f
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
            .background(beamBrush)
    )
}

/**
 * Complete AI Synthesis Skeleton Screen that displays while calling the Scira API.
 */
@Composable
fun ShaderLoadingSkeleton(
    modifier: Modifier = Modifier
) {
    val colors = LocalPulseColors.current
    val contentFont = LocalContentFontFamily.current
    val textScale = LocalTextScale.current
    val shaderBrush = rememberLightShaderBrush(colors = colors)

    val transition = rememberInfiniteTransition(label = "pulse_dot_transition")
    val dotAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp)
    ) {
        // --- Top Status Indicator with Pulsing Luminous Aura ---
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 16.dp, top = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colors.accent.copy(alpha = dotAlpha))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Synthesizing latest intelligence...",
                fontSize = (13 * textScale).sp,
                color = colors.textMuted,
                fontFamily = contentFont
            )
        }

        // --- Card 1 Skeleton: Main Breaking News Section ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            border = BorderStroke(1.dp, colors.border)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                // Section Title Skeleton
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .height((20 * textScale).dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(shaderBrush)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Paragraph 1 Skeleton Lines
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((13 * textScale).dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(shaderBrush)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.94f)
                        .height((13 * textScale).dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(shaderBrush)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .height((13 * textScale).dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(shaderBrush)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.58f)
                        .height((13 * textScale).dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(shaderBrush)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Paragraph 2 Skeleton Lines
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((13 * textScale).dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(shaderBrush)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.91f)
                        .height((13 * textScale).dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(shaderBrush)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .height((13 * textScale).dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(shaderBrush)
                )
            }
        }

        // --- Card 2 Skeleton: Key Stories with Bullets ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            border = BorderStroke(1.dp, colors.border)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                // Section Title Skeleton
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.52f)
                        .height((18 * textScale).dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(shaderBrush)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Bullet Item 1 Skeleton
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp, end = 10.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(colors.accent.copy(alpha = dotAlpha))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.96f)
                                .height((13 * textScale).dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(shaderBrush)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.78f)
                                .height((13 * textScale).dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(shaderBrush)
                        )
                    }
                }

                // Bullet Item 2 Skeleton
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp, end = 10.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(colors.accent.copy(alpha = dotAlpha))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .height((13 * textScale).dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(shaderBrush)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.65f)
                                .height((13 * textScale).dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(shaderBrush)
                        )
                    }
                }
            }
        }

        // --- Card 3 Skeleton: Sources Pill Chips ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            border = BorderStroke(1.dp, colors.border)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(PhosphorIcons.ExternalLink),
                        contentDescription = null,
                        tint = colors.textMuted.copy(alpha = 0.5f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .width(130.dp)
                            .height(13.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(shaderBrush)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .width(76.dp)
                            .height(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(shaderBrush)
                    )
                    Box(
                        modifier = Modifier
                            .width(84.dp)
                            .height(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(shaderBrush)
                    )
                    Box(
                        modifier = Modifier
                            .width(92.dp)
                            .height(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(shaderBrush)
                    )
                }
            }
        }
    }
}
