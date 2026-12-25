package com.fitera.app.ui.components

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.MotionDurationScale
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.sqrt

internal const val WaterRows = 25
internal const val GlassMl = 200
private const val PourTickMl = 100

private const val HoldSeconds = 0.26f
private const val PourStartSpeed = 700f
private const val PourTopSpeed = 1_500f
private const val PourRampSeconds = 1.2f
private const val GlassFlowSeconds = 0.15f
private const val Gravity = 750f

private const val LevelStiffness = 90f
private const val LevelDamping = 17f
private const val LevelRest = 0.0015f
private const val LevelSpeedRest = 0.01f

private const val WaveTension = 900f
private const val WavePull = 46f
private const val WaveDamping = 4.4f
private const val WaveRest = 0.012f
private const val LandingSplash = 16f
private const val PourSplash = 170f
private const val RemovalSplash = -9f
private const val SplashReach = 2
private const val SplashFalloff = 0.3f

private const val MaxStepSeconds = 0.006f
private const val MaxFrameSeconds = 0.12f
private const val NanosPerSecond = 1e9f

@Stable
internal class WaterTankState(goalMl: Int, private val onAdd: (ml: Int) -> Unit) {

    private class Jet(var flowSeconds: Float, var age: Float = 0f)

    private class Landing(var remaining: Float, val ml: Int)

    private class Pour(val jet: Jet, var untilLanding: Float) {
        var flowed = 0f
        var pendingMl = 0f
        var addedMl = 0
    }

    var isPressed by mutableStateOf(false)
        private set
    private val rowMl = goalMl / WaterRows.toFloat()
    private var actualMl = 0
    private var landedMl = 0

    var level by mutableStateOf(0f, neverEqualPolicy())
        private set
    private var levelSpeed = 0f

    private var waves = FloatArray(1)
    private var waveSpeeds = FloatArray(1)
    private var spoutColumn = 0
    private var spoutRow = WaterRows.toFloat()

    private val jets = mutableListOf<Jet>()
    private val landings = mutableListOf<Landing>()
    private var pour: Pour? = null
    private var heldSeconds = 0f

    private var isStill = false
    private val wakeUps = Channel<Unit>(Channel.CONFLATED)

    val isPouring: Boolean get() = pour != null

    val isMoving: Boolean
        get() = isPressed || jets.isNotEmpty() || landings.isNotEmpty() ||
            level != rowsOf(landedMl) || waves.any { it != 0f } || waveSpeeds.any { it != 0f }

    fun resize(columns: Int, spoutColumn: Int, spoutRow: Float) {
        if (waves.size != columns) {
            waves = FloatArray(columns)
            waveSpeeds = FloatArray(columns)
        }
        this.spoutColumn = spoutColumn
        this.spoutRow = spoutRow
    }

    fun follow(waterMl: Int) {
        actualMl = waterMl
        if (landings.isEmpty() && !isPouring) landedMl = waterMl
        wakeUps.trySend(Unit)
    }

    fun press() {
        isPressed = true
        heldSeconds = 0f
        wakeUps.trySend(Unit)
    }

    fun release() {
        if (isPouring) stopPouring() else addGlass()
        isPressed = false
    }

    fun cancel() {
        stopPouring()
        isPressed = false
    }

    fun addGlass() {
        if (!isStill) jets += Jet(flowSeconds = GlassFlowSeconds)
        landings += Landing(remaining = fallSeconds(toRow = level), ml = GlassMl)
        onAdd(GlassMl)
        wakeUps.trySend(Unit)
    }

    fun stirUp() = splash(RemovalSplash)

    fun surfaceAt(column: Float): Float {
        val left = column.toInt().coerceIn(waves.indices)
        val right = (left + 1).coerceAtMost(waves.lastIndex)
        return level + mix(waves[left], waves[right], column - left)
    }

    fun flowAt(column: Float, row: Float): Float {
        val distance = abs(column - spoutColumn)
        if (distance > 1f || row > spoutRow) return 0f
        val fall = fallSeconds(toRow = row)
        if (jets.none { fall in (it.age - it.flowSeconds)..it.age }) return 0f
        return when {
            distance < 0.3f -> 1f
            distance < 0.8f -> 0.72f
            else -> 0.34f
        }
    }

