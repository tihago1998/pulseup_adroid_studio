package com.example.pulseup.data

import com.example.pulseup.data.mapper.MENSAJE_ALGO_SALIO_MAL
import com.example.pulseup.data.mapper.MENSAJE_CREDENCIALES
import com.example.pulseup.data.mapper.MENSAJE_SESION_EXPIRADA
import com.example.pulseup.data.mapper.MENSAJE_SIN_CONEXION
import com.example.pulseup.data.mapper.mensajeDeExcepcion
import com.example.pulseup.data.mapper.mensajeErrorLogin
import com.example.pulseup.data.mapper.mensajeErrorServidor
import com.example.pulseup.data.repository.ejecutar
import com.example.pulseup.domain.Resultado
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import retrofit2.Response
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Regla común de mensajes: 4xx con "error" tal cual; 5xx o inesperado "Algo salió mal"; sin red "Sin conexión". */
class MensajesErrorTest {

    private val demasiados = "Demasiados intentos. Espera unos minutos e inténtalo de nuevo."

    @Test
    fun `400 con mensaje se muestra tal cual`() {
        assertEquals("El correo no es válido", mensajeErrorServidor(400, """{"error":"El correo no es válido"}"""))
        assertEquals("El correo no es válido", mensajeErrorLogin(400, """{"error":"El correo no es válido"}"""))
    }

    @Test
    fun `400 sin mensaje o con un cuerpo que no es json dice algo salio mal`() {
        assertEquals(MENSAJE_ALGO_SALIO_MAL, mensajeErrorServidor(400, null))
        assertEquals(MENSAJE_ALGO_SALIO_MAL, mensajeErrorServidor(404, "<html>Not Found</html>"))
        assertEquals(MENSAJE_ALGO_SALIO_MAL, mensajeErrorServidor(400, """{"error":"   "}"""))
    }

    @Test
    fun `401 en el login son credenciales y en lo demas sesion expirada`() {
        assertEquals(
            "Correo o contraseña incorrectos",
            mensajeErrorLogin(401, """{"error":"Correo o contraseña incorrectos"}""")
        )
        assertEquals(MENSAJE_CREDENCIALES, mensajeErrorLogin(401, null))
        assertEquals(MENSAJE_SESION_EXPIRADA, mensajeErrorServidor(401, """{"error":"Token expirado"}"""))
    }

    @Test
    fun `429 muestra el mensaje del servidor`() {
        val cuerpo = """{"error":"$demasiados"}"""
        assertEquals(demasiados, mensajeErrorLogin(429, cuerpo))
        assertEquals(demasiados, mensajeErrorServidor(429, cuerpo))
    }

    @Test
    fun `500 nunca muestra codigos ni textos internos`() {
        listOf(500, 502, 503).forEach { codigo ->
            assertEquals(MENSAJE_ALGO_SALIO_MAL, mensajeErrorLogin(codigo, """{"error":"Error interno del servidor"}"""))
            assertEquals(MENSAJE_ALGO_SALIO_MAL, mensajeErrorServidor(codigo, "Traceback (most recent call last)"))
        }
        assertFalse(mensajeErrorServidor(500, null).contains("500"))
        // Un código fuera de 4xx y 5xx también es inesperado
        assertEquals(MENSAJE_ALGO_SALIO_MAL, mensajeErrorServidor(302, null))
    }

    @Test
    fun `sin red dice sin conexion y otra excepcion algo salio mal`() {
        assertEquals(MENSAJE_SIN_CONEXION, mensajeDeExcepcion(UnknownHostException("Unable to resolve host \"x\"")))
        assertEquals(MENSAJE_SIN_CONEXION, mensajeDeExcepcion(SocketTimeoutException("timeout")))
        assertEquals(MENSAJE_ALGO_SALIO_MAL, mensajeDeExcepcion(JsonSyntaxException("Expected BEGIN_OBJECT")))
        assertEquals(MENSAJE_ALGO_SALIO_MAL, mensajeDeExcepcion(IllegalStateException("x")))
    }

    @Test
    fun `ejecutar sigue la misma regla`() = runTest {
        fun error(codigo: Int, json: String): Response<String> =
            Response.error(codigo, json.toResponseBody("application/json".toMediaType()))

        assertEquals(
            Resultado.Fallo(demasiados, 429),
            ejecutar({ error(429, """{"error":"$demasiados"}""") }, { it })
        )
        assertEquals(
            Resultado.Fallo(MENSAJE_ALGO_SALIO_MAL, 500),
            ejecutar({ error(500, """{"error":"Error interno del servidor"}""") }, { it })
        )
        assertEquals(
            Resultado.Fallo(MENSAJE_SESION_EXPIRADA, 401),
            ejecutar({ error(401, """{"error":"Token expirado"}""") }, { it })
        )
        assertEquals(
            Resultado.Fallo(MENSAJE_SIN_CONEXION),
            ejecutar<String, String>({ throw UnknownHostException("Unable to resolve host") }, { it })
        )
        assertEquals(
            Resultado.Fallo(MENSAJE_ALGO_SALIO_MAL),
            ejecutar<String, String>({ Response.success(null) }, { it })
        )
    }
}
