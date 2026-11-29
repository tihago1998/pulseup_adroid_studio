package com.example.pulseup.domain.model

import java.util.Locale

/**
 * Política de contraseñas del backend (POST /api/auth/register y la new_password de
 * PUT /api/auth/change-password). [codigo] es el que llega en "reglas_incumplidas";
 * el orden es el mismo en que el backend las informa.
 */
enum class ReglaContrasena(val codigo: String, val texto: String) {
    LARGO_MINIMO("largo_minimo", "Al menos 8 caracteres"),
    LARGO_MAXIMO("largo_maximo", "Como máximo 64 caracteres"),
    MAYUSCULA("mayuscula", "Una letra mayúscula"),
    MINUSCULA("minuscula", "Una letra minúscula"),
    NUMERO("numero", "Un número"),
    CARACTER_ESPECIAL("caracter_especial", "Un carácter especial (por ejemplo ! . # -)"),
    SIN_ESPACIOS("sin_espacios", "Sin espacios"),
    CONTIENE_CORREO("contiene_correo", "Sin la parte de tu correo antes de la @");

    companion object {
        /** Regla a partir del código del backend; null si es un código que la app no conoce. */
        fun desdeCodigo(codigo: String): ReglaContrasena? = entries.firstOrNull { it.codigo == codigo }
    }
}

const val LARGO_MINIMO_CONTRASENA = 8
const val LARGO_MAXIMO_CONTRASENA = 64
/** La parte del correo antes de la @ solo se revisa si tiene al menos estos caracteres. */
const val LARGO_MINIMO_PARTE_CORREO = 4

data class ValidacionContrasena(
    val cumplidas: List<ReglaContrasena>,
    val incumplidas: List<ReglaContrasena>
) {
    val valida: Boolean get() = incumplidas.isEmpty()
    fun cumple(regla: ReglaContrasena): Boolean = regla !in incumplidas
}

/**
 * Revisa [password] con las mismas reglas que el backend. El largo se cuenta en caracteres
 * (una "ñ", una tilde o un emoji cuentan 1). Las letras con tilde y la ñ son letras, no
 * caracteres especiales. Con [email] null o sin @ no se revisa la regla del correo.
 */
fun validarContrasena(password: String, email: String? = null): ValidacionContrasena {
    val caracteres = password.codePoints().toArray()
    val largo = caracteres.size

    fun algun(prueba: (Int) -> Boolean) = caracteres.any(prueba)

    val incumplidas = buildList {
        if (largo < LARGO_MINIMO_CONTRASENA) add(ReglaContrasena.LARGO_MINIMO)
        if (largo > LARGO_MAXIMO_CONTRASENA) add(ReglaContrasena.LARGO_MAXIMO)
        if (!algun(Character::isUpperCase)) add(ReglaContrasena.MAYUSCULA)
        if (!algun(Character::isLowerCase)) add(ReglaContrasena.MINUSCULA)
        if (!algun(Character::isDigit)) add(ReglaContrasena.NUMERO)
        if (!algun(::esEspecial)) add(ReglaContrasena.CARACTER_ESPECIAL)
        if (algun(::esEspacio)) add(ReglaContrasena.SIN_ESPACIOS)
        if (contieneParteDelCorreo(password, email)) add(ReglaContrasena.CONTIENE_CORREO)
    }
    return ValidacionContrasena(ReglaContrasena.entries - incumplidas.toSet(), incumplidas)
}

/** Cualquier espacio en blanco, incluido el espacio duro (U+00A0) que Java no cuenta como whitespace. */
private fun esEspacio(c: Int): Boolean = Character.isWhitespace(c) || Character.isSpaceChar(c)

/** Todo lo que no es letra, número ni espacio: ! . # € ¿ ° emojis... */
private fun esEspecial(c: Int): Boolean = !Character.isLetterOrDigit(c) && !esEspacio(c)

private fun contieneParteDelCorreo(password: String, email: String?): Boolean {
    if (email == null || '@' !in email) return false
    val parte = email.substringBefore('@').trim()
    if (parte.codePointCount(0, parte.length) < LARGO_MINIMO_PARTE_CORREO) return false
    return password.lowercase(Locale.ROOT).contains(parte.lowercase(Locale.ROOT))
}
