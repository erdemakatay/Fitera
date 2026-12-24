package com.fitera.app.ui.components

import com.fitera.app.data.model.BodyArea
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val Female = 0f
private const val Male = 1f

class BodyAreasTest {

    @Test
    fun `her bölge iki bedende de sağından ve solundan seçilir`() {
        for (maleness in listOf(Female, Male)) {
            for (area in BodyArea.entries) {
                val x = area.spot.x(maleness)
                assertEquals(area, bodyAreaAt(x, area.spot.y, maleness))
                assertEquals(area, bodyAreaAt(-x, area.spot.y, maleness))
            }
        }
    }

    @Test
    fun `bölgenin biraz yanına dokunmak da onu seçer`() {
        val knee = BodyArea.KNEE.spot

        assertEquals(BodyArea.KNEE, bodyAreaAt(knee.x(Female) + 0.03f, knee.y + 0.03f, Female))
    }

    @Test
    fun `bölgelerden uzağa dokunmak bölge seçmez`() {
        assertNull(bodyAreaAt(x = 0.45f, y = 0.5f, maleness = Female))
        assertNull(bodyAreaAt(x = 0f, y = 0.95f, maleness = Female))
    }

    @Test
    fun `omuz noktası erkek bedende daha dışarıdadır`() {
        assertTrue(BodyArea.SHOULDER.spot.x(Male) > BodyArea.SHOULDER.spot.x(Female))
    }
}