    suspend fun runClock() {
        isStill = currentCoroutineContext()[MotionDurationScale]?.scaleFactor == 0f
        for (wakeUp in wakeUps) {
            var last = withFrameNanos { it }
            while (isMoving) {
                withFrameNanos { now ->
                    step((now - last) / NanosPerSecond)
                    last = now
                }
            }
        }
    }

    fun step(seconds: Float) {
        val length = seconds.coerceIn(0f, MaxFrameSeconds)
        val count = ceil(length / MaxStepSeconds).toInt().coerceAtLeast(1)
        repeat(count) { advance(length / count) }
    }

    private fun advance(seconds: Float) {
        if (isPressed && !isPouring) {
            heldSeconds += seconds
            if (heldSeconds >= HoldSeconds) startPouring()
        }
        jets.forEach { it.age += seconds }
        jets.removeAll { it.age - it.flowSeconds > fallSeconds(toRow = 0f) }
        land(seconds)
        flow(seconds)
        if (landings.isEmpty() && !isPouring) landedMl = actualMl
        moveLevel(seconds)
        moveWaves(seconds)
    }

    private fun startPouring() {
        val jet = Jet(flowSeconds = Float.POSITIVE_INFINITY)
        if (!isStill) jets += jet
        pour = Pour(jet, untilLanding = fallSeconds(toRow = level))
    }

    private fun stopPouring() {
        val stopped = pour ?: return
        pour = null
        stopped.jet.flowSeconds = stopped.jet.age
        val missingMl = GlassMl - stopped.addedMl
        if (missingMl <= 0) return
        landings += Landing(remaining = stopped.untilLanding.coerceAtLeast(0f), ml = missingMl)
        onAdd(missingMl)
    }

    private fun land(seconds: Float) {
        landings.forEach { it.remaining -= seconds }
        landings.filter { it.remaining <= 0f }.forEach { landing ->
            landings -= landing
            landedMl += landing.ml
            splash(LandingSplash)
        }
    }

    private fun flow(seconds: Float) {
        val current = pour ?: return
        current.untilLanding -= seconds
        if (current.untilLanding > 0f) return
        current.flowed += seconds
        val ramp = (current.flowed / PourRampSeconds).coerceAtMost(1f)
        current.pendingMl += mix(PourStartSpeed, PourTopSpeed, ramp) * seconds
        while (current.pendingMl >= PourTickMl) {
            current.pendingMl -= PourTickMl
            current.addedMl += PourTickMl
            landedMl += PourTickMl
            onAdd(PourTickMl)
        }
        splash(PourSplash * seconds)
    }

    private fun splash(speed: Float) {
        if (isStill) return
        for (offset in -SplashReach..SplashReach) {
            val column = spoutColumn + offset
            if (column in waveSpeeds.indices) waveSpeeds[column] -= speed * (1f - abs(offset) * SplashFalloff)
        }
    }

    private fun moveLevel(seconds: Float) {
        val target = rowsOf(landedMl)
        levelSpeed += (LevelStiffness * (target - level) - LevelDamping * levelSpeed) * seconds
        level += levelSpeed * seconds
        val isAtRest = abs(target - level) < LevelRest && abs(levelSpeed) < LevelSpeedRest
        if (isStill || isAtRest) {
            level = target
            levelSpeed = 0f
        }
    }

    private fun moveWaves(seconds: Float) {
        val isAtRest = waves.indices.all { abs(waves[it]) < WaveRest && abs(waveSpeeds[it]) * 0.1f < WaveRest }
        if (isAtRest) {
            waves.fill(0f)
            waveSpeeds.fill(0f)
            return
        }
        for (column in waves.indices) {
            val height = waves[column]
            val left = waves[(column - 1).coerceAtLeast(0)]
            val right = waves[(column + 1).coerceAtMost(waves.lastIndex)]
            val push = (left + right - 2 * height) * WaveTension - height * WavePull - waveSpeeds[column] * WaveDamping
            waveSpeeds[column] += push * seconds
        }
        for (column in waves.indices) waves[column] += waveSpeeds[column] * seconds
    }

    private fun rowsOf(ml: Int): Float = (ml / rowMl).coerceIn(0f, WaterRows.toFloat())

    private fun fallSeconds(toRow: Float): Float =
        if (isStill) 0f else sqrt(2f * (spoutRow - toRow).coerceAtLeast(0f) / Gravity)
}
