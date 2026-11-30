package com.example.cet6vocabulary.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

private const val LucideWordStrokeWidth = 2f

private fun lucideWordVector(
    name: String,
    paths: List<PathBuilder.() -> Unit>
): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    paths.forEach { block ->
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = LucideWordStrokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathFillType = PathFillType.NonZero,
            pathBuilder = block
        )
    }
}.build()

object LucideWordIcons {

    val ArrowLeft: ImageVector = lucideWordVector("LucideArrowLeft", listOf(
        {
            moveTo(19f, 12f)
            lineTo(5f, 12f)
        },
        {
            moveTo(12f, 19f)
            lineTo(5f, 12f)
            lineTo(12f, 5f)
        }
    ))

    val Search: ImageVector = lucideWordVector("LucideSearch", listOf(
        {
            moveTo(11f, 3f)
            arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11f, 19f)
            arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11f, 3f)
            close()
        },
        {
            moveTo(21f, 21f)
            lineTo(16.65f, 16.65f)
        }
    ))

    /** Lucide volume-2: speaker cone with two sound waves. */
    val Volume2: ImageVector = lucideWordVector("LucideVolume2", listOf(
        {
            moveTo(11f, 5f)
            lineTo(6f, 9f)
            horizontalLineTo(2f)
            verticalLineTo(15f)
            horizontalLineTo(6f)
            lineTo(11f, 19f)
            verticalLineTo(5f)
            close()
        },
        {
            moveTo(15.54f, 8.46f)
            arcTo(5f, 5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 15.54f, 15.53f)
        },
        {
            moveTo(19.07f, 4.93f)
            arcTo(10f, 10f, 0f, isMoreThanHalf = false, isPositiveArc = true, 19.07f, 19.07f)
        }
    ))
}
