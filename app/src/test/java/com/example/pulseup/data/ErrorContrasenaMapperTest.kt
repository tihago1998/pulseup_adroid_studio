package com.example.pulseup.data

import com.example.pulseup.data.mapper.MENSAJE_ALGO_SALIO_MAL
import com.example.pulseup.data.mapper.errorDeContrasena
import com.example.pulseup.domain.model.ReglaContrasena
import com.example.pulseup.domain.model.validarContrasena
import com.example.pulseup.presentation.componentes.EstadoRequisito
import com.example.pulseup.presentation.componentes.estadosRequisitos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Errores de register / change-password convertidos en mensaje + reglas, sin códigos técnicos. */
class ErrorContrasenaMapperTest {

    private val general = "No se pudo crear la cuenta. Inténtalo de nuevo."

    @Test
    fun `400 con reglas muestra el error y marca las reglas`() {
        val cuerpo = """{"error":"La contraseña debe tener al menos 8 caracteres, una mayúscula y un carácter especial",
            "reglas_incumplidas":["largo_minimo","mayuscula","caracter_especial"]}"""
        val e = errorDeContrasena(400, cuerpo, general)
        assertEquals("La contraseña debe tener al menos 8 caracteres, una mayúscula y un carácter especial", e.mensaje)
        assertEquals(setOf(ReglaContrasena.LARGO_MINIMO, ReglaContrasena.MAYUSCULA, ReglaContrasena.CARACTER_ESPECIAL), e.reglas)
    }

    @Test
    fun `400 sin reglas muestra el mensaje tal cual`() {
        val e = errorDeContrasena(400, """{"error":"La contraseña actual es incorrecta"}""", general)
        assertEquals("La contraseña actual es incorrecta", e.mensaje)
        assertTrue(e.reglas.isEmpty())
    }

    @Test
    fun `codigos de regla desconocidos se ignoran`() {
        val e = errorDeContrasena(400, """{"error":"No válida","reglas_incumplidas":["numero","regla_nueva"]}""", general)
        assertEquals(setOf(ReglaContrasena.NUMERO), e.reglas)
    }

    @Test
    fun `4xx sin mensaje usa el general y 5xx dice algo salio mal sin codigo`() {
        assertEquals(general, errorDeContrasena(400, null, general).mensaje)
        // Desde fix/seguridad-app-1 un 5xx muestra el mensaje común, no el general de la pantalla
        assertEquals(MENSAJE_ALGO_SALIO_MAL, errorDeContrasena(500, "<html>Internal Server Error</html>", general).mensaje)
        assertEquals(MENSAJE_ALGO_SALIO_MAL, errorDeContrasena(502, """{"error":""}""", general).mensaje)
        // Aunque un 5xx traiga "error", no se muestra (puede ser un texto interno)
        assertEquals(MENSAJE_ALGO_SALIO_MAL, errorDeContrasena(500, """{"error":"KeyError: 'email'"}""", general).mensaje)
    }

    @Test
    fun `mensaje propio por codigo y sesion expirada`() {
        val e = errorDeContrasena(409, """{"error":"El correo ya existe"}""", general, mapOf(409 to "Ese correo ya está registrado"))
        assertEquals("Ese correo ya está registrado", e.mensaje)
        assertEquals("Tu sesión expiró. Inicia sesión de nuevo.", errorDeContrasena(401, null, general).mensaje)
    }

    @Test
    fun `las reglas del servidor se ven rechazadas aunque la validacion local diga otra cosa`() {
        val estados = estadosRequisitos(validarContrasena("Clave.Segura1"), setOf(ReglaContrasena.CARACTER_ESPECIAL)).toMap()
        assertEquals(EstadoRequisito.RECHAZADO, estados[ReglaContrasena.CARACTER_ESPECIAL])
        assertEquals(EstadoRequisito.CUMPLIDO, estados[ReglaContrasena.NUMERO])

        val pendientes = estadosRequisitos(validarContrasena("abc"), emptySet()).toMap()
        assertEquals(EstadoRequisito.PENDIENTE, pendientes[ReglaContrasena.LARGO_MINIMO])
        assertEquals(EstadoRequisito.CUMPLIDO, pendientes[ReglaContrasena.SIN_ESPACIOS])
    }
}
