package com.fitera.app.ui.components

import com.fitera.app.testing.frameClock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val Tolerance = 0.0001f

@OptIn(ExperimentalCoroutinesApi::class)
class ScrollPickerStateTest {

    @Test
    fun `sürükleme değeri adım adım değiştirir`() = runTest {
        val state = ScrollPickerState(initialIndex = 10, lastIndex = 100)

        state.beginDrag()
        state.dragBy(1.6f)
        state.dragBy(0.8f)

        assertEquals(12.4f, state.position, Tolerance)
        assertEquals(12, state.index)
    }

    @Test
    fun `uçlarda lastik gibi direnir ve değer aralıkta kalır`() = runTest {
        val state = ScrollPickerState(initialIndex = 0, lastIndex = 6)

        state.beginDrag()
        state.dragBy(-10f)
        assertEquals(-3f, state.position, Tolerance)
        assertEquals(0, state.index)

        state.dragBy(26f)
        assertEquals(9f, state.position, Tolerance)
        assertEquals(6, state.index)
    }

    @Test
    fun `bırakınca en yakın değere oturur`() = runTest {
        val state = ScrollPickerState(initialIndex = 10, lastIndex = 100)
        state.beginDrag()
        state.dragBy(2.4f)

        withContext(frameClock()) { state.settle(velocity = 0f) }

        assertEquals(12f, state.position, Tolerance)
    }

    @Test
    fun `fırlatınca hız kadar ileri gider`() = runTest {
        val state = ScrollPickerState(initialIndex = 10, lastIndex = 100)

        withContext(frameClock()) { state.settle(velocity = 40f) }

        assertEquals(20f, state.position, Tolerance)
    }

    @Test
    fun `uca doğru fırlatınca uçta durur ve belirgin taşmaz`() = runTest {
        val state = ScrollPickerState(initialIndex = 95, lastIndex = 100)
        val clock = frameClock()

        val fling = launch(clock) { state.settle(velocity = 1000f) }
        var farthest = 0f
        while (fling.isActive) {
            advanceTimeBy(8)
            farthest = maxOf(farthest, state.position)
        }

        assertEquals(100f, state.position, Tolerance)
        assertTrue("$farthest", farthest < 101f)
    }

    @Test
    fun `yeni sürükleme süren oturmayı keser`() = runTest {
        val state = ScrollPickerState(initialIndex = 10, lastIndex = 100)
        val clock = frameClock()
        val fling = launch(clock) { state.settle(velocity = 200f) }
        advanceTimeBy(100)

        state.beginDrag()
        val held = state.position
        advanceTimeBy(500)

        assertTrue(fling.isCancelled)
        assertTrue(held > 10f && held < 58f)
        assertEquals(held, state.position, Tolerance)
    }

    @Test
    fun `verilen değere kayarak gider, aralığın dışına çıkmaz`() = runTest {
        val state = ScrollPickerState(initialIndex = 3, lastIndex = 6)

        withContext(frameClock()) { state.glideTo(9) }

        assertEquals(6f, state.position, Tolerance)
    }

    @Test
    fun `kaydırırken geçilen her değeri bir kez bildirir`() = runTest {
        val reported = mutableListOf<Int>()
        val state = ScrollPickerState(initialIndex = 10, lastIndex = 100) { reported += it }

        state.beginDrag()
        state.dragBy(0.4f)
        state.dragBy(0.4f)
        state.dragBy(0.3f)
        state.dragBy(-1f)

        assertEquals(listOf(11, 10), reported)
    }

    @Test
    fun `dışarıdan verilen değere hemen geçer, bunu bildirmez`() = runTest {
        val reported = mutableListOf<Int>()
        val state = ScrollPickerState(initialIndex = 3, lastIndex = 110) { reported += it }

        state.follow(55)

        assertEquals(55f, state.position, Tolerance)
        assertEquals(55, state.index)
        assertTrue(reported.isEmpty())
    }

    @Test
    fun `kaydırma sürerken dışarıdan verilen değeri yok sayar`() = runTest {
        val state = ScrollPickerState(initialIndex = 10, lastIndex = 100)
        val clock = frameClock()

        state.beginDrag()
        state.dragBy(3f)
        state.follow(10)
        assertEquals(13, state.index)

        val settling = launch(clock) { state.settle(velocity = 40f) }
        advanceTimeBy(50)
        state.follow(10)
        settling.join()
        assertEquals(23, state.index)

        state.follow(10)
        assertEquals(10, state.index)
    }
}
