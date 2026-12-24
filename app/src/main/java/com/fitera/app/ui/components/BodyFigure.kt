package com.fitera.app.ui.components

import android.graphics.Paint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.MutatorMutex
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.fitera.app.data.model.BodyArea
import kotlinx.coroutines.currentCoroutineContext
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private const val SmallestRadius = 0.09f
private const val RadiusGrowth = 1.07f
private val InvisibleRadius = 0.16.dp
private const val SizeLevels = 32
private const val AccentLevels = 8
private const val BucketCount = SizeLevels * AccentLevels

private const val ScanStart = -0.12f
private const val ScanEnd = 1.25f
private const val NoScan = 9f
private const val ScanMillis = 950
private const val ScanFloorMillis = 620L
private const val ScanBand = 0.045f
private val ScanLineHalfWidth = 170.dp
private val ScanLineThickness = 1.5.dp
private const val ScanLineAlpha = 0.9f
private val ScanScatterX = 52.dp
private val ScanScatterY = 34.dp

private val GatherScatterX = 260.dp
private val GatherScatterY = 200.dp

private const val LightSwayMillis = 2600f
private const val LightSwayAmount = 0.16f
private const val PulseMillis = 420f
private const val PulseAmount = 0.12f
private const val IdleMorphMillis = 1500f
private const val CalmFrameMillis = 33L

private val FloorRings = listOf(44.dp to 0.55f, 66.dp to 0.3f, 92.dp to 0.15f)
private const val FloorFlatness = 0.17f
private val FloorOffset = 4.dp
private const val RippleMillis = 900f
private val RippleStart = 40.dp
private val RippleEnd = 150.dp
private const val RippleAlpha = 0.7f
private const val RippleSlots = 6
private const val NoRipple = Long.MIN_VALUE

@Stable
class BodyFigureState(maleness: Float?) {

    private val morph = Animatable(maleness ?: 0.5f)
    private val gather = Animatable(if (maleness == null) 0f else 1f)
    private var isIdle by mutableStateOf(maleness == null)

    private val motion = MutatorMutex()

    private var scanFront by mutableFloatStateOf(NoScan)
    private var scanFrom = 0f

    private val ripples = LongArray(RippleSlots) { NoRipple }
    private var nextRipple = 0

    internal var isStill by mutableStateOf(false)
        private set

    internal var elapsedMillis by mutableLongStateOf(0L)
        private set

    val maleness: Float
        get() = if (isIdle && !isStill) 0.5f + 0.5f * sin(elapsedMillis / IdleMorphMillis) else morph.value

    internal val isScanning: Boolean get() = scanFront != NoScan

    suspend fun dragTo(maleness: Float) {
        motion.mutate {
            isIdle = false
            morph.snapTo(maleness.coerceIn(0f, 1f))
        }
    }

    suspend fun settleAt(maleness: Float) {
        motion.mutate {
            isIdle = false
            ripple()
            morph.animateTo(maleness, spring(dampingRatio = 0.73f, stiffness = 120f))
        }
    }

    suspend fun scanTo(maleness: Float) = motion.mutate {
        scanFrom = this.maleness
        isIdle = false
        morph.snapTo(maleness)
        ripple(delayMillis = ScanFloorMillis)
        try {
            animate(ScanStart, ScanEnd, animationSpec = tween(ScanMillis, easing = LinearEasing)) { front, _ ->
                scanFront = front
            }
        } finally {
            scanFront = NoScan
        }
    }

    fun ripple(delayMillis: Long = 0L) {
        if (isStill) return
        ripples[nextRipple] = elapsedMillis + delayMillis
        nextRipple = (nextRipple + 1) % RippleSlots
    }

    internal suspend fun gather() {
        gather.animateTo(1f, spring(dampingRatio = 0.94f, stiffness = 34f))
    }

    internal suspend fun runClock() {
        isStill = currentCoroutineContext()[MotionDurationScale]?.scaleFactor == 0f
        if (isStill) return
        var start = -1L
        while (true) {
            withInfiniteAnimationFrameMillis { now ->
                if (start < 0L) start = now - elapsedMillis
                val elapsed = now - start
                if (isBusy() || elapsed - elapsedMillis >= CalmFrameMillis) elapsedMillis = elapsed
            }
        }
    }

    private fun isBusy(): Boolean =
        isIdle || isScanning || gather.isRunning || ripples.any { it != NoRipple && elapsedMillis - it < RippleMillis }

    internal inline fun forEachRipple(action: (progress: Float) -> Unit) {
        for (slot in 0 until RippleSlots) {
            val start = rippleStart(slot)
            if (start == NoRipple) continue
            val progress = (elapsedMillis - start) / RippleMillis
            if (progress in 0f..1f) action(progress)
        }
    }

    internal fun rippleStart(slot: Int): Long = ripples[slot]

