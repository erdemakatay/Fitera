package com.fitera.app.ui.main

import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import com.fitera.app.data.model.AppTheme
import com.fitera.app.ui.theme.FiteraTheme
import kotlinx.coroutines.currentCoroutineContext
import kotlin.math.max

private const val RevealMillis = 720
private val RevealEasing = CubicBezierEasing(0.6f, 0f, 0.2f, 1f)
private const val SystemBarsShare = 0.7f
private const val OldNavigationBarScrimAlpha = 0.5f

@Composable
fun ThemeReveal(theme: AppTheme, content: @Composable () -> Unit) {
    val layer = rememberGraphicsLayer()
    val recorder = remember(layer) { ScreenRecorder(layer) }
    val state = remember(recorder) { ThemeRevealState(theme, recorder::capture) }
    LaunchedEffect(state, theme) { state.revealTo(theme) }

    SystemBarIcons(state.systemBarsTheme)
    FiteraTheme(state.theme) {
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(state) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (event.type == PointerEventType.Press) state.lastTouch = event.changes.first().position
                        }
                    }
                }
                .drawWithContent {
                    with(recorder) {
                        drawRecorded {
                            drawContent()
                            with(state) { drawOldScreen() }
                        }
                    }
                },
        ) {
            content()
        }
    }
}

@Composable
private fun SystemBarIcons(theme: AppTheme) {
    val activity = LocalActivity.current as? ComponentActivity ?: return
    LaunchedEffect(activity, theme.isDark) {
        val transparent = Color.Transparent.toArgb()
        val scrim = Color.Black.copy(alpha = OldNavigationBarScrimAlpha).toArgb()
        val style = if (theme.isDark) SystemBarStyle.dark(transparent) else SystemBarStyle.light(transparent, scrim)
        activity.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }
}

@Stable
internal class ThemeRevealState(
    initialTheme: AppTheme,
    private val captureScreen: suspend () -> ImageBitmap,
) {
    var theme by mutableStateOf(initialTheme)
        private set

    var systemBarsTheme by mutableStateOf(initialTheme)
        private set

    var oldScreen by mutableStateOf<ImageBitmap?>(null)
        private set

    var lastTouch = Offset.Unspecified

    private var origin = Offset.Unspecified
    private val progress = Animatable(1f)
    private val hole = Path()

    suspend fun revealTo(newTheme: AppTheme) {
        if (currentCoroutineContext()[MotionDurationScale]?.scaleFactor == 0f) {
            theme = newTheme
        } else if (newTheme != theme) {
            oldScreen = captureScreen()
            origin = lastTouch
            progress.snapTo(0f)
            theme = newTheme
            repeat(2) { withFrameNanos {} }
        }
        if (oldScreen != null) {
            progress.animateTo(1f, tween(RevealMillis, easing = RevealEasing)) {
                if (value >= SystemBarsShare) systemBarsTheme = newTheme
            }
        }
        systemBarsTheme = newTheme
        oldScreen = null
    }

    fun DrawScope.drawOldScreen() {
        val screen = oldScreen ?: return
        val center = if (origin.isSpecified) origin else size.center
        hole.rewind()
        hole.addOval(Rect(center, radius = farthestCornerDistance(center, size) * progress.value))
        clipPath(hole, ClipOp.Difference) { drawImage(screen) }
    }
}

internal fun farthestCornerDistance(origin: Offset, size: Size): Float =
    Offset(x = max(origin.x, size.width - origin.x), y = max(origin.y, size.height - origin.y)).getDistance()

private class ScreenRecorder(private val layer: GraphicsLayer) {

    private var isRecording by mutableStateOf(false)

    suspend fun capture(): ImageBitmap {
        isRecording = true
        try {
            repeat(2) { withFrameNanos {} }
        } finally {
            isRecording = false
        }
        return layer.toImageBitmap()
    }

    fun ContentDrawScope.drawRecorded(draw: ContentDrawScope.() -> Unit) {
        if (!isRecording) return draw()
        layer.record { this@drawRecorded.draw() }
        drawLayer(layer)
    }
}
