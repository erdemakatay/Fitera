package com.fitera.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.isOutOfBounds
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fitera.app.R
import com.fitera.app.ui.theme.fitera
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

private const val MlPerLiter = 1_000.0

private val HeaderEndPadding = 60.dp
private val HeaderValueGap = 19.dp
private val ValueHintGap = 6.dp
private val ValueBlockHeight = 80.dp
private val ContentEndPadding = 12.dp
private val DropSize = 17.dp

private val PlusAreaSize = 66.dp
private val PlusSize = 46.dp
private const val PressedScale = 0.92f

private val MinusAreaSize = 48.dp
private val MinusSize = 44.dp
private val MinusCenterX = 34.dp
private val MinusCenterY = 120.dp
private val MinusClearance = 28.dp
private const val MinusFillAlpha = 0.035f
private const val MinusBorderAlpha = 0.32f
private const val MinusGlyphAlpha = 0.8f

private val ColumnStep = 9.2.dp
private val RowStep = 8.3.dp
private val DotsStart = 9.5.dp
private val DotsEnd = 8.3.dp
private val DotsTop = 105.dp
private val DotsBottom = 10.dp
private const val LitRadiusShare = 0.408f
private val UnlitRadius = 1.25.dp
private const val UnlitAlpha = 0.25f

private const val BrightRows = 3
private const val MiddleRows = 8
private const val DepthFade = 0.2f

@Composable
fun WaterCard(
    waterMl: Int,
    goalMl: Int,
    onAdd: (ml: Int) -> Unit,
    onRemove: (ml: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = MaterialTheme.fitera.water
    val liters = rememberNumberFormat(maxDecimals = 1)
    val haptics = LocalHapticFeedback.current
    val currentOnAdd by rememberUpdatedState(onAdd)
    val tank = remember(goalMl) {
        WaterTankState(goalMl) { ml ->
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            currentOnAdd(ml)
        }
    }
    LaunchedEffect(tank) { tank.runClock() }
    LaunchedEffect(tank, waterMl) { tank.follow(waterMl) }

    val hasWater = waterMl > 0
    val clearing = animateFloatAsState(if (hasWater) 1f else 0f, spring(stiffness = 150f), label = "clearing")
    var hintBottom by remember { mutableFloatStateOf(0f) }
    var valueHeight by remember { mutableIntStateOf(0) }
    val textGrowth = with(LocalDensity.current) { valueHeight.toDp() - ValueBlockHeight }.coerceAtLeast(0.dp)

    Box(modifier.moduleSurface(color)) {
        WaterDots(
            tank = tank,
            color = color,
            textGrowth = textGrowth,
            clearing = { clearing.value },
            hintBottom = { hintBottom },
            modifier = Modifier.matchParentSize(),
        )
        Column(
            Modifier
                .onSizeChanged { hintBottom = it.height.toFloat() }
                .padding(start = ModuleContentStart, top = ModuleContentTop, end = ContentEndPadding),
        ) {
            Column(
                Modifier
                    .onSizeChanged { valueHeight = it.height }
                    .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            ) {
                ModuleHeader(
                    title = stringResource(R.string.home_water),
                    color = color,
                    modifier = Modifier.padding(end = HeaderEndPadding - ContentEndPadding),
                    icon = { DropIcon(color, size = DropSize) },
                )
                Spacer(Modifier.height(HeaderValueGap))
                ModuleValueText(
                    moduleValue(
                        liters.format(waterMl / MlPerLiter) to
                            stringResource(R.string.home_water_goal, liters.format(goalMl / MlPerLiter)),
                    ),
                )
            }
            AnimatedVisibility(visible = !hasWater, enter = fadeIn(), exit = fadeOut()) {
                ModuleHint(stringResource(R.string.home_water_hint), Modifier.padding(vertical = ValueHintGap))
            }
        }
        AddButton(tank, color, Modifier.align(Alignment.TopEnd))
        AnimatedVisibility(
            visible = hasWater,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier.offset(MinusCenterX - MinusAreaSize / 2, MinusCenterY + textGrowth - MinusAreaSize / 2),
        ) {
            RemoveButton(
                color = color,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    tank.stirUp()
                    onRemove(GlassMl)
                },
            )
        }
    }
}

@Composable
private fun AddButton(tank: WaterTankState, color: Color, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.home_water_add)
    val scale = animateFloatAsState(if (tank.isPressed) PressedScale else 1f, label = "press")
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(PlusAreaSize)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = tank::addGlass)
            .semantics { contentDescription = description }
            .pointerInput(tank) { detectPour(tank) },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(PlusSize)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }
                .background(color, CircleShape),
        ) {
            PlusIcon(color = MaterialTheme.colorScheme.surfaceContainer)
        }
    }
}

