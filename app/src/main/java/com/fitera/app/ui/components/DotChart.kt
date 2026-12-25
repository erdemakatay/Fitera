package com.fitera.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.util.lerp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

private const val StairColumns = 9
private const val StairStep = 7f

private val PlateRings = listOf(28.5f to 24, 21f to 18, 13.5f to 11)

private const val MoonRadius = 30f
private const val MoonStep = 6.8f
private const val MoonRowsPerSide = 5

private const val ChartSpan = 62f
private const val LitRadius = 2.6f
private const val UnlitRadius = 1.4f
private const val UnlitAlpha = 0.27f
private val FillSpring = spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 22f)

enum class DotChartShape(internal val dots: List<Offset>) {
    STAIRS(stairDots()),
    PLATE(plateDots()),
    MOON(moonDots()),
}

@Composable
fun DotChart(shape: DotChartShape, fraction: Float, color: Color, modifier: Modifier = Modifier) {
    val litCount = litDotCount(shape.dots.size, fraction).toFloat()
    val lit = remember(shape) { Animatable(0f) }
    LaunchedEffect(lit, litCount) { lit.animateTo(litCount, FillSpring) }
    Canvas(modifier) {
        val unit = size.minDimension / ChartSpan
        shape.dots.forEachIndexed { index, dot ->
            val share = (lit.value - index).coerceIn(0f, 1f)
            drawCircle(
                color = color,
                radius = lerp(UnlitRadius, LitRadius, share) * unit,
                center = center + dot * unit,
                alpha = lerp(UnlitAlpha, 1f, share),
            )
        }
    }
}

internal fun litDotCount(dotCount: Int, fraction: Float): Int = (dotCount * fraction).roundToInt()

private fun stairDots(): List<Offset> {
    val half = (StairColumns - 1) * StairStep / 2f
    return (0 until StairColumns).flatMap { column ->
        (0..column).map { row -> Offset(x = column * StairStep - half, y = half - row * StairStep) }
    }
}

private fun plateDots(): List<Offset> = PlateRings
    .flatMap { (radius, count) -> (0 until count).map { index -> radius to 2 * PI * index / count } }
    .sortedBy { (_, angle) -> angle }
    .map { (radius, angle) -> Offset(x = radius * sin(angle).toFloat(), y = -radius * cos(angle).toFloat()) }

private fun moonDots(): List<Offset> = (-MoonRowsPerSide..MoonRowsPerSide)
    .flatMap { row ->
        val shift = if (row % 2 == 0) 0f else 0.5f
        (-MoonRowsPerSide..MoonRowsPerSide).map { column ->
            Offset(x = (column + shift) * MoonStep, y = row * MoonStep * sqrt(3f) / 2f)
        }
    }
    .filter { it.getDistance() <= MoonRadius }
    .sortedByDescending { it.x / sqrt(MoonRadius * MoonRadius - it.y * it.y) }
