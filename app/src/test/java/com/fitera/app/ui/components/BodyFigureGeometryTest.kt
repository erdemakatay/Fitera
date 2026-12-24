package com.fitera.app.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

private const val Female = 0f
private const val Male = 1f
private const val Shoulder = 0.21f
private const val Waist = 0.4f
private const val Calf = 0.82f
private const val Tolerance = 0.0001f

class BodyFigureGeometryTest {

    private val geometry = BodyFigureGeometry()

    @Test
    fun `eğri verilen noktalardan geçer ve aralarında taşmaz`() {
        val curve = MonotoneCurve(floatArrayOf(0f, 0f, 0.2f, 1f, 0.4f, 1f, 1f, 0.5f))

        assertEquals(0f, curve.at(0f), Tolerance)
        assertEquals(1f, curve.at(0.2f), Tolerance)
        assertEquals(0.5f, curve.at(1f), Tolerance)
        for (i in 0..100) {
            val value = curve.at(i / 100f)
            assertTrue("$i: $value", value >= -Tolerance && value <= 1f + Tolerance)
        }
    }

    @Test
    fun `eğri aralığının dışında sıfırdır, istenirse uç değerini korur`() {
        val curve = MonotoneCurve(floatArrayOf(0.2f, 3f, 0.6f, 5f))

        assertEquals(0f, curve.at(0.1f), Tolerance)
        assertEquals(0f, curve.at(0.7f), Tolerance)
        assertEquals(3f, curve.at(0.1f, keepEnds = true), Tolerance)
        assertEquals(5f, curve.at(0.7f, keepEnds = true), Tolerance)
    }

    @Test
    fun `figürün sağı ve solu aynıdır`() {
        geometry.shape(maleness = 0.3f, mass = 0.4f)

        val dots = (0 until geometry.dotCount).map { cell(geometry.dotX[it], geometry.dotY[it]) }.toSet()
        assertTrue(dots.size > 1000)
        for (i in 0 until geometry.dotCount) {
            assertTrue(cell(-geometry.dotX[i], geometry.dotY[i]) in dots)
        }
    }

    @Test
    fun `erkek bedenin omuzları kadın bedeninkinden geniştir`() {
        geometry.shape(Female, mass = 0f)
        val female = halfWidthAt(Shoulder)
        geometry.shape(Male, mass = 0f)

        assertTrue(halfWidthAt(Shoulder) > female * 1.1f)
    }

    @Test
    fun `kütle arttıkça bel genişler, azaldıkça incelir`() {
        for (maleness in listOf(Female, Male)) {
            val waists = listOf(-0.2f, 0f, 0.4f, 0.8f).map { mass ->
                geometry.shape(maleness, mass)
                torsoHalfWidthAt(Waist)
            }
            assertEquals(waists.sorted(), waists)
            assertEquals(waists.size, waists.toSet().size)
        }
    }

    @Test
    fun `en ağır beden ızgaranın içinde kalır`() {
        for (maleness in listOf(Female, Male)) {
            geometry.shape(maleness, mass = 1f)

            val widest = (0 until geometry.dotCount).maxOf { abs(geometry.dotX[it]) }
            assertTrue("$widest", widest < BodyFigureHalfColumns * BodyFigureColumnPitch)
        }
    }

    @Test
    fun `tarama çizgisinin üstü yeni, altı eski bedendir`() {
        geometry.shape(Female, mass = 0f)
        val femaleCalf = halfWidthAt(Calf)
        geometry.shape(Male, mass = 0f)
        val maleShoulder = halfWidthAt(Shoulder)
        val maleCalf = halfWidthAt(Calf)

        geometry.shapeSweep(from = Female, to = Male, front = 0.5f, mass = 0f)

        assertTrue(maleCalf > femaleCalf)
        assertEquals(maleShoulder, halfWidthAt(Shoulder), Tolerance)
        assertEquals(femaleCalf, halfWidthAt(Calf), Tolerance)
    }

    @Test
    fun `nokta büyüklüğü ve vurgu payı 0 ile 1 arasındadır`() {
        geometry.shape(Male, mass = 0.3f)
        geometry.light(sway = 0.16f)

        assertTrue(geometry.dotCount > 0)
        for (i in 0 until geometry.dotCount) {
            assertTrue(geometry.dotSize[i] in 0f..1f)
            assertTrue(geometry.dotAccent[i] in 0f..1f)
        }
    }

    @Test
    fun `ışık kayınca noktalar yerinde kalır, büyüklükleri değişir`() {
        geometry.shape(Female, mass = 0f)
        geometry.light(sway = -0.16f)
        val x = geometry.dotX.copyOf(geometry.dotCount)
        val size = geometry.dotSize.copyOf(geometry.dotCount)

        geometry.light(sway = 0.16f)

        assertTrue(x.isNotEmpty())
        assertTrue(x.contentEquals(geometry.dotX.copyOf(geometry.dotCount)))
        assertTrue(!size.contentEquals(geometry.dotSize.copyOf(geometry.dotCount)))
    }

    private fun cell(x: Float, y: Float): Pair<Int, Int> =
        Math.round(x / BodyFigureColumnPitch * 2f) to Math.round(y * BodyFigureRows * 2f)

    private fun rowAt(y: Float): List<Float> {
        val row = (y * BodyFigureRows).toInt()
        return (0 until geometry.dotCount)
            .filter { (geometry.dotY[it] * BodyFigureRows).toInt() == row }
            .map { geometry.dotX[it] }
            .sorted()
    }

    private fun halfWidthAt(y: Float): Float = rowAt(y).maxOf { it }

    private fun torsoHalfWidthAt(y: Float): Float {
        val right = rowAt(y).filter { it >= 0f }
        val gap = right.zipWithNext().indexOfFirst { (a, b) -> b - a > BodyFigureColumnPitch * 1.5f }
        return if (gap < 0) right.last() else right[gap]
    }
}
