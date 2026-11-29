package com.example.pulseup.domain

import com.example.pulseup.domain.model.ERROR_CORREO_FORMATO
import com.example.pulseup.domain.model.ERROR_CORREO_LARGO
import com.example.pulseup.domain.model.ERROR_CORREO_VACIO
import com.example.pulseup.domain.model.normalizarCorreo
import com.example.pulseup.domain.model.validarCorreo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacionCorreoTest {

    @Test
    fun `correos validos`() {
        listOf("ana@correo.com", "a@b.co", "santiago.varela+pulse@sena.edu.co", "  ana@correo.com  ").forEach {
            assertNull(it, validarCorreo(it))
        }
    }

    @Test
    fun `quita los espacios de los extremos antes de validar y de enviar`() {
        assertEquals("ana@correo.com", normalizarCorreo("  ana@correo.com\t"))
        assertNull(validarCorreo(" ana@correo.com "))
    }

    @Test
    fun `vacio o solo espacios`() {
        assertEquals(ERROR_CORREO_VACIO, validarCorreo(""))
        assertEquals(ERROR_CORREO_VACIO, validarCorreo("   "))
    }

    @Test
    fun `sin arroba sin punto o con espacios no es valido`() {
        listOf("anacorreo.com", "ana@correo", "ana@@correo.com", "ana@correo.", "@correo.com", "ana@.com", "ana maria@correo.com")
            .forEach { assertEquals(it, ERROR_CORREO_FORMATO, validarCorreo(it)) }
    }

    @Test
    fun `entre 5 y 254 caracteres`() {
        assertEquals(ERROR_CORREO_LARGO, validarCorreo("a@b."))
        val local = "a".repeat(64)
        val dominio = "b".repeat(254 - 64 - 1 - 4) + ".com" // total 254
        assertNull(validarCorreo("$local@$dominio"))
        assertEquals(ERROR_CORREO_LARGO, validarCorreo("$local@b$dominio"))
    }
}
