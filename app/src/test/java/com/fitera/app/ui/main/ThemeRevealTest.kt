package com.fitera.app.ui.main

import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.colorspace.ColorSpace
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import com.fitera.app.data.model.AppTheme
import com.fitera.app.testing.frameClock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ThemeRevealTest {

    private val capturedThemes = mutableListOf<AppTheme>()
    private val state: ThemeRevealState = ThemeRevealState(AppTheme.ONYX) {
        capturedThemes += currentTheme()
        BlankImage
    }

    private fun currentTheme(): AppTheme = state.theme

    @Test
    fun `eski ekranın görüntüsü tema değişmeden alınır ve geçiş bitince bırakılır`() = runTest {
        withContext(frameClock()) { state.revealTo(AppTheme.KUM) }

        assertEquals(listOf(AppTheme.ONYX), capturedThemes)
        assertEquals(AppTheme.KUM, state.theme)
        assertEquals(AppTheme.KUM, state.systemBarsTheme)
        assertNull(state.oldScreen)
    }

    @Test
    fun `sistem çubukları daire onlara ulaşana kadar eski temada kalır`() = runTest {
        val reveal = launch(frameClock()) { state.revealTo(AppTheme.KUM) }

        advanceTimeBy(150)
        assertEquals(AppTheme.KUM, state.theme)
        assertEquals(AppTheme.ONYX, state.systemBarsTheme)

        reveal.join()
        assertEquals(AppTheme.KUM, state.systemBarsTheme)
    }

    @Test
    fun `animasyonlar kapalıyken tema görüntü alınmadan değişir`() = runTest {
        withContext(frameClock() + NoMotion) { state.revealTo(AppTheme.KUM) }

        assertTrue(capturedThemes.isEmpty())
        assertEquals(AppTheme.KUM, state.theme)
        assertEquals(AppTheme.KUM, state.systemBarsTheme)
        assertNull(state.oldScreen)
    }

    @Test
    fun `yarıda kalan geçişten sonra eski görüntü ekranda kalmaz`() = runTest {
        val clock = frameClock()
        for (interruptedAt in listOf(1L, 40L, 300L)) {
            for (next in listOf(AppTheme.KUM, AppTheme.GRAFIT, AppTheme.ONYX)) {
                val state = ThemeRevealState(AppTheme.ONYX) { BlankImage }
                val interrupted = launch(clock) { state.revealTo(AppTheme.KUM) }
                advanceTimeBy(interruptedAt)
                assertNotNull(state.oldScreen)
                interrupted.cancelAndJoin()

                withContext(clock) { state.revealTo(next) }

                assertEquals(next, state.theme)
                assertEquals(next, state.systemBarsTheme)
                assertNull(state.oldScreen)
            }
        }
    }

    @Test
    fun `daire en uzak köşeye kadar büyür`() {
        val screen = Size(width = 300f, height = 400f)

        assertEquals(500f, farthestCornerDistance(Offset.Zero, screen), 0.01f)
        assertEquals(500f, farthestCornerDistance(Offset(300f, 400f), screen), 0.01f)
        assertEquals(250f, farthestCornerDistance(Offset(150f, 200f), screen), 0.01f)
    }
}

private object NoMotion : MotionDurationScale {
    override val scaleFactor = 0f
}

private object BlankImage : ImageBitmap {
    override val width = 1
    override val height = 1
    override val colorSpace: ColorSpace = ColorSpaces.Srgb
    override val hasAlpha = false
    override val config = ImageBitmapConfig.Argb8888

    override fun readPixels(
        buffer: IntArray,
        startX: Int,
        startY: Int,
        width: Int,
        height: Int,
        bufferOffset: Int,
        stride: Int,
    ) = Unit

    override fun prepareToDraw() = Unit
}
