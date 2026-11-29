package com.example.pulseup.domain

import com.example.pulseup.domain.model.MINUTOS_SUENO_MINIMO
import com.example.pulseup.domain.model.formatoHora12
import com.example.pulseup.domain.model.horasParaAcostarse
import com.example.pulseup.domain.model.horasParaDespertar
import com.example.pulseup.domain.model.textoDuracionSueno
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class SuenoTest {

    private fun horas(opciones: List<com.example.pulseup.domain.model.OpcionSueno>) =
        opciones.map { formatoHora12(it.hora) }

    @Test
    fun `despertar a las 6 da 8 45 pm y 10 15 pm`() {
        val o = horasParaAcostarse(LocalTime.of(6, 0))
        assertEquals(listOf("8:45 p. m.", "10:15 p. m."), horas(o))
        assertEquals(listOf(6, 5), o.map { it.ciclos })
        assertEquals(listOf("9 h", "7 h 30 min"), o.map { textoDuracionSueno(it.minutosSueno) })
        assertEquals(listOf(false, true), o.map { it.recomendada })
    }

    @Test
    fun `otros despertares`() {
        assertEquals(listOf("10:15 p. m.", "11:45 p. m."), horas(horasParaAcostarse(LocalTime.of(7, 30))))
        assertEquals(listOf("9:45 p. m.", "11:15 p. m."), horas(horasParaAcostarse(LocalTime.of(7, 0))))
        assertEquals(listOf("2:45 a. m.", "4:15 a. m."), horas(horasParaAcostarse(LocalTime.of(12, 0))))
    }

    @Test
    fun `cruce de medianoche hacia atras`() {
        // 8:00 a. m. - 7 h 45 min = 12:15 a. m.; 8:00 a. m. - 9 h 15 min = 10:45 p. m. del día anterior
        assertEquals(listOf("10:45 p. m.", "12:15 a. m."), horas(horasParaAcostarse(LocalTime.of(8, 0))))
        // Despertar a las 12:30 a. m.: las dos opciones caen el día anterior
        assertEquals(listOf("3:15 p. m.", "4:45 p. m."), horas(horasParaAcostarse(LocalTime.of(0, 30))))
    }

    @Test
    fun `dormir ahora con la hora por parametro`() {
        // 10:30 p. m. + 15 min + 7 h 30 min = 6:15 a. m.; + 9 h = 7:45 a. m.
        val o = horasParaDespertar(LocalTime.of(22, 30))
        assertEquals(listOf("6:15 a. m.", "7:45 a. m."), horas(o))
        assertEquals(listOf(5, 6), o.map { it.ciclos })
        assertEquals(listOf(true, false), o.map { it.recomendada })
        // A mediodía no cruza la medianoche
        assertEquals(listOf("7:45 p. m.", "9:15 p. m."), horas(horasParaDespertar(LocalTime.of(12, 0))))
    }

    @Test
    fun `nunca salen opciones de menos de 7 horas`() {
        for (h in 0..23) for (m in listOf(0, 15, 30, 45)) {
            val t = LocalTime.of(h, m)
            (horasParaAcostarse(t) + horasParaDespertar(t)).forEach {
                assertTrue(it.minutosSueno >= MINUTOS_SUENO_MINIMO)
            }
        }
        // Aunque se pidan 3, 4 o 5 ciclos, solo queda la de 5 (7 h 30 min)
        assertEquals(listOf(5), horasParaAcostarse(LocalTime.of(6, 0), listOf(3, 4, 5)).map { it.ciclos })
        assertEquals(listOf(5), horasParaDespertar(LocalTime.of(23, 0), listOf(4, 5)).map { it.ciclos })
    }

    @Test
    fun `formato de 12 horas en espanol`() {
        assertEquals("12:00 a. m.", formatoHora12(LocalTime.MIDNIGHT))
        assertEquals("12:00 p. m.", formatoHora12(LocalTime.NOON))
        assertEquals("6:00 a. m.", formatoHora12(LocalTime.of(6, 0)))
        assertEquals("11:59 p. m.", formatoHora12(LocalTime.of(23, 59)))
        assertEquals("1:05 p. m.", formatoHora12(LocalTime.of(13, 5)))
    }
}
