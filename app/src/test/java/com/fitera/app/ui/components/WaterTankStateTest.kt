package com.fitera.app.ui.components

import androidx.compose.ui.MotionDurationScale
import com.fitera.app.testing.frameClock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val FrameSeconds = 1 / 60f

class WaterTankStateTest {

    private val added = mutableListOf<Int>()
    private var waterMl = 0
    private val tank: WaterTankState = WaterTankState(goalMl = 2_500, onAdd = ::add).apply {
        resize(columns = 14, spoutColumn = 11, spoutRow = 30f)
    }

    @Test
    fun `dokununca bir bardak eklenir, su yüzeye düşünce seviye yükselir`() {
        press(seconds = 0.08f)
        assertEquals(listOf(200), added)

        play(seconds = 0.1f)
        assertEquals(0f, tank.level, 0f)

        play(seconds = 4f)
        assertEquals(2f, tank.level, 0f)
    }

    @Test
    fun `basılı tutunca su akmaya devam eder`() {
        press(seconds = 3f)
        val whilePressed = added.sum()
        play(seconds = 4f)

        assertTrue("eklenen $whilePressed", whilePressed in 2_000..4_000)
        assertTrue(added.all { it == 100 })
        assertEquals(whilePressed, added.sum())
    }

    @Test
    fun `her basış en az bir bardak ekler`() {
        listOf(0.01f, 0.1f, 0.25f, 0.27f, 0.35f, 0.5f, 0.6f, 0.7f).forEach { seconds ->
            added.clear()

            press(seconds)
            play(seconds = 1f)

            assertEquals("$seconds sn", 200, added.sum())
        }
    }

    @Test
    fun `kaydırmaya dönen dokunuş su eklemez`() {
        tank.press()
        play(seconds = 0.1f)
        tank.cancel()
        play(seconds = 1f)

        assertEquals(emptyList<Int>(), added)
    }

    @Test
    fun `akarken kesilen basış bardağı tamamlar`() {
        tank.press()
        play(seconds = 0.4f)
        assertTrue(tank.isPouring)
        tank.cancel()
        play(seconds = 4f)

        assertEquals(200, added.sum())
        assertEquals(2f, tank.level, 0f)
    }

    @Test
    fun `miktar dışarıdan değişince seviye ona iner ya da çıkar`() {
        tank.follow(waterMl = 1_200)
        play(seconds = 4f)
        assertEquals(12f, tank.level, 0f)

        tank.follow(waterMl = 0)
        play(seconds = 4f)
        assertEquals(0f, tank.level, 0f)
    }

    @Test
    fun `hedef aşılınca depo dolu kalır`() {
        tank.follow(waterMl = 4_000)
        play(seconds = 4f)

        assertEquals(25f, tank.level, 0f)
    }

    @Test
    fun `su yüzeye çarpınca dalga yapar, sonra durulur`() {
        press(seconds = 0.08f)
        val surfaces = List(60) {
            play(FrameSeconds)
            tank.surfaceAt(11f) - tank.level
        }

        assertTrue("dalga ${surfaces.min()}", surfaces.min() < -0.2f)
        play(seconds = 4f)
        assertEquals(tank.level, tank.surfaceAt(11f), 0f)
        assertFalse(tank.isMoving)
    }

    @Test
    fun `akan su artının altındaki sütunda görünür`() {
        press(seconds = 0.08f)

        val flows = List(20) {
            play(FrameSeconds)
            tank.flowAt(column = 11f, row = 20f)
        }

        assertEquals(1f, flows.max(), 0f)
        assertEquals(0f, flows.last(), 0f)
        assertEquals(0f, tank.flowAt(column = 5f, row = 20f), 0f)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `kare saati dokununca çalışır`() = runTest {
        backgroundScope.launch(frameClock()) { tank.runClock() }

        tank.addGlass()
        advanceTimeBy(4_000)

        assertEquals(listOf(200), added)
        assertEquals(2f, tank.level, 0f)
        assertFalse(tank.isMoving)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `animasyonlar kapalıyken su düşmeden yerine oturur`() = runTest {
        val still = object : MotionDurationScale {
            override val scaleFactor = 0f
        }
        backgroundScope.launch(frameClock() + still) { tank.runClock() }
        advanceTimeBy(50)

        tank.addGlass()
        advanceTimeBy(50)

        assertEquals(2f, tank.level, 0f)
        assertEquals(2f, tank.surfaceAt(11f), 0f)
        assertEquals(0f, tank.flowAt(column = 11f, row = 20f), 0f)
        assertFalse(tank.isMoving)
    }

    private fun add(ml: Int) {
        added += ml
        waterMl += ml
        tank.follow(waterMl)
    }

    private fun press(seconds: Float) {
        tank.press()
        play(seconds)
        tank.release()
    }

    private fun play(seconds: Float) {
        var left = seconds
        while (left > 0f) {
            tank.step(minOf(left, FrameSeconds))
            left -= FrameSeconds
        }
    }
}