    internal val scatter: Float get() = (1f - gather.value).coerceIn(0f, 1f)

    internal fun shape(geometry: BodyFigureGeometry, mass: Float) {
        if (isScanning) {
            geometry.shapeSweep(from = scanFrom, to = morph.value, front = scanFront, mass = mass)
        } else {
            geometry.shape(maleness, mass)
        }
    }

    internal val scanLine: Float get() = scanFront
}

@Composable
fun BodyFigure(
    state: BodyFigureState,
    bounds: DrawScope.() -> Rect,
    modifier: Modifier = Modifier,
    mass: () -> Float = { 0f },
    presence: () -> Float = { 1f },
    floor: () -> Float = { 1f },
    highlight: (BodyArea) -> Float = { 0f },
    relief: () -> Float = { 0f },
) {
    val inkColor = MaterialTheme.colorScheme.onSurface
    val accentColor = MaterialTheme.colorScheme.primary
    val painter = remember { BodyFigurePainter() }

    LaunchedEffect(state) { state.runClock() }
    LaunchedEffect(state) { state.gather() }

    Canvas(modifier.graphicsLayer()) {
        val body = bounds()
        drawFloor(state, body, accentColor, floor())
        with(painter) {
            draw(state, body, mass(), inkColor, accentColor, presence().coerceIn(0f, 1f), highlight, relief())
        }
        drawScanLine(state, body, accentColor)
    }
}

private fun DrawScope.drawFloor(state: BodyFigureState, body: Rect, color: Color, visibility: Float) {
    val center = Offset(body.center.x, body.bottom + FloorOffset.toPx())
    FloorRings.forEach { (radius, alpha) ->
        drawRing(center, radius.toPx(), color.copy(alpha = (alpha * visibility).coerceIn(0f, 1f)), 1.dp.toPx())
    }
    state.forEachRipple { progress ->
        val remaining = (1f - progress) * (1f - progress)
        val radius = mix(RippleStart.toPx(), RippleEnd.toPx(), 1f - remaining)
        drawRing(center, radius, color.copy(alpha = RippleAlpha * remaining), 1.5.dp.toPx())
    }
}

private fun DrawScope.drawRing(center: Offset, radius: Float, color: Color, strokeWidth: Float) = drawOval(
    color = color,
    topLeft = Offset(center.x - radius, center.y - radius * FloorFlatness),
    size = Size(radius * 2f, radius * 2f * FloorFlatness),
    style = Stroke(strokeWidth),
)

private fun DrawScope.drawScanLine(state: BodyFigureState, body: Rect, color: Color) {
    if (state.scanLine !in 0f..1f) return
    val halfWidth = ScanLineHalfWidth.toPx()
    val left = body.center.x - halfWidth
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(color.copy(alpha = 0f), color.copy(alpha = ScanLineAlpha), color.copy(alpha = 0f)),
            startX = left,
            endX = left + halfWidth * 2f,
        ),
        topLeft = Offset(left, body.top + state.scanLine * body.height - ScanLineThickness.toPx() / 2f),
        size = Size(halfWidth * 2f, ScanLineThickness.toPx()),
    )
}

private class BodyFigurePainter {
    private val geometry = BodyFigureGeometry()
    private var shapedMaleness = Float.NaN
    private var shapedMass = Float.NaN

    private val x = FloatArray(geometry.dotX.size)
    private val y = FloatArray(geometry.dotX.size)
    private val bucketOf = IntArray(geometry.dotX.size)
    private val bucketEnds = IntArray(BucketCount)
    private val points = FloatArray(geometry.dotX.size * 2)

