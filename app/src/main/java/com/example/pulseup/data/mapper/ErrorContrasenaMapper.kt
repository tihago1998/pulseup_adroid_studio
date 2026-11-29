package com.example.pulseup.data.mapper

import com.example.pulseup.domain.model.ReglaContrasena
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import java.io.IOException

// ---------- Mensajes de error para el usuario (toda la app) ----------
// Regla: un 4xx con {"error": "..."} se muestra tal cual (el backend ya lo escribe en español para el
// usuario, incluido el 429 de "Demasiados intentos..."); un 5xx o una respuesta inesperada muestra
// MENSAJE_ALGO_SALIO_MAL; sin conexión, MENSAJE_SIN_CONEXION. Nunca textos de excepciones ni códigos HTTP.

const val MENSAJE_ALGO_SALIO_MAL = "Algo salió mal. Inténtalo de nuevo en un momento."
const val MENSAJE_SIN_CONEXION = "Sin conexión. Revisa tu internet e inténtalo de nuevo."
const val MENSAJE_SESION_EXPIRADA = "Tu sesión expiró. Inicia sesión de nuevo."
const val MENSAJE_CREDENCIALES = "Correo o contraseña incorrectos"

/** Cuerpo de error del backend; "reglas_incumplidas" solo viene cuando falla la política de contraseñas. */
private data class ErrorContrasenaDto(
    val error: String?,
    @SerializedName("reglas_incumplidas") val reglasIncumplidas: List<String>?
)

private fun leerError(cuerpo: String?): ErrorContrasenaDto? = try {
    Gson().fromJson(cuerpo, ErrorContrasenaDto::class.java)
} catch (e: Exception) {
    null
}

/** El "error" del cuerpo si es texto no vacío; null si no hay cuerpo, no es JSON o viene vacío. */
private fun errorDelCuerpo(cuerpo: String?): String? = leerError(cuerpo)?.error?.trim()?.takeIf { it.isNotEmpty() }

private fun esErrorDelCliente(codigo: Int) = codigo in 400..499

/**
 * Mensaje para una respuesta HTTP con error de cualquier pantalla con sesión iniciada.
 *  - [porCodigo] manda (por defecto 401 -> "Tu sesión expiró...").
 *  - 4xx con "error": ese texto tal cual. 4xx sin "error": [mensaje4xxSinDetalle].
 *  - 5xx o cualquier otro código: [MENSAJE_ALGO_SALIO_MAL].
 */
fun mensajeErrorServidor(
    codigo: Int,
    cuerpo: String?,
    porCodigo: Map<Int, String> = mapOf(401 to MENSAJE_SESION_EXPIRADA),
    mensaje4xxSinDetalle: String = MENSAJE_ALGO_SALIO_MAL
): String {
    porCodigo[codigo]?.let { return it }
    if (!esErrorDelCliente(codigo)) return MENSAJE_ALGO_SALIO_MAL
    return errorDelCuerpo(cuerpo) ?: mensaje4xxSinDetalle
}

/**
 * Mensaje del inicio de sesión. Aquí el 401 no es "sesión expirada" sino credenciales malas: se muestra
 * el "error" del servidor ("Correo o contraseña incorrectos") o, si no viene, [MENSAJE_CREDENCIALES].
 */
fun mensajeErrorLogin(codigo: Int, cuerpo: String?): String = mensajeErrorServidor(
    codigo = codigo,
    cuerpo = cuerpo,
    porCodigo = emptyMap(),
    mensaje4xxSinDetalle = if (codigo == 401) MENSAJE_CREDENCIALES else MENSAJE_ALGO_SALIO_MAL
)

/** Mensaje para una excepción de red: sin conexión (IOException) o algo inesperado. Nunca e.message. */
fun mensajeDeExcepcion(e: Throwable): String =
    if (e is IOException) MENSAJE_SIN_CONEXION else MENSAJE_ALGO_SALIO_MAL

// ---------- Errores de registro y cambio de contraseña ----------

/**
 * Error del servidor ya listo para la pantalla: [mensaje] para mostrar y [reglas] que el
 * servidor marcó como incumplidas (vacío si el error no es de la política).
 */
data class ErrorContrasena(val mensaje: String, val reglas: Set<ReglaContrasena> = emptySet())

/**
 * Convierte la respuesta de error de register o change-password en un mensaje para el usuario,
 * sin códigos técnicos.
 *  - 401: "Tu sesión expiró..."; luego [mensajesPorCodigo] si trae ese código.
 *  - 4xx con reglas_incumplidas: el "error" del servidor y las reglas marcadas.
 *  - 4xx sin reglas_incumplidas (por ejemplo "La contraseña actual es incorrecta"): el "error" tal cual;
 *    sin "error", [mensajeGeneral].
 *  - 5xx o respuesta inesperada: [MENSAJE_ALGO_SALIO_MAL].
 */
fun errorDeContrasena(
    codigo: Int,
    cuerpo: String?,
    mensajeGeneral: String,
    mensajesPorCodigo: Map<Int, String> = emptyMap()
): ErrorContrasena {
    val mensaje = mensajeErrorServidor(
        codigo = codigo,
        cuerpo = cuerpo,
        porCodigo = mapOf(401 to MENSAJE_SESION_EXPIRADA) + mensajesPorCodigo,
        mensaje4xxSinDetalle = mensajeGeneral
    )
    val reglas = if (esErrorDelCliente(codigo) && codigo != 401 && codigo !in mensajesPorCodigo) {
        leerError(cuerpo)?.reglasIncumplidas.orEmpty().mapNotNull { ReglaContrasena.desdeCodigo(it) }.toSet()
    } else {
        emptySet()
    }
    return ErrorContrasena(mensaje, reglas)
}
