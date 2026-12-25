package com.fitera.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private const val GridUnits = 24f
private val DefaultIconSize = 24.dp
private val DefaultStrokeWidth = 1.6.dp

private val FlamePath by iconPath(
    "M12.4 2.8c.5 3.1 5 5.3 5 10.2a5.4 5.4 0 0 1-10.8 0c0-2 .9-3.4 1.9-4.4.2 1.4.8 2.2 1.7 2.6-.3-3.2.4-6.2 2.2-8.4z",
)
private val MoonPath by iconPath("M19.6 14.5A8 8 0 0 1 9.5 4.4a8 8 0 1 0 10.1 10.1z")
private val DropPath by iconPath(
    "M12 3.2c2.6 3.3 5.8 6.5 5.8 10.2a5.8 5.8 0 0 1-11.6 0c0-3.7 3.2-6.9 5.8-10.2z",
)
private val SparkPath by iconPath(
    "M12 4c.8 4.9 3.1 7.2 8 8-4.9.8-7.2 3.1-8 8-.8-4.9-3.1-7.2-8-8 4.9-.8 7.2-3.1 8-8z",
)
private val ApplePath by iconPath(
    "M12 8.3C10.4 7 8.6 6.8 7.1 7.7c-2 1.2-2.6 3.9-1.8 6.7.8 2.9 2.6 5.4 4.4 5.4.9 0 1.4-.5 2.3-.5s1.4.5 2.3.5" +
        "c1.8 0 3.6-2.5 4.4-5.4.8-2.8.2-5.5-1.8-6.7-1.5-.9-3.3-.7-4.9.6zM12 8.3c0-2 .9-3.6 2.6-4.4",
)
private val HomePath by iconPath("M4 10.8 12 4l8 6.8V20h-5v-5.6H9V20H4z")
private val DumbbellPath by iconPath("M7.4 7.5v9M16.6 7.5v9M3.8 9.8v4.4M20.2 9.8v4.4M7.4 12h9.2")
private val PersonPath by iconPath(
    "M8.1 8a3.9 3.9 0 1 0 7.8 0a3.9 3.9 0 1 0-7.8 0M5 20v-.6A5.4 5.4 0 0 1 10.4 14h3.2A5.4 5.4 0 0 1 19 19.4V20",
)
private val PlusPath by iconPath("M6 12h12M12 6v12")
private val MinusPath by iconPath("M6 12h12")
@Composable
fun BackChevronIcon(color: Color, modifier: Modifier = Modifier, size: Dp = DefaultIconSize) {
    LineIcon(modifier, size) { u, stroke ->
        drawPath(
            path = Path().apply {
                moveTo(14.5f * u, 6f * u)
                lineTo(8.5f * u, 12f * u)
                lineTo(14.5f * u, 18f * u)
            },
            color = color,
            style = stroke,
        )
    }
}

