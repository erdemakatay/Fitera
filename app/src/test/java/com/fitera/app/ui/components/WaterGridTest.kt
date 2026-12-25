package com.fitera.app.ui.components

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WaterGridTest {

    @Test
    fun `görseldeki yükseklikte her sıra 100 ml'dir`() {
        val grid = grid(height = 314f)

        assertEquals(WaterRows, grid.rows)
        assertEquals(1f, grid.rowsPerLevel, 0f)
    }

    @Test
    fun `kart uzayınca noktaların arası açılmaz, sıra eklenir`() {
        val grids = listOf(314f, 360f, 398f, 460f, 700f).map(::grid)

        assertEquals(listOf(25, 31, 35, 43, 71), grids.map { it.rows })
        assertTrue(grids.all { it.y(0) - it.y(1) in 8f..8.6f })
    }

    @Test
    fun `en üst sıra her boyda aynı yerdedir`() {
        listOf(314f, 398f, 700f).map(::grid).forEach { grid ->
            assertEquals(105f, grid.y(grid.rows - 1), 0.01f)
        }
    }

    @Test
    fun `depo dolunca bütün sıralar yanar`() {
        val grid = grid(height = 398f)

        assertEquals(grid.rows.toFloat(), WaterRows * grid.rowsPerLevel, 0.001f)
    }

    private fun grid(height: Float) = WaterGrid(Size(width = 149f, height = height), textGrowth = 0.dp, Density(1f))
}