    private val areas = BodyArea.entries.toTypedArray()
    private val glow = FloatArray(areas.size)
    private val glowX = FloatArray(areas.size)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }

    fun DrawScope.draw(
        state: BodyFigureState,
        body: Rect,
        mass: Float,
        inkColor: Color,
        accentColor: Color,
        presence: Float,
        highlight: (BodyArea) -> Float,
        relief: Float,
    ) {
        if (presence == 0f || body.height <= 0f) return
        updateGeometry(state, mass)
        val strongestGlow = updateGlow(state.maleness, highlight)
        val pulse = if (state.isStill) 0f else PulseAmount * sin(state.elapsedMillis / PulseMillis)
        val unit = body.height / BodyFigureRows / 2f
        val scatter = state.scatter

        bucketEnds.fill(0)
        for (i in 0 until geometry.dotCount) {
            val dotX = geometry.dotX[i]
            val dotY = geometry.dotY[i]
            var size = geometry.dotSize[i]
            var accent = geometry.dotAccent[i]
            var shiftX = 0f
            var shiftY = 0f

            if (strongestGlow > 0f) {
                val heat = glowAt(dotX, dotY)
                size = min(1f, size + heat * (0.5f + pulse))
                val dimming = min(1f, strongestGlow) * (1f - min(1f, heat * 1.6f))
                size *= 1f - 0.42f * dimming
                accent = max(accent, heat) * (1f - 0.7f * dimming)
            }
            accent = max(accent, relief * 0.55f)

            val cell = geometry.dotCell[i]
            if (state.isScanning) {
                val distance = (dotY - state.scanLine) / ScanBand
                val scan = exp(-distance * distance)
                if (scan > 0.02f) {
                    shiftX += noise(cell, 0) * ScanScatterX.toPx() * scan
                    shiftY += noise(cell, 1) * ScanScatterY.toPx() * scan
                    size = size * (1f - 0.3f * scan) + 0.2f * scan
                    accent = max(accent, scan)
                }
            }
            if (scatter > 0.004f) {
                shiftX += noise(cell, 0) * GatherScatterX.toPx() * scatter * scatter
                shiftY += noise(cell, 1) * GatherScatterY.toPx() * scatter * scatter
                size *= (1.5f * (1f - scatter) - 0.5f * (noise(cell, 0) + 0.5f)).coerceIn(0f, 1f)
            }

            val sizeLevel = (size.coerceIn(0f, 1f) * (SizeLevels - 1)).roundToInt()
            if (unit * radiusShare(sizeLevel) < InvisibleRadius.toPx()) {
                bucketOf[i] = -1
                continue
            }
            val bucket = sizeLevel * AccentLevels + (accent.coerceIn(0f, 1f) * (AccentLevels - 1)).roundToInt()
            bucketOf[i] = bucket
            bucketEnds[bucket]++
            x[i] = body.center.x + dotX * body.height + shiftX
            y[i] = body.top + dotY * body.height + shiftY
        }
        drawBuckets(unit, inkColor, accentColor, presence)
    }

    private fun updateGeometry(state: BodyFigureState, mass: Float) {
        val maleness = state.maleness
        if (state.isScanning || maleness != shapedMaleness || mass != shapedMass) {
            state.shape(geometry, mass)
            shapedMaleness = if (state.isScanning) Float.NaN else maleness
            shapedMass = mass
        }
        geometry.light(if (state.isStill) 0f else LightSwayAmount * sin(state.elapsedMillis / LightSwayMillis))
    }

    private fun updateGlow(maleness: Float, highlight: (BodyArea) -> Float): Float {
        var strongest = 0f
        for (i in areas.indices) {
            val value = highlight(areas[i]).coerceIn(0f, 1.1f)
            glow[i] = if (value > 0.01f) value else 0f
            glowX[i] = areas[i].spot.x(maleness)
            strongest = max(strongest, glow[i])
        }
        return strongest
    }

    private fun glowAt(dotX: Float, dotY: Float): Float {
        var heat = 0f
        for (i in areas.indices) {
            if (glow[i] == 0f) continue
            val spot = areas[i].spot
            val dx = abs(dotX) - glowX[i]
            val dy = dotY - spot.y
            val distance = (dx * dx + dy * dy) / (spot.radius * spot.radius)
            if (distance < 4f) heat = max(heat, exp(-1.1f * distance) * glow[i])
        }
        return if (heat > 0.02f) heat else 0f
    }

    private fun DrawScope.drawBuckets(unit: Float, inkColor: Color, accentColor: Color, presence: Float) {
        var total = 0
        for (bucket in 0 until BucketCount) {
            total += bucketEnds[bucket]
            bucketEnds[bucket] = total
        }
        for (i in 0 until geometry.dotCount) {
            val bucket = bucketOf[i]
            if (bucket < 0) continue
            val slot = --bucketEnds[bucket]
            points[slot * 2] = x[i]
            points[slot * 2 + 1] = y[i]
        }
        val canvas = drawContext.canvas.nativeCanvas
        for (accentLevel in 0 until AccentLevels) {
            val share = accentLevel / (AccentLevels - 1f)
            paint.color = lerp(inkColor, accentColor, share).copy(alpha = presence).toArgb()
            for (sizeLevel in 0 until SizeLevels) {
                val bucket = sizeLevel * AccentLevels + accentLevel
                val first = bucketEnds[bucket]
                val end = if (bucket == BucketCount - 1) total else bucketEnds[bucket + 1]
                if (end == first) continue
                paint.strokeWidth = unit * radiusShare(sizeLevel) * 2f
                canvas.drawPoints(points, first * 2, (end - first) * 2, paint)
            }
        }
    }

    private fun radiusShare(sizeLevel: Int): Float = SmallestRadius + RadiusGrowth * sizeLevel / (SizeLevels - 1)
}

private fun noise(cell: Int, axis: Int): Float = Noise[cell * 2 + axis]

private val Noise: FloatArray = run {
    var seed = 7L
    FloatArray(BodyFigureRows * (BodyFigureHalfColumns * 2 + 1) * 2) {
        seed = seed * 16807L % 2147483647L
        seed / 2147483647f - 0.5f
    }
}
