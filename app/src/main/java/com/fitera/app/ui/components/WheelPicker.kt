package com.fitera.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private const val VisibleNeighbours = 3

private const val Curvature = 0.42f
private const val MaxCurve = 1.5f
private const val ShrinkPerItem = 0.26f
private const val SmallestScale = 0.42f
private const val FadePerItem = 0.44f

@Composable
fun WheelPicker(
    state: ScrollPickerState,
    itemText: (Int) -> String,
    itemHeight: Dp,
    textStyle: TextStyle,
    label: String,
    valueText: String,
    modifier: Modifier = Modifier,
    edgeFade: ClosedFloatingPointRange<Float> = 0f..0.28f,
) {
    val color = MaterialTheme.colorScheme.onSurface
    val textMeasurer = rememberTextMeasurer()
    val scope = rememberCoroutineScope()
    val fadeStops = remember(edgeFade) {
        arrayOf(
            edgeFade.start to Color.Transparent,
            edgeFade.endInclusive to Color.Black,
            1f - edgeFade.endInclusive to Color.Black,
            1f - edgeFade.start to Color.Transparent,
        )
    }

    Canvas(
        modifier
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .scrollPicker(state, itemHeight, downIncreases = false, label = label, valueText = valueText)
            .pointerInput(state) {
                detectTapGestures { tap ->
                    val distance = ((tap.y - size.height / 2f) / itemHeight.toPx()).roundToInt()
                    scope.launch { state.glideTo(state.index + distance) }
                }
            },
    ) {
        val position = state.position
        val nearest = position.roundToInt()
        for (index in max(0, nearest - VisibleNeighbours)..min(state.lastIndex, nearest + VisibleNeighbours)) {
            val distance = index - position
            val alpha = 1f - FadePerItem * abs(distance)
            if (alpha <= 0f) continue
            val curve = sin((distance * Curvature).coerceIn(-MaxCurve, MaxCurve)) / Curvature
            val itemCenter = Offset(center.x, center.y + curve * itemHeight.toPx())
            val layout = textMeasurer.measure(itemText(index), textStyle)
            scale(max(SmallestScale, 1f - ShrinkPerItem * abs(distance)), pivot = itemCenter) {
                drawText(
                    textLayoutResult = layout,
                    color = color,
                    topLeft = itemCenter - Offset(layout.size.width / 2f, layout.size.height / 2f),
                    alpha = min(1f, alpha),
                )
            }
        }
        drawRect(Brush.verticalGradient(*fadeStops), blendMode = BlendMode.DstIn)
    }
}
