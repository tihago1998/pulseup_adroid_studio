package com.example.pulseup.domain.model

/** Largo permitido del correo, ya sin espacios al principio ni al final. */
const val CORREO_LARGO_MINIMO = 5
const val CORREO_LARGO_MAXIMO = 254

const val ERROR_CORREO_VACIO = "Escribe tu correo."
const val ERROR_CORREO_LARGO = "El correo debe tener entre 5 y 254 caracteres."
const val ERROR_CORREO_FORMATO = "Escribe un correo válido, por ejemplo nombre@correo.com."

/** algo@algo.algo: sin espacios, una sola @ y al menos un punto con texto a los dos lados después de la @. */
private val FORMATO_CORREO = Regex("""^[^\s@]+@[^\s@]+\.[^\s@]+$""")

/** El correo tal como se envía al servidor: sin espacios al principio ni al final. */
fun normalizarCorreo(correo: String): String = correo.trim()

/**
 * Valida el correo antes de enviarlo (Registro y Editar datos). Devuelve null si es válido o el mensaje
 * para el usuario. El Login no la usa: solo pide que no esté vacío, para no bloquear cuentas antiguas.
 */
fun validarCorreo(correo: String): String? {
    val limpio = normalizarCorreo(correo)
    return when {
        limpio.isEmpty() -> ERROR_CORREO_VACIO
        limpio.length !in CORREO_LARGO_MINIMO..CORREO_LARGO_MAXIMO -> ERROR_CORREO_LARGO
        !FORMATO_CORREO.matches(limpio) -> ERROR_CORREO_FORMATO
        else -> null
    }
}
