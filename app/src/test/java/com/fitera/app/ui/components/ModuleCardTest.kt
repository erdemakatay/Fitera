package com.fitera.app.ui.components

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class ModuleCardTest {

    @Test
    fun `görseldeki kartta grafik 62 dp'dir`() {
        assertEquals(62f, chartSize(cardWidth = 206.dp, cardHeight = 98.dp, fontScale = 1f).value, 0.01f)
    }

    @Test
    fun `kart uzadıkça grafik de büyür`() {
        assertEquals(72f, chartSize(cardWidth = 230.dp, cardHeight = 108.dp, fontScale = 1f).value, 0.01f)
        assertEquals(84f, chartSize(cardWidth = 230.dp, cardHeight = 120.dp, fontScale = 1f).value, 0.01f)
    }

    @Test
    fun `grafik yazıya ayrılan yere girmez`() {
        assertEquals(81.6f, chartSize(cardWidth = 218.6.dp, cardHeight = 200.dp, fontScale = 1f).value, 0.01f)
        assertEquals(62f, chartSize(cardWidth = 188.dp, cardHeight = 200.dp, fontScale = 1f).value, 0.01f)
        assertEquals(62f, chartSize(cardWidth = 218.6.dp, cardHeight = 200.dp, fontScale = 1.5f).value, 0.01f)
    }
}
