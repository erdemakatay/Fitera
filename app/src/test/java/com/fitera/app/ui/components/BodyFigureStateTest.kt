package com.fitera.app.ui.components

import androidx.compose.ui.MotionDurationScale
import com.fitera.app.testing.frameClock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val Female = 0f
private const val Male = 1f
private const val Tolerance = 0.0001f

@OptIn(ExperimentalCoroutinesApi::class)
class BodyFigureStateTest {

    @Test
    fun `seçim yokken beden iki beden arasında gidip gelir`() = runTest {
        val state = BodyFigureState(maleness = null)
        backgroundScope.launch(frameClock()) { state.runClock() }

        val seen = List(100) {
            advanceTimeBy(100)
            state.maleness
        }

        assertTrue(seen.max() > 0.9f)
        assertTrue(seen.min() < 0.1f)
    }

    @Test
    fun `sürükleyince gidip gelme durur, beden iki uç arasında kalır`() = runTest {
        val state = BodyFigureState(maleness = null)
        backgroundScope.launch(frameClock()) { state.runClock() }
        advanceTimeBy(500)

        state.dragTo(0.3f)
        advanceTimeBy(500)
        assertEquals(0.3f, state.maleness, Tolerance)

        state.dragTo(1.4f)
        assertEquals(Male, state.maleness, Tolerance)
    }

    @Test
    fun `bırakınca seçilen bedene oturur`() = runTest {
        val state = BodyFigureState(maleness = Female)
        state.dragTo(0.7f)

        withContext(frameClock()) { state.settleAt(Male) }

        assertEquals(Male, state.maleness, Tolerance)
    }

    @Test
    fun `tarama bitince beden yeni cinsiyettedir ve çizgi kalkar`() = runTest {
        val state = BodyFigureState(maleness = Female)
        val clock = frameClock()

        val scan = launch(clock) { state.scanTo(Male) }
        advanceTimeBy(400)
        assertTrue(state.isScanning)

        scan.join()
        assertFalse(state.isScanning)
        assertEquals(Male, state.maleness, Tolerance)
    }

    @Test
    fun `yarıda kesilen tarama çizgi bırakmaz`() = runTest {
        val state = BodyFigureState(maleness = Female)
        val scan = launch(frameClock()) { state.scanTo(Male) }
        advanceTimeBy(400)
        assertTrue(state.isScanning)

        scan.cancel()
        advanceTimeBy(1)

        assertFalse(state.isScanning)
        assertEquals(Male, state.maleness, Tolerance)
    }

    @Test
    fun `tarama sürerken sürüklemek taramayı bitirir`() = runTest {
        val state = BodyFigureState(maleness = Female)
        val scan = launch(frameClock()) { state.scanTo(Male) }
        advanceTimeBy(400)

        state.dragTo(0.3f)
        advanceTimeBy(100)

        assertTrue(scan.isCancelled)
        assertFalse(state.isScanning)
        assertEquals(0.3f, state.maleness, Tolerance)
    }

    @Test
    fun `sistem animasyonları kapalıysa boştaki beden kıpırdamaz`() = runTest {
        val state = BodyFigureState(maleness = null)
        val noMotion = object : MotionDurationScale {
            override val scaleFactor = 0f
        }
        backgroundScope.launch(frameClock() + noMotion) { state.runClock() }

        advanceTimeBy(3000)

        assertEquals(0.5f, state.maleness, Tolerance)
    }
}
