package com.dinesh.arc.ui.news.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lucide Icons implementation for Jetpack Compose.
 * All icons follow Lucide's 24x24 viewBox, stroke-width 2, round cap & join specifications.
 */
object LucideIcons {

    val Home: ImageVector
        get() = ImageVector.Builder(
            name = "LucideHome",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 9f)
                lineTo(12f, 2f)
                lineTo(21f, 9f)
                verticalLineTo(20f)
                curveTo(21f, 20.53f, 20.789f, 21.039f, 20.414f, 21.414f)
                curveTo(20.039f, 21.789f, 19.53f, 22f, 19f, 22f)
                horizontalLineTo(5f)
                curveTo(4.47f, 22f, 3.961f, 21.789f, 3.586f, 21.414f)
                curveTo(3.211f, 21.039f, 3f, 20.53f, 3f, 20f)
                close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 22f)
                verticalLineTo(12f)
                horizontalLineTo(15f)
                verticalLineTo(22f)
            }
        }.build()

    /** Filled variant — used when the Home tab is active */
    val HomeFilled: ImageVector
        get() = ImageVector.Builder(
            name = "LucideHomeFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.White),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathFillType = PathFillType.EvenOdd
            ) {
                // Exact same outer house coordinates as LucideHome
                moveTo(3f, 9f)
                lineTo(12f, 2f)
                lineTo(21f, 9f)
                verticalLineTo(20f)
                curveTo(21f, 20.53f, 20.789f, 21.039f, 20.414f, 21.414f)
                curveTo(20.039f, 21.789f, 19.53f, 22f, 19f, 22f)
                horizontalLineTo(5f)
                curveTo(4.47f, 22f, 3.961f, 21.789f, 3.586f, 21.414f)
                curveTo(3.211f, 21.039f, 3f, 20.53f, 3f, 20f)
                close()

                // Door cutout matching LucideHome door position
                moveTo(9f, 22f)
                verticalLineTo(12f)
                horizontalLineTo(15f)
                verticalLineTo(22f)
                close()
            }
        }.build()


    val Settings: ImageVector
        get() = ImageVector.Builder(
            name = "LucideSettings",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.22f, 2f)
                horizontalLineTo(11.78f)
                curveTo(11.25f, 2f, 10.79f, 2.36f, 10.68f, 2.87f)
                lineTo(10.45f, 3.89f)
                curveTo(10.19f, 5.04f, 8.87f, 5.58f, 7.89f, 4.96f)
                lineTo(7.01f, 4.4f)
                curveTo(6.55f, 4.11f, 5.95f, 4.22f, 5.62f, 4.65f)
                lineTo(4.65f, 5.62f)
                curveTo(4.22f, 5.95f, 4.11f, 6.55f, 4.4f, 7.01f)
                lineTo(4.96f, 7.89f)
                curveTo(5.58f, 8.87f, 5.04f, 10.19f, 3.89f, 10.45f)
                lineTo(2.87f, 10.68f)
                curveTo(2.36f, 10.79f, 2f, 11.25f, 2f, 11.78f)
                verticalLineTo(12.22f)
                curveTo(2f, 12.75f, 2.36f, 13.21f, 2.87f, 13.32f)
                lineTo(3.89f, 13.55f)
                curveTo(5.04f, 13.81f, 5.58f, 15.13f, 4.96f, 16.11f)
                lineTo(4.4f, 16.99f)
                curveTo(4.11f, 17.45f, 4.22f, 18.05f, 4.65f, 18.38f)
                lineTo(5.62f, 19.35f)
                curveTo(5.95f, 19.78f, 6.55f, 19.89f, 7.01f, 19.6f)
                lineTo(7.89f, 19.04f)
                curveTo(8.87f, 18.42f, 10.19f, 18.96f, 10.45f, 20.11f)
                lineTo(10.68f, 21.13f)
                curveTo(10.79f, 21.64f, 11.25f, 22f, 11.78f, 22f)
                horizontalLineTo(12.22f)
                curveTo(12.75f, 22f, 13.21f, 21.64f, 13.32f, 21.13f)
                lineTo(13.55f, 20.11f)
                curveTo(13.81f, 18.96f, 15.13f, 18.42f, 16.11f, 19.04f)
                lineTo(16.99f, 19.6f)
                curveTo(17.45f, 19.89f, 18.05f, 19.78f, 18.38f, 19.35f)
                lineTo(19.35f, 18.38f)
                curveTo(19.78f, 18.05f, 19.89f, 17.45f, 19.6f, 16.99f)
                lineTo(19.04f, 16.11f)
                curveTo(18.42f, 15.13f, 18.96f, 13.81f, 20.11f, 13.55f)
                lineTo(21.13f, 13.32f)
                curveTo(21.64f, 13.21f, 22f, 12.75f, 22f, 12.22f)
                verticalLineTo(11.78f)
                curveTo(22f, 11.25f, 21.64f, 10.79f, 21.13f, 10.68f)
                lineTo(20.11f, 10.45f)
                curveTo(18.96f, 10.19f, 18.42f, 8.87f, 19.04f, 7.89f)
                lineTo(19.6f, 7.01f)
                curveTo(19.89f, 6.55f, 19.78f, 5.95f, 19.35f, 5.62f)
                lineTo(18.38f, 4.65f)
                curveTo(18.05f, 4.22f, 17.45f, 4.11f, 16.99f, 4.4f)
                lineTo(16.11f, 4.96f)
                curveTo(15.13f, 5.58f, 13.81f, 5.04f, 13.55f, 3.89f)
                lineTo(13.32f, 2.87f)
                curveTo(13.21f, 2.36f, 12.75f, 2f, 12.22f, 2f)
                close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 15f)
                curveTo(13.657f, 15f, 15f, 13.657f, 15f, 12f)
                curveTo(15f, 10.343f, 13.657f, 9f, 12f, 9f)
                curveTo(10.343f, 9f, 9f, 10.343f, 9f, 12f)
                curveTo(9f, 13.657f, 10.343f, 15f, 12f, 15f)
                close()
            }
        }.build()

    /** Filled variant — used when the Settings tab is active */
    val SettingsFilled: ImageVector
        get() = ImageVector.Builder(
            name = "LucideSettingsFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Gear outer shape + center circle cutout via EvenOdd with matching stroke
            path(
                fill = SolidColor(Color.White),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathFillType = PathFillType.EvenOdd
            ) {
                // Outer gear shape
                moveTo(12.22f, 2f)
                horizontalLineTo(11.78f)
                curveTo(11.25f, 2f, 10.79f, 2.36f, 10.68f, 2.87f)
                lineTo(10.45f, 3.89f)
                curveTo(10.19f, 5.04f, 8.87f, 5.58f, 7.89f, 4.96f)
                lineTo(7.01f, 4.4f)
                curveTo(6.55f, 4.11f, 5.95f, 4.22f, 5.62f, 4.65f)
                lineTo(4.65f, 5.62f)
                curveTo(4.22f, 5.95f, 4.11f, 6.55f, 4.4f, 7.01f)
                lineTo(4.96f, 7.89f)
                curveTo(5.58f, 8.87f, 5.04f, 10.19f, 3.89f, 10.45f)
                lineTo(2.87f, 10.68f)
                curveTo(2.36f, 10.79f, 2f, 11.25f, 2f, 11.78f)
                verticalLineTo(12.22f)
                curveTo(2f, 12.75f, 2.36f, 13.21f, 2.87f, 13.32f)
                lineTo(3.89f, 13.55f)
                curveTo(5.04f, 13.81f, 5.58f, 15.13f, 4.96f, 16.11f)
                lineTo(4.4f, 16.99f)
                curveTo(4.11f, 17.45f, 4.22f, 18.05f, 4.65f, 18.38f)
                lineTo(5.62f, 19.35f)
                curveTo(5.95f, 19.78f, 6.55f, 19.89f, 7.01f, 19.6f)
                lineTo(7.89f, 19.04f)
                curveTo(8.87f, 18.42f, 10.19f, 18.96f, 10.45f, 20.11f)
                lineTo(10.68f, 21.13f)
                curveTo(10.79f, 21.64f, 11.25f, 22f, 11.78f, 22f)
                horizontalLineTo(12.22f)
                curveTo(12.75f, 22f, 13.21f, 21.64f, 13.32f, 21.13f)
                lineTo(13.55f, 20.11f)
                curveTo(13.81f, 18.96f, 15.13f, 18.42f, 16.11f, 19.04f)
                lineTo(16.99f, 19.6f)
                curveTo(17.45f, 19.89f, 18.05f, 19.78f, 18.38f, 19.35f)
                lineTo(19.35f, 18.38f)
                curveTo(19.78f, 18.05f, 19.89f, 17.45f, 19.6f, 16.99f)
                lineTo(19.04f, 16.11f)
                curveTo(18.42f, 15.13f, 18.96f, 13.81f, 20.11f, 13.55f)
                lineTo(21.13f, 13.32f)
                curveTo(21.64f, 13.21f, 22f, 12.75f, 22f, 12.22f)
                verticalLineTo(11.78f)
                curveTo(22f, 11.25f, 21.64f, 10.79f, 21.13f, 10.68f)
                lineTo(20.11f, 10.45f)
                curveTo(18.96f, 10.19f, 18.42f, 8.87f, 19.04f, 7.89f)
                lineTo(19.6f, 7.01f)
                curveTo(19.89f, 6.55f, 19.78f, 5.95f, 19.35f, 5.62f)
                lineTo(18.38f, 4.65f)
                curveTo(18.05f, 4.22f, 17.45f, 4.11f, 16.99f, 4.4f)
                lineTo(16.11f, 4.96f)
                curveTo(15.13f, 5.58f, 13.81f, 5.04f, 13.55f, 3.89f)
                lineTo(13.32f, 2.87f)
                curveTo(13.21f, 2.36f, 12.75f, 2f, 12.22f, 2f)
                close()
                // Center circle cutout (radius 4.25) — EvenOdd makes this transparent
                moveTo(12f, 7.75f)
                curveTo(9.653f, 7.75f, 7.75f, 9.653f, 7.75f, 12f)
                curveTo(7.75f, 14.347f, 9.653f, 16.25f, 12f, 16.25f)
                curveTo(14.347f, 16.25f, 16.25f, 14.347f, 16.25f, 12f)
                curveTo(16.25f, 9.653f, 14.347f, 7.75f, 12f, 7.75f)
                close()
            }
        }.build()

    val Activity: ImageVector
        get() = ImageVector.Builder(
            name = "LucideActivity",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(22f, 12f)
                lineTo(18f, 12f)
                lineTo(15f, 21f)
                lineTo(9f, 3f)
                lineTo(6f, 12f)
                lineTo(2f, 12f)
            }
        }.build()

    val RefreshCw: ImageVector
        get() = ImageVector.Builder(
            name = "LucideRefreshCw",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 12f)
                curveTo(3f, 7.03f, 7.03f, 3f, 12f, 3f)
                curveTo(14.65f, 3f, 17.03f, 4.15f, 18.74f, 5.96f)
                lineTo(21f, 8f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(21f, 3f)
                verticalLineTo(8f)
                horizontalLineTo(16f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(21f, 12f)
                curveTo(21f, 16.97f, 16.97f, 21f, 12f, 21f)
                curveTo(9.35f, 21f, 6.97f, 19.85f, 5.26f, 18.04f)
                lineTo(3f, 16f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 21f)
                verticalLineTo(16f)
                horizontalLineTo(8f)
            }
        }.build()

    val Clock: ImageVector
        get() = ImageVector.Builder(
            name = "LucideClock",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 22f)
                curveTo(17.523f, 22f, 22f, 17.523f, 22f, 12f)
                curveTo(22f, 6.477f, 17.523f, 2f, 12f, 2f)
                curveTo(6.477f, 2f, 2f, 6.477f, 2f, 12f)
                curveTo(2f, 17.523f, 6.477f, 22f, 12f, 22f)
                close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 6f)
                verticalLineTo(12f)
                lineTo(16f, 14f)
            }
        }.build()

    val Key: ImageVector
        get() = ImageVector.Builder(
            name = "LucideKey",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(2.586f, 17.414f)
                curveTo(1.78f, 16.608f, 1.334f, 15.526f, 1.334f, 14.394f)
                curveTo(1.334f, 13.262f, 1.78f, 12.18f, 2.586f, 11.374f)
                curveTo(4.249f, 9.711f, 6.941f, 9.711f, 8.604f, 11.374f)
                lineTo(15.5f, 18.27f)
                lineTo(19f, 18.27f)
                lineTo(19f, 21.77f)
                lineTo(22f, 21.77f)
                lineTo(22f, 24f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(21f, 2f)
                lineTo(12.5f, 10.5f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15.5f, 7.5f)
                lineTo(18.5f, 4.5f)
            }
        }.build()

    val MessageSquare: ImageVector
        get() = ImageVector.Builder(
            name = "LucideMessageSquare",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(21f, 15f)
                curveTo(21f, 15.53f, 20.789f, 16.039f, 20.414f, 16.414f)
                curveTo(20.039f, 16.789f, 19.53f, 17f, 19f, 17f)
                horizontalLineTo(7f)
                lineTo(3f, 21f)
                verticalLineTo(5f)
                curveTo(3f, 4.47f, 3.211f, 3.961f, 3.586f, 3.586f)
                curveTo(3.961f, 3.211f, 4.47f, 3f, 5f, 3f)
                horizontalLineTo(19f)
                curveTo(19.53f, 3f, 20.039f, 3.211f, 20.414f, 3.586f)
                curveTo(20.789f, 3.961f, 21f, 4.47f, 21f, 5f)
                verticalLineTo(15f)
                close()
            }
        }.build()

    val Type: ImageVector
        get() = ImageVector.Builder(
            name = "LucideType",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 7f)
                verticalLineTo(4f)
                horizontalLineTo(20f)
                verticalLineTo(7f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 20f)
                horizontalLineTo(15f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 4f)
                verticalLineTo(20f)
            }
        }.build()

    val ExternalLink: ImageVector
        get() = ImageVector.Builder(
            name = "LucideExternalLink",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18f, 13f)
                verticalLineTo(19f)
                curveTo(18f, 19.53f, 17.789f, 20.039f, 17.414f, 20.414f)
                curveTo(17.039f, 20.789f, 16.53f, 21f, 16f, 21f)
                horizontalLineTo(5f)
                curveTo(4.47f, 21f, 3.961f, 20.789f, 3.586f, 20.414f)
                curveTo(3.211f, 20.039f, 3f, 19.53f, 3f, 19f)
                verticalLineTo(8f)
                curveTo(3f, 7.47f, 3.211f, 6.961f, 3.586f, 6.586f)
                curveTo(3.961f, 6.211f, 4.47f, 6f, 5f, 6f)
                horizontalLineTo(11f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15f, 3f)
                horizontalLineTo(21f)
                verticalLineTo(9f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10f, 14f)
                lineTo(21f, 3f)
            }
        }.build()

    val Sparkles: ImageVector
        get() = ImageVector.Builder(
            name = "LucideSparkles",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.937f, 15.5f)
                curveTo(10f, 15.9f, 10.3f, 17.5f, 10.7f, 18.2f)
                curveTo(11.2f, 19.2f, 11.9f, 20f, 12.8f, 20.6f)
                curveTo(13.6f, 21.1f, 14.5f, 21.4f, 15.5f, 21.4f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                curveTo(12f, 7.5f, 16.5f, 12f, 21f, 12f)
                curveTo(16.5f, 12f, 12f, 16.5f, 12f, 21f)
                curveTo(12f, 16.5f, 7.5f, 12f, 3f, 12f)
                curveTo(7.5f, 12f, 12f, 7.5f, 12f, 3f)
                close()
            }
        }.build()

    val AlertCircle: ImageVector
        get() = ImageVector.Builder(
            name = "LucideAlertCircle",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 22f)
                curveTo(17.523f, 22f, 22f, 17.523f, 22f, 12f)
                curveTo(22f, 6.477f, 17.523f, 2f, 12f, 2f)
                curveTo(6.477f, 2f, 2f, 6.477f, 2f, 12f)
                curveTo(2f, 17.523f, 6.477f, 22f, 12f, 22f)
                close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 8f)
                verticalLineTo(12f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 16f)
                horizontalLineTo(12.01f)
            }
        }.build()

    val Check: ImageVector
        get() = ImageVector.Builder(
            name = "LucideCheck",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20f, 6f)
                lineTo(9f, 17f)
                lineTo(4f, 12f)
            }
        }.build()

    val Eye: ImageVector
        get() = ImageVector.Builder(
            name = "LucideEye",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(2f, 12f)
                curveTo(3.5f, 7f, 7.5f, 4f, 12f, 4f)
                curveTo(16.5f, 4f, 20.5f, 7f, 22f, 12f)
                curveTo(20.5f, 17f, 16.5f, 20f, 12f, 20f)
                curveTo(7.5f, 20f, 3.5f, 17f, 2f, 12f)
                close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 15f)
                curveTo(13.657f, 15f, 15f, 13.657f, 15f, 12f)
                curveTo(15f, 10.343f, 13.657f, 9f, 12f, 9f)
                curveTo(10.343f, 9f, 9f, 10.343f, 9f, 12f)
                curveTo(9f, 13.657f, 10.343f, 15f, 12f, 15f)
                close()
            }
        }.build()

    val EyeOff: ImageVector
        get() = ImageVector.Builder(
            name = "LucideEyeOff",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.88f, 9.88f)
                curveTo(9.33f, 10.43f, 9f, 11.18f, 9f, 12f)
                curveTo(9f, 13.66f, 10.34f, 15f, 12f, 15f)
                curveTo(12.82f, 15f, 13.57f, 14.67f, 14.12f, 14.12f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(2f, 2f)
                lineTo(22f, 22f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10.73f, 5.08f)
                curveTo(11.15f, 5.03f, 11.57f, 5f, 12f, 5f)
                curveTo(16.5f, 5f, 20.5f, 8f, 22f, 13f)
                curveTo(21.25f, 15.5f, 19.64f, 17.5f, 17.5f, 18.7f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.61f, 6.61f)
                curveTo(4.62f, 7.96f, 3.06f, 10.21f, 2f, 13f)
                curveTo(3.5f, 18f, 7.5f, 21f, 12f, 21f)
                curveTo(13.82f, 21f, 15.54f, 20.45f, 17f, 19.5f)
            }
        }.build()

    val Moon: ImageVector
        get() = ImageVector.Builder(
            name = "LucideMoon",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(21f, 12.79f)
                arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11.21f, 3f)
                arcTo(7f, 7f, 0f, isMoreThanHalf = false, isPositiveArc = false, 21f, 12.79f)
                close()
            }
        }.build()

    val Sun: ImageVector
        get() = ImageVector.Builder(
            name = "LucideSun",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 8f)
                curveTo(14.21f, 8f, 16f, 9.79f, 16f, 12f)
                curveTo(16f, 14.21f, 14.21f, 16f, 12f, 16f)
                curveTo(9.79f, 16f, 8f, 14.21f, 8f, 12f)
                curveTo(8f, 9.79f, 9.79f, 8f, 12f, 8f)
                close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2f); lineTo(12f, 4f)
                moveTo(12f, 20f); lineTo(12f, 22f)
                moveTo(4.93f, 4.93f); lineTo(6.34f, 6.34f)
                moveTo(17.66f, 17.66f); lineTo(19.07f, 19.07f)
                moveTo(2f, 12f); lineTo(4f, 12f)
                moveTo(20f, 12f); lineTo(22f, 12f)
                moveTo(4.93f, 19.07f); lineTo(6.34f, 17.66f)
                moveTo(17.66f, 6.34f); lineTo(19.07f, 4.93f)
            }
        }.build()

    val Eclipse: ImageVector
        get() = ImageVector.Builder(
            name = "LucideEclipse",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2f)
                arcTo(10f, 10f, 0f, isMoreThanHalf = true, isPositiveArc = true, 12f, 22f)
                arcTo(10f, 10f, 0f, isMoreThanHalf = true, isPositiveArc = true, 12f, 2f)
                close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2f)
                arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = false, 22f, 12f)
            }
        }.build()

    val Newspaper: ImageVector
        get() = ImageVector.Builder(
            name = "LucideNewspaper",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 22f)
                horizontalLineTo(20f)
                curveTo(21.1f, 22f, 22f, 21.1f, 22f, 20f)
                verticalLineTo(4f)
                curveTo(22f, 2.9f, 21.1f, 2f, 20f, 2f)
                horizontalLineTo(8f)
                curveTo(6.9f, 2f, 6f, 2.9f, 6f, 4f)
                verticalLineTo(20f)
                curveTo(6f, 21.1f, 5.1f, 22f, 4f, 22f)
                close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18f, 14f)
                horizontalLineTo(10f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15f, 18f)
                horizontalLineTo(10f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10f, 6f)
                horizontalLineTo(18f)
                verticalLineTo(10f)
                horizontalLineTo(10f)
                close()
            }
        }.build()

    /** Filled variant with inverted inner lines — used when the News tab is active */
    val NewspaperFilled: ImageVector
        get() = ImageVector.Builder(
            name = "LucideNewspaperFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(8f, 2f)
                horizontalLineTo(20f)
                curveTo(21.1f, 2f, 22f, 2.9f, 22f, 4f)
                verticalLineTo(20f)
                curveTo(22f, 21.1f, 21.1f, 22f, 20f, 22f)
                horizontalLineTo(7.2f)
                curveTo(6.5f, 22f, 6f, 21.5f, 6f, 20.8f)
                verticalLineTo(4f)
                curveTo(6f, 2.9f, 6.9f, 2f, 8f, 2f)
                close()

                // Left folded spine
                moveTo(4f, 9f)
                horizontalLineTo(5.5f)
                verticalLineTo(21f)
                horizontalLineTo(4f)
                curveTo(2.9f, 21f, 2f, 20.1f, 2f, 19f)
                verticalLineTo(11f)
                curveTo(2f, 9.9f, 2.9f, 9f, 4f, 9f)
                close()

                // Inverted headline box
                moveTo(9.5f, 5.5f)
                horizontalLineTo(18.5f)
                verticalLineTo(10f)
                horizontalLineTo(9.5f)
                close()

                // Inverted text line 1
                moveTo(9.5f, 12.5f)
                horizontalLineTo(18.5f)
                verticalLineTo(14.5f)
                horizontalLineTo(9.5f)
                close()

                // Inverted text line 2
                moveTo(9.5f, 16.5f)
                horizontalLineTo(15.5f)
                verticalLineTo(18.5f)
                horizontalLineTo(9.5f)
                close()
            }
        }.build()

    val ChevronDown: ImageVector
        get() = ImageVector.Builder(
            name = "LucideChevronDown",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 9f)
                lineTo(12f, 15f)
                lineTo(18f, 9f)
            }
        }.build()

    val Trash2: ImageVector
        get() = ImageVector.Builder(
            name = "LucideTrash2",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 6f)
                horizontalLineTo(21f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19f, 6f)
                verticalLineTo(20f)
                curveTo(19f, 21.1f, 18.1f, 22f, 17f, 22f)
                horizontalLineTo(7f)
                curveTo(5.9f, 22f, 5f, 21.1f, 5f, 20f)
                verticalLineTo(6f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8f, 6f)
                verticalLineTo(4f)
                curveTo(8f, 2.9f, 8.9f, 2f, 10f, 2f)
                horizontalLineTo(14f)
                curveTo(15.1f, 2f, 16f, 2.9f, 16f, 4f)
                verticalLineTo(6f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10f, 11f)
                verticalLineTo(17f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14f, 11f)
                verticalLineTo(17f)
            }
        }.build()

    val Database: ImageVector
        get() = ImageVector.Builder(
            name = "LucideDatabase",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(21f, 5f)
                curveTo(21f, 6.66f, 16.97f, 8f, 12f, 8f)
                curveTo(7.03f, 8f, 3f, 6.66f, 3f, 5f)
                curveTo(3f, 3.34f, 7.03f, 2f, 12f, 2f)
                curveTo(16.97f, 2f, 21f, 3.34f, 21f, 5f)
                close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(21f, 12f)
                curveTo(21f, 13.66f, 16.97f, 15f, 12f, 15f)
                curveTo(7.03f, 15f, 3f, 13.66f, 3f, 12f)
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 5f)
                verticalLineTo(19f)
                curveTo(3f, 20.66f, 7.03f, 22f, 12f, 22f)
                curveTo(16.97f, 22f, 21f, 20.66f, 21f, 19f)
                verticalLineTo(5f)
            }
        }.build()
}


