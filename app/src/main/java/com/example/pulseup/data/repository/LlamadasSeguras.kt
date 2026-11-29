package com.example.pulseup.data.repository

import com.example.pulseup.data.mapper.MENSAJE_ALGO_SALIO_MAL
import com.example.pulseup.data.mapper.mensajeDeExcepcion
import com.example.pulseup.data.mapper.mensajeErrorServidor
import com.example.pulseup.domain.Resultado
import kotlinx.coroutines.CancellationException
import retrofit2.Response

/**
 * Ejecuta una llamada de Retrofit y la convierte en un [Resultado] con un mensaje claro,
 * así las pantallas nunca ven excepciones ni códigos HTTP. Los mensajes siguen la regla común de
 * data/mapper/ErrorContrasenaMapper.kt (mensajeErrorServidor y mensajeDeExcepcion).
 */
internal suspend fun <D, T> ejecutar(
    llamada: suspend () -> Response<D>,
    convertir: (D) -> T
): Resultado<T> = try {
    val respuesta = llamada()
    if (respuesta.isSuccessful) {
        val cuerpo = respuesta.body()
        if (cuerpo == null) Resultado.Fallo(MENSAJE_ALGO_SALIO_MAL)
        else Resultado.Exito(convertir(cuerpo))
    } else {
        Resultado.Fallo(mensajeErrorServidor(respuesta.code(), cuerpoDeError(respuesta)), respuesta.code())
    }
} catch (e: CancellationException) {
    throw e // no se debe tragar la cancelación de una corrutina
} catch (e: Exception) {
    Resultado.Fallo(mensajeDeExcepcion(e))
}

private fun cuerpoDeError(respuesta: Response<*>): String? = try {
    respuesta.errorBody()?.string()
} catch (e: Exception) {
    null
}
