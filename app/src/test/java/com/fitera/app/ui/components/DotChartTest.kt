package com.fitera.app.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2

class DotChartTest {

    @Test
    fun `adım merdiveni her sütunda bir nokta yükselir`() {
        val columns = DotChartShape.STAIRS.dots.groupBy { it.x }.toSortedMap().values

        assertEquals((1..9).toList(), columns.map { it.size })
    }

    @Test
    fun `adım merdiveni soldan sağa dolar`() {
        val columns = DotChartShape.STAIRS.dots.map { it.x }

        assertEquals(45, columns.size)
        assertEquals(columns.sorted(), columns)
    }

    @Test
    fun `öğün tabağı tepeden saat yönünde dolar`() {
        val dots = DotChartShape.PLATE.dots
        val angles = dots.map { (atan2(it.x, -it.y) + 2 * PI) % (2 * PI) }

        assertEquals(53, dots.size)
        assertEquals(0.0, angles.first(), 0.001)
        assertTrue(angles.zipWithNext().all { (previous, next) -> next >= previous - 0.001 })
    }

    @Test
    fun `uyku ayı bir dairedir ve sağdan sola dolar`() {
        val dots = DotChartShape.MOON.dots

        assertEquals(73, dots.size)
        assertTrue(dots.all { it.getDistance() <= 30f })
        assertTrue(dots.first().x > 20f)
        assertTrue(dots.last().x < -20f)
    }

    @Test
    fun `grafikler ortalıdır`() {
        DotChartShape.entries.forEach { shape ->
            val horizontal = shape.dots.minOf { it.x } + shape.dots.maxOf { it.x }
            val vertical = shape.dots.minOf { it.y } + shape.dots.maxOf { it.y }

            assertTrue("$shape yatay $horizontal", abs(horizontal) < 1f)
            assertTrue("$shape dikey $vertical", abs(vertical) < 1f)
        }
    }

    @Test
    fun `yanan nokta sayısı hedefin oranıdır`() {
        assertEquals(28, litDotCount(DotChartShape.STAIRS.dots.size, fraction = 6_240 / 10_000f))
        assertEquals(29, litDotCount(DotChartShape.PLATE.dots.size, fraction = 1_240 / 2_300f))
        assertEquals(53, litDotCount(DotChartShape.MOON.dots.size, fraction = 348 / 480f))
        assertEquals(0, litDotCount(45, fraction = 0f))
        assertEquals(45, litDotCount(45, fraction = 1f))
    }
}
