package com.fitera.app.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier

private const val MoveMillis = 660
private const val MoveDelayMillis = 30
private const val OldContentFadeMillis = 150
private val MoveEasing = CubicBezierEasing(0.22f, 0.9f, 0.2f, 1f)
private val Move = BoundsTransform { _, _ -> tween(MoveMillis, MoveDelayMillis, MoveEasing) }

private val LocalSharedTransitionScope = staticCompositionLocalOf<SharedTransitionScope?> { null }
private val LocalScreenVisibilityScope = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

enum class SharedPart { WORKOUT_CARD, WORKOUT_BUTTON }

@Composable
fun SharedPartsLayout(content: @Composable () -> Unit) {
    SharedTransitionLayout(Modifier.background(MaterialTheme.colorScheme.background)) {
        CompositionLocalProvider(LocalSharedTransitionScope provides this, content = content)
    }
}

@Composable
fun AnimatedVisibilityScope.SharingScreen(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalScreenVisibilityScope provides this, content = content)
}

@Composable
fun Modifier.sharedPart(part: SharedPart, isEnabled: Boolean = true): Modifier {
    val transition = LocalSharedTransitionScope.current
    val screen = LocalScreenVisibilityScope.current
    if (transition == null || screen == null || !isEnabled) return this
    val isLeaving = screen.transition.targetState == EnterExitState.PostExit
    return with(transition) {
        this@sharedPart.sharedBounds(
            sharedContentState = rememberSharedContentState(part),
            animatedVisibilityScope = screen,
            enter = EnterTransition.None,
            exit = fadeOut(tween(OldContentFadeMillis)),
            boundsTransform = Move,
            resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
            zIndexInOverlay = if (isLeaving) 1f else 0f,
        )
    }
}

@Composable
fun Modifier.finalSizeInTransition(): Modifier {
    val transition = LocalSharedTransitionScope.current ?: return this
    return with(transition) { this@finalSizeInTransition.skipToLookaheadSize() }
}

@Composable
fun Modifier.screenEntrance(enter: EnterTransition): Modifier {
    val screen = LocalScreenVisibilityScope.current ?: return this
    return with(screen) { this@screenEntrance.animateEnterExit(enter = enter, exit = ExitTransition.None) }
}
