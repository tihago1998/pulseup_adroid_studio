package com.example.pulseup.domain

import com.example.pulseup.domain.model.CONSEJOS_SUENO
import com.example.pulseup.domain.model.CategoriaEnlace
import com.example.pulseup.domain.model.ENLACES_ENTRENAMIENTO
import com.example.pulseup.domain.model.enlacesDe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EnlacesEntrenamientoTest {

    @Test
    fun `cada categoria devuelve sus 2 elementos`() {
        CategoriaEnlace.entries.forEach { c ->
            val lista = enlacesDe(c)
            assertEquals(2, lista.size)
            assertTrue(lista.all { it.categoria == c })
        }
        assertEquals(listOf("BUFF Academy", "Angel Franquines"), enlacesDe(CategoriaEnlace.CALISTENIA).map { it.nombre })
        assertEquals(listOf("Gym Topz", "ATHLEAN-X en Español"), enlacesDe(CategoriaEnlace.GIMNASIO).map { it.nombre })
        assertEquals(listOf("Fausto Murillo", "Fisio andTherapies"), enlacesDe(CategoriaEnlace.EN_CASA).map { it.nombre })
    }

    @Test
    fun `ninguna categoria queda vacia y solo hay tres`() {
        assertEquals(listOf("Calistenia", "Gimnasio", "En casa"), CategoriaEnlace.entries.map { it.nombre })
        CategoriaEnlace.entries.forEach { assertTrue(enlacesDe(it).isNotEmpty()) }
        assertEquals(6, ENLACES_ENTRENAMIENTO.size)
    }

    @Test
    fun `todas las urls son de youtube con https`() {
        ENLACES_ENTRENAMIENTO.forEach { assertTrue(it.url, it.url.startsWith("https://www.youtube.com/")) }
    }

    @Test
    fun `hay 8 consejos para dormir mejor`() {
        assertEquals(8, CONSEJOS_SUENO.size)
        assertEquals("Horario regular", CONSEJOS_SUENO.first().titulo)
        assertEquals("Siestas", CONSEJOS_SUENO.last().titulo)
    }
}
