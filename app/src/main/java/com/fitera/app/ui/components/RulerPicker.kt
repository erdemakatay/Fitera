package com.fitera.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

val StraightRulerStep = 11.dp

val CurvedRulerStep = 8.5.dp

private val TickThickness = 1.2.dp
private val TickGrowth = 8.dp
private val LabelGap = 9.dp
private const val LabelCacheSize = 32

private val StraightTicks = TickScale(
    major = Tick(every = 10, length = 34.dp, alpha = 0.75f),
    medium = Tick(every = 5, length = 24.dp, alpha = 0.5f),
    minor = Tick(every = 1, length = 14.dp, alpha = 0.28f),
    focusWidth = 2.2f,
    labelClearance = 1.5f,
)
private const val StraightReach = 45
private val StraightSlide = 60.dp
private val StraightEdgeFade = 70.dp
private val StraightDimDistance = 230.dp
private const val StraightDimmest = 0.38f

private val CurvedTicks = TickScale(
    major = Tick(every = 10, length = 30.dp, alpha = 0.8f),
    medium = Tick(every = 2, length = 17.dp, alpha = 0.45f),
    minor = Tick(every = 1, length = 9.dp, alpha = 0.25f),
    focusWidth = 2.4f,
    labelClearance = 3.2f,
)
private const val CurvedReach = 50
private val CurveRadius = 330.dp
private val CurveInset = 58.dp
private val CurvedSlide = 70.dp
private val CurvedEdgeFade = 60.dp
private const val CurveVisibleAngle = 0.92f
private const val CurveFadeAngle = 0.45f
private val CurvedPointerLength = 60.dp
private val CurvedPointerOverhang = 14.dp

private class Tick(val every: Int, val length: Dp, val alpha: Float)

private class TickScale(
    private val major: Tick,
    private val medium: Tick,
    private val minor: Tick,
    private val focusWidth: Float,
    private val labelClearance: Float,
) {
    fun tickAt(index: Int): Tick = when (0) {
        index % major.every -> major
        index % medium.every -> medium
        else -> minor
    }

    fun hasLabel(tick: Tick): Boolean = tick === major

    fun focus(distance: Float): Float = exp(-(distance / focusWidth) * (distance / focusWidth))

    fun labelAlpha(distance: Float): Float = smoothStep(abs(distance) / labelClearance - 1f)
}

@Composable
fun StraightRuler(
    state: ScrollPickerState,
    tickLabel: (Int) -> String,
    pointer: DrawScope.() -> Offset,
    modifier: Modifier = Modifier,
    reveal: () -> Float = { 1f },
) {
    val pen = rememberRulerPen()
    Canvas(modifier) {
        val visibility = reveal().coerceIn(0f, 1f)
        val start = pointer()
        val right = size.width + (1f - reveal()) * StraightSlide.toPx()
        val position = state.position
        val step = StraightRulerStep.toPx()

        state.forEachNear(position, StraightReach) { index ->
            val distance = index - position
            val y = start.y - distance * step
            if (y < 0f || y > size.height) return@forEachNear
            val edgeFade = smoothStep(min(y, size.height - y) / StraightEdgeFade.toPx() + 0.05f)
            val dim = mix(1f, StraightDimmest, smoothStep(abs(y - start.y) / StraightDimDistance.toPx()))
            val alpha = visibility * edgeFade * dim
            translate(left = right, top = y) {
                val tick = StraightTicks.tickAt(index)
                val length = tick.length.toPx() + StraightTicks.focus(distance) * TickGrowth.toPx()
                drawTick(pen, StraightTicks, tick, distance, left = -length, length = length, alpha = alpha)
                if (StraightTicks.hasLabel(tick)) {
                    val labelAlpha = alpha * StraightTicks.labelAlpha(distance)
                    drawTickLabel(pen, tickLabel(index), right = -length - LabelGap.toPx(), alpha = labelAlpha)
                }
            }
        }
        drawPointer(pen, start, length = right - start.x, thickness = 1.5.dp, knob = 3.dp, alpha = visibility)
    }
}

