package com.fitera.app.ui.components

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.MutatorMutex
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private const val EdgeResistance = 0.3f

private const val FlingSeconds = 0.24f

private const val EdgeSpeedPerStep = 11f
private const val EdgeSpeedAllowance = 12f

private val SettleSpring = spring(dampingRatio = 0.92f, stiffness = 121f, visibilityThreshold = 0.001f)

@Stable
class ScrollPickerState(
    initialIndex: Int,
    val lastIndex: Int,
    private val onIndexChange: (Int) -> Unit = {},
) {

    var position by mutableFloatStateOf(initialIndex.toFloat())
        private set

    val index: Int get() = position.roundToInt().coerceIn(0, lastIndex)

    var isScrolling by mutableStateOf(false)
        private set

    private val mutex = MutatorMutex()

    private var draggedTo = position

    suspend fun beginDrag() = mutex.mutate(MutatePriority.UserInput) {
        isScrolling = true
        draggedTo = withoutResistance(position)
    }

    fun dragBy(steps: Float) {
        draggedTo += steps
        scrollTo(withResistance(draggedTo))
    }

    suspend fun settle(velocity: Float) = glide((position + velocity * FlingSeconds).roundToInt(), velocity)

    suspend fun glideTo(index: Int) = glide(index, velocity = 0f)

    suspend fun follow(index: Int) {
        if (isScrolling) return
        mutex.mutate { position = index.coerceIn(0, lastIndex).toFloat() }
    }

    private suspend fun glide(index: Int, velocity: Float) = mutex.mutate {
        val target = index.coerceIn(0, lastIndex).toFloat()
        val speedLimit = abs(target - position) * EdgeSpeedPerStep + EdgeSpeedAllowance
        isScrolling = true
        try {
            animate(
                initialValue = position,
                targetValue = target,
                initialVelocity = velocity.coerceIn(-speedLimit, speedLimit),
                animationSpec = SettleSpring,
            ) { value, _ -> scrollTo(value) }
        } finally {
            isScrolling = false
        }
    }

    private fun scrollTo(newPosition: Float) {
        val before = index
        position = newPosition
        if (index != before) onIndexChange(index)
    }

    private fun withResistance(value: Float): Float = when {
        value < 0f -> value * EdgeResistance
        value > lastIndex -> lastIndex + (value - lastIndex) * EdgeResistance
        else -> value
    }

    private fun withoutResistance(value: Float): Float = when {
        value < 0f -> value / EdgeResistance
        value > lastIndex -> lastIndex + (value - lastIndex) / EdgeResistance
        else -> value
    }
}

@Composable
fun rememberScrollPickerState(index: Int, lastIndex: Int, onIndexChange: (Int) -> Unit): ScrollPickerState {
    val haptics = LocalHapticFeedback.current
    val currentOnIndexChange by rememberUpdatedState(onIndexChange)
    val state = remember(lastIndex) {
        ScrollPickerState(index, lastIndex) { newIndex ->
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            currentOnIndexChange(newIndex)
        }
    }
    LaunchedEffect(state, index) { state.follow(index) }
    return state
}

@Composable
fun Modifier.scrollPicker(
    state: ScrollPickerState,
    stepHeight: Dp,
    downIncreases: Boolean,
    label: String,
    valueText: String,
): Modifier {
    val scope = rememberCoroutineScope()
    val stepPx = with(LocalDensity.current) { stepHeight.toPx() } * if (downIncreases) 1f else -1f
    val lastIndex = state.lastIndex
    return this
        .draggable(
            state = rememberDraggableState { delta -> state.dragBy(delta / stepPx) },
            orientation = Orientation.Vertical,
            startDragImmediately = state.isScrolling,
            onDragStarted = { state.beginDrag() },
            onDragStopped = { velocity -> state.settle(velocity / stepPx) },
        )
        .semantics {
            contentDescription = label
            stateDescription = valueText
            progressBarRangeInfo =
                ProgressBarRangeInfo(state.index.toFloat(), 0f..lastIndex.toFloat(), steps = lastIndex - 1)
            setProgress { target ->
                scope.launch { state.glideTo(target.roundToInt()) }
                true
            }
        }
}
