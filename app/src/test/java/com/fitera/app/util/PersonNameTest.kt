package com.fitera.app.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class PersonNameTest {

    private val turkish = Locale.forLanguageTag("tr")

    @Test
    fun `ad nasıl yazılırsa yazılsın baş harfi büyük, gerisi küçük görünür`() {
        listOf("erdem", "Erdem", "ERDEM", "eRDEM", "ERdem").forEach { typed ->
            assertEquals(typed, "Erdem", typed.asPersonName(turkish))
        }
    }

    @Test
    fun `i ve ı Türkçe kurala göre büyür ve küçülür`() {
        assertEquals("İsmail", "ismail".asPersonName(turkish))
        assertEquals("Işıl", "ışıl".asPersonName(turkish))
        assertEquals("Işıl", "IŞIL".asPersonName(turkish))
        assertEquals("İrem", "İREM".asPersonName(turkish))
    }

    @Test
    fun `birden çok adın her biri büyük harfle başlar`() {
        assertEquals("Ayşe Nur", "ayşe nur".asPersonName(turkish))
        assertEquals("Ayşe-Nur", "AYŞE-NUR".asPersonName(turkish))
        assertEquals("O'Brien", "o'brien".asPersonName(turkish))
    }
}