@Composable
fun CurvedRuler(
    state: ScrollPickerState,
    tickLabel: (Int) -> String,
    pointerY: DrawScope.() -> Float,
    modifier: Modifier = Modifier,
    reveal: () -> Float = { 1f },
) {
    val pen = rememberRulerPen()
    Canvas(modifier) {
        val visibility = reveal().coerceIn(0f, 1f)
        val radius = CurveRadius.toPx()
        val centerX = size.width - CurveInset.toPx() + radius + (1f - reveal()) * CurvedSlide.toPx()
        val centerY = pointerY()
        val position = state.position
        val anglePerStep = CurvedRulerStep / CurveRadius

        state.forEachNear(position, CurvedReach) { index ->
            val distance = index - position
            val angle = distance * anglePerStep
            if (abs(angle) > CurveVisibleAngle) return@forEachNear
            val x = centerX - radius * cos(angle)
            val y = centerY - radius * sin(angle)
            val edgeFade = smoothStep(min(y, size.height - y) / CurvedEdgeFade.toPx())
            val alpha = visibility * smoothStep((CurveVisibleAngle - abs(angle)) / CurveFadeAngle) * edgeFade
            translate(left = x, top = y) {
                rotate(degrees = angle * 180f / PI.toFloat(), pivot = Offset.Zero) {
                    val tick = CurvedTicks.tickAt(index)
                    val growth = CurvedTicks.focus(distance) * TickGrowth.toPx()
                    val length = tick.length.toPx() + growth
                    drawTick(pen, CurvedTicks, tick, distance, left = -growth, length = length, alpha = alpha)
                    if (CurvedTicks.hasLabel(tick)) {
                        val labelAlpha = alpha * CurvedTicks.labelAlpha(distance)
                        drawTickLabel(pen, tickLabel(index), right = -LabelGap.toPx(), alpha = labelAlpha)
                    }
                }
            }
        }
        val start = Offset(centerX - radius - CurvedPointerOverhang.toPx(), centerY)
        drawPointer(pen, start, CurvedPointerLength.toPx(), thickness = 2.dp, knob = 3.5.dp, alpha = visibility)
    }
}

private class RulerPen(
    val ink: Color,
    val label: Color,
    val accent: Color,
    val labelStyle: TextStyle,
    val textMeasurer: TextMeasurer,
)

@Composable
private fun rememberRulerPen(): RulerPen {
    val colors = MaterialTheme.colorScheme
    val labelStyle = MaterialTheme.typography.labelMedium
    val textMeasurer = rememberTextMeasurer(LabelCacheSize)
    return remember(colors, labelStyle, textMeasurer) {
        RulerPen(
            ink = colors.onSurface,
            label = colors.onSurfaceVariant,
            accent = colors.primary,
            labelStyle = labelStyle.copy(fontFeatureSettings = "tnum"),
            textMeasurer = textMeasurer,
        )
    }
}

private inline fun ScrollPickerState.forEachNear(position: Float, reach: Int, action: (index: Int) -> Unit) {
    for (index in max(0, (position - reach).toInt())..min(lastIndex, (position + reach).toInt())) action(index)
}

private fun DrawScope.drawTick(
    pen: RulerPen,
    scale: TickScale,
    tick: Tick,
    distance: Float,
    left: Float,
    length: Float,
    alpha: Float,
) {
    val thickness = TickThickness.toPx()
    drawRect(
        color = pen.ink.copy(alpha = alpha * mix(tick.alpha, 1f, scale.focus(distance))),
        topLeft = Offset(left, -thickness / 2f),
        size = Size(length, thickness),
    )
}

private fun DrawScope.drawTickLabel(pen: RulerPen, text: String, right: Float, alpha: Float) {
    if (alpha < 0.01f) return
    val layout = pen.textMeasurer.measure(text, pen.labelStyle)
    drawText(layout, pen.label, Offset(right - layout.size.width, -layout.size.height / 2f), alpha)
}

private fun DrawScope.drawPointer(
    pen: RulerPen,
    start: Offset,
    length: Float,
    thickness: Dp,
    knob: Dp,
    alpha: Float,
) {
    drawRect(
        color = pen.accent.copy(alpha = alpha),
        topLeft = Offset(start.x, start.y - thickness.toPx() / 2f),
        size = Size(length, thickness.toPx()),
    )
    drawCircle(color = pen.accent.copy(alpha = alpha), radius = knob.toPx(), center = start)
}