@Composable
fun EyeIcon(color: Color, crossed: Boolean, modifier: Modifier = Modifier, size: Dp = DefaultIconSize) {
    LineIcon(modifier, size) { u, stroke ->
        val eye = Path().apply {
            moveTo(2.5f * u, 12f * u)
            quadraticTo(12f * u, 3f * u, 21.5f * u, 12f * u)
            quadraticTo(12f * u, 21f * u, 2.5f * u, 12f * u)
            close()
        }
        drawPath(eye, color = color, style = stroke)
        drawCircle(color = color, radius = 3f * u, center = Offset(12f * u, 12f * u), style = stroke)
        if (crossed) {
            drawLine(
                color = color,
                start = Offset(4f * u, 4f * u),
                end = Offset(20f * u, 20f * u),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
fun CheckMarkIcon(color: Color, modifier: Modifier = Modifier, size: Dp = DefaultIconSize, strokeWidth: Dp = 2.4.dp) {
    LineIcon(modifier, size, strokeWidth) { u, stroke ->
        drawPath(
            path = Path().apply {
                moveTo(5.5f * u, 12.5f * u)
                lineTo(10f * u, 17f * u)
                lineTo(18.5f * u, 7.5f * u)
            },
            color = color,
            style = stroke,
        )
    }
}

@Composable
fun PlayIcon(color: Color, modifier: Modifier = Modifier, size: Dp = DefaultIconSize) {
    LineIcon(modifier, size) { u, _ ->
        drawPath(
            path = Path().apply {
                moveTo(6f * u, 3.5f * u)
                lineTo(6f * u, 20.5f * u)
                lineTo(20f * u, 12f * u)
                close()
            },
            color = color,
        )
    }
}

@Composable
fun CloseIcon(color: Color, modifier: Modifier = Modifier, size: Dp = DefaultIconSize) {
    LineIcon(modifier, size) { u, stroke ->
        drawLine(color, Offset(6f * u, 6f * u), Offset(18f * u, 18f * u), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(18f * u, 6f * u), Offset(6f * u, 18f * u), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun GoogleMarkIcon(color: Color, modifier: Modifier = Modifier, size: Dp = DefaultIconSize) {
    LineIcon(modifier, size, strokeWidth = 1.4.dp) { u, stroke ->
        drawCircle(color = color, radius = 10.5f * u, center = Offset(12f * u, 12f * u), style = stroke)
        val g = Path().apply {
            arcTo(
                rect = Rect(Offset(12f * u, 12f * u), 5f * u),
                startAngleDegrees = -40f,
                sweepAngleDegrees = -280f,
                forceMoveTo = true,
            )
            moveTo(12.2f * u, 12f * u)
            lineTo(17f * u, 12f * u)
            lineTo(17f * u, 13.6f * u)
        }
        drawPath(g, color = color, style = stroke)
    }
}

@Composable
fun FlameIcon(color: Color, modifier: Modifier = Modifier, size: Dp = DefaultIconSize) {
    FilledPathIcon(FlamePath, color, modifier, size)
}

@Composable
fun MoonIcon(color: Color, modifier: Modifier = Modifier, size: Dp = DefaultIconSize) {
    FilledPathIcon(MoonPath, color, modifier, size)
}

@Composable
fun DropIcon(color: Color, modifier: Modifier = Modifier, size: Dp = DefaultIconSize) {
    FilledPathIcon(DropPath, color, modifier, size)
}

@Composable
fun SparkIcon(color: Color, modifier: Modifier = Modifier, size: Dp = DefaultIconSize) {
    FilledPathIcon(SparkPath, color, modifier, size)
}

@Composable
fun AppleIcon(color: Color, modifier: Modifier = Modifier, size: Dp = DefaultIconSize) {
    LinePathIcon(ApplePath, color, modifier, size)
}

@Composable
fun HomeIcon(color: Color, modifier: Modifier = Modifier, size: Dp = DefaultIconSize) {
    LinePathIcon(HomePath, color, modifier, size)
}

@Composable
fun DumbbellIcon(color: Color, modifier: Modifier = Modifier, size: Dp = DefaultIconSize) {
    LinePathIcon(DumbbellPath, color, modifier, size)
}

@Composable
fun PersonIcon(color: Color, modifier: Modifier = Modifier, size: Dp = DefaultIconSize) {
    LinePathIcon(PersonPath, color, modifier, size)
}

@Composable
fun PlusIcon(color: Color, modifier: Modifier = Modifier, size: Dp = DefaultIconSize, strokeWidth: Dp = 2.dp) {
    LinePathIcon(PlusPath, color, modifier, size, strokeWidth)
}

@Composable
fun MinusIcon(color: Color, modifier: Modifier = Modifier, size: Dp = DefaultIconSize, strokeWidth: Dp = 2.dp) {
    LinePathIcon(MinusPath, color, modifier, size, strokeWidth)
}

private fun iconPath(pathData: String): Lazy<Path> =
    lazy(LazyThreadSafetyMode.NONE) { PathParser().parsePathString(pathData).toPath() }

@Composable
private fun FilledPathIcon(path: Path, color: Color, modifier: Modifier, size: Dp) {
    LineIcon(modifier, size) { u, _ ->
        scale(u, pivot = Offset.Zero) { drawPath(path, color, style = Fill) }
    }
}

@Composable
private fun LinePathIcon(
    path: Path,
    color: Color,
    modifier: Modifier,
    size: Dp,
    strokeWidth: Dp = DefaultStrokeWidth,
) {
    LineIcon(modifier, size, strokeWidth) { u, stroke ->
        scale(u, pivot = Offset.Zero) {
            drawPath(path, color, style = Stroke(stroke.width / u, cap = stroke.cap, join = stroke.join))
        }
    }
}

@Composable
private fun LineIcon(
    modifier: Modifier,
    size: Dp,
    strokeWidth: Dp = DefaultStrokeWidth,
    draw: DrawScope.(unit: Float, stroke: Stroke) -> Unit,
) {
    Canvas(modifier.size(size)) {
        val unit = this.size.minDimension / GridUnits
        val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        draw(unit, stroke)
    }
}