@Composable
private fun RemoveButton(color: Color, onClick: () -> Unit) {
    val description = stringResource(R.string.home_water_remove)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(MinusAreaSize)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(MinusSize)
                .background(color.copy(alpha = MinusFillAlpha), CircleShape)
                .border(1.dp, color.copy(alpha = MinusBorderAlpha), CircleShape),
        ) {
            MinusIcon(color = MaterialTheme.colorScheme.onSurface.copy(alpha = MinusGlyphAlpha))
        }
    }
}

private suspend fun PointerInputScope.detectPour(tank: WaterTankState) = awaitEachGesture {
    awaitFirstDown().consume()
    tank.press()
    while (tank.isPressed) {
        val change = awaitPointerEvent().changes.first()
        when {
            !change.pressed -> if (change.isConsumed) tank.cancel() else tank.release()
            tank.isPouring -> change.consume()
            change.isOutOfBounds(size, extendedTouchPadding) -> tank.cancel()
            awaitPointerEvent(PointerEventPass.Final).changes.first().isConsumed -> tank.cancel()
        }
    }
}

@Composable
private fun WaterDots(
    tank: WaterTankState,
    color: Color,
    textGrowth: Dp,
    clearing: () -> Float,
    hintBottom: () -> Float,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier.drawWithCache {
            val grid = WaterGrid(size, textGrowth, this)
            tank.resize(grid.columns, grid.spoutColumn, grid.spoutRow / grid.rowsPerLevel)
            onDrawBehind { drawWater(tank, grid, color, clearing(), hintBottom()) }
        },
    )
}

internal class WaterGrid(size: Size, textGrowth: Dp, density: Density) {
    private val start = with(density) { DotsStart.toPx() }
    private val bottom = with(density) { size.height - DotsBottom.toPx() }
    private val height = with(density) { (bottom - (DotsTop + textGrowth).toPx()).coerceAtLeast(RowStep.toPx()) }
    private val width = with(density) { size.width - DotsStart.toPx() - DotsEnd.toPx() }

    val rows: Int = with(density) { (height / RowStep.toPx()).roundToInt() } + 1
    val rowsPerLevel: Float = rows / WaterRows.toFloat()
    private val rowStep = height / (rows - 1)

    val columns: Int = with(density) { (width / ColumnStep.toPx() + 0.5f).roundToInt() }.coerceAtLeast(1)
    val columnStep: Float = width / (columns - 0.5f)

    val spoutColumn: Int = with(density) {
        ((size.width - (PlusAreaSize / 2).toPx() - start) / columnStep).roundToInt().coerceIn(0, columns - 1)
    }
    val spoutRow: Float = with(density) { (bottom - ((PlusAreaSize + PlusSize) / 2).toPx()) / rowStep }
    val minusCenter: Offset = with(density) { Offset(MinusCenterX.toPx(), (MinusCenterY + textGrowth).toPx()) }

    fun x(column: Float): Float = start + column * columnStep

    fun y(row: Int): Float = bottom - row * rowStep
}

private fun DrawScope.drawWater(
    tank: WaterTankState,
    grid: WaterGrid,
    color: Color,
    clearing: Float,
    hintBottom: Float,
) {
    val minusClearance = MinusClearance.toPx() * clearing
    val litRadius = grid.columnStep * LitRadiusShare
    val unlitRadius = UnlitRadius.toPx()

    for (row in 0 until ceil(grid.spoutRow).toInt()) {
        val y = grid.y(row)
        val shift = if (row % 2 == 0) 0f else 0.5f
        for (index in 0 until grid.columns) {
            val column = index + shift
            val depth = tank.surfaceAt(column) * grid.rowsPerLevel - row
            val water = if (row < grid.rows) depth.coerceIn(0f, 1f) else 0f
            val flow = if (water < 1f) tank.flowAt(column, row / grid.rowsPerLevel) else 0f
            if (row >= grid.rows && flow == 0f) continue

            val center = Offset(grid.x(column), y)
            if ((center - grid.minusCenter).getDistance() < minusClearance) continue

            val lit = max(water, flow)
            val visibility = if (lit < 0.05f && y < hintBottom) clearing else 1f
            drawCircle(
                color = color,
                radius = mix(unlitRadius, litRadius, lit),
                center = center,
                alpha = mix(UnlitAlpha, max(water * depthAlpha(depth), flow), lit) * visibility,
            )
        }
    }
}

private fun depthAlpha(depth: Float): Float =
    1f - DepthFade * (depth - BrightRows).coerceIn(0f, 1f) - DepthFade * (depth - MiddleRows).coerceIn(0f, 1f)
