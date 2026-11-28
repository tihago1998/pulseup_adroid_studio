package com.example.pulseup.data.mapper

import com.example.pulseup.domain.model.ReglaContrasena
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName

/** Cuerpo de error del backend; "reglas_incumplidas" solo viene cuando falla la política de contraseñas. */
private data class ErrorContrasenaDto(
    val error: String?,
    @SerializedName("reglas_incumplidas") val reglasIncumplidas: List<String>?
)

/**
 * Error del servidor ya listo para la pantalla: [mensaje] para mostrar y [reglas] que el
 * servidor marcó como incumplidas (vacío si el error no es de la política).
 */
data class ErrorContrasena(val mensaje: String, val reglas: Set<ReglaContrasena> = emptySet())

/**
 * Convierte la respuesta de error de register o change-password en un mensaje para el usuario,
 * sin códigos técnicos.
 *  - 400 con reglas_incumplidas: el "error" del servidor y las reglas marcadas.
 *  - 400 sin reglas_incumplidas (por ejemplo "La contraseña actual es incorrecta"): el "error" tal cual.
 *  - Otros códigos: [mensajesPorCodigo] o el "error" del servidor; si no hay nada, [mensajeGeneral].
 */
fun errorDeContrasena(
    codigo: Int,
    cuerpo: String?,
    mensajeGeneral: String,
    mensajesPorCodigo: Map<Int, String> = emptyMap()
): ErrorContrasena {
    if (codigo == 401) return ErrorContrasena("Tu sesión expiró. Inicia sesión de nuevo.")
    mensajesPorCodigo[codigo]?.let { return ErrorContrasena(it) }
    val dto = try {
        Gson().fromJson(cuerpo, ErrorContrasenaDto::class.java)
    } catch (e: Exception) {
        null
    }
    val mensaje = dto?.error?.takeIf { it.isNotBlank() } ?: mensajeGeneral
    val reglas = dto?.reglasIncumplidas.orEmpty().mapNotNull { ReglaContrasena.desdeCodigo(it) }.toSet()
    return ErrorContrasena(mensaje, reglas)
}
