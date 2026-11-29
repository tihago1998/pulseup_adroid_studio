package com.example.pulseup.domain

import com.example.pulseup.domain.model.FRASES_DEL_DIA
import com.example.pulseup.domain.model.fraseDelDia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class FraseDelDiaTest {

    @Test
    fun `la misma fecha da la misma frase`() {
        val dia = LocalDate.of(2026, 11, 29)
        assertEquals(fraseDelDia(dia), fraseDelDia(LocalDate.of(2026, 11, 29)))
    }

    @Test
    fun `dias consecutivos dan frases distintas y en orden`() {
        val inicio = LocalDate.of(2026, 11, 29)
        val i = FRASES_DEL_DIA.indexOf(fraseDelDia(inicio))
        for (n in 1L..30L) {
            val ayer = fraseDelDia(inicio.plusDays(n - 1))
            val hoy = fraseDelDia(inicio.plusDays(n))
            assertNotEquals(ayer, hoy)
            assertEquals(FRASES_DEL_DIA[((i + n) % 10).toInt()], hoy)
        }
    }

    @Test
    fun `vuelve al inicio despues de 10 dias y pasa por las 10`() {
        val inicio = LocalDate.of(2026, 1, 1)
        assertEquals(fraseDelDia(inicio), fraseDelDia(inicio.plusDays(10)))
        assertEquals(FRASES_DEL_DIA.toSet(), (0L until 10L).map { fraseDelDia(inicio.plusDays(it)) }.toSet())
    }

    @Test
    fun `fin de año y bisiestos no rompen el orden`() {
        val pares = listOf(
            LocalDate.of(2026, 12, 31) to LocalDate.of(2027, 1, 1),
            LocalDate.of(2028, 2, 28) to LocalDate.of(2028, 2, 29), // bisiesto
            LocalDate.of(2028, 2, 29) to LocalDate.of(2028, 3, 1),
            LocalDate.of(2028, 12, 31) to LocalDate.of(2029, 1, 1)
        )
        pares.forEach { (a, b) ->
            val ia = FRASES_DEL_DIA.indexOf(fraseDelDia(a))
            assertEquals("$a -> $b", FRASES_DEL_DIA[(ia + 1) % 10], fraseDelDia(b))
        }
    }

    @Test
    fun `fechas limite no fallan`() {
        listOf(LocalDate.of(1970, 1, 1), LocalDate.of(1969, 12, 31), LocalDate.of(1900, 1, 1), LocalDate.of(2100, 12, 31),
            LocalDate.MIN, LocalDate.MAX).forEach { fraseDelDia(it) }
        assertEquals(FRASES_DEL_DIA[0], fraseDelDia(LocalDate.of(1970, 1, 1)))
        assertEquals(FRASES_DEL_DIA[9], fraseDelDia(LocalDate.of(1969, 12, 31)))
    }

    @Test
    fun `la lista tiene 10 frases con autor y ninguna pasa de 75 caracteres`() {
        assertEquals(10, FRASES_DEL_DIA.size)
        FRASES_DEL_DIA.forEach {
            assertTrue("autor vacío en '${it.texto}'", it.autor.isNotBlank())
            assertTrue("'${it.texto}' tiene ${it.texto.length} caracteres", it.texto.length <= 75)
            assertTrue(it.texto.isNotBlank())
        }
        assertEquals(10, FRASES_DEL_DIA.map { it.texto }.toSet().size)
    }

    @Test
    fun `textos exactos de la primera y la ultima`() {
        assertEquals("Todo vale la pena si el alma no es pequeña.", FRASES_DEL_DIA[0].texto)
        assertEquals("Fernando Pessoa", FRASES_DEL_DIA[0].autor)
        assertEquals("La vida es sueño, y los sueños, sueños son.", FRASES_DEL_DIA[9].texto)
        assertEquals("Pedro Calderón de la Barca", FRASES_DEL_DIA[9].autor)
    }
}
