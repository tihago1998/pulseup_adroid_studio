package com.example.pulseup.domain

import com.example.pulseup.domain.model.ReglaContrasena
import com.example.pulseup.domain.model.ReglaContrasena.CARACTER_ESPECIAL
import com.example.pulseup.domain.model.ReglaContrasena.CONTIENE_CORREO
import com.example.pulseup.domain.model.ReglaContrasena.LARGO_MAXIMO
import com.example.pulseup.domain.model.ReglaContrasena.LARGO_MINIMO
import com.example.pulseup.domain.model.ReglaContrasena.MAYUSCULA
import com.example.pulseup.domain.model.ReglaContrasena.MINUSCULA
import com.example.pulseup.domain.model.ReglaContrasena.NUMERO
import com.example.pulseup.domain.model.ReglaContrasena.SIN_ESPACIOS
import com.example.pulseup.domain.model.validarContrasena
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Misma política que el backend (pulseup/modules/auth/politica_contrasena.py). */
class PoliticaContrasenaTest {

    private fun incumplidas(p: String, email: String? = null) = validarContrasena(p, email).incumplidas

    @Test
    fun `una contrasena segura cumple todo`() {
        val v = validarContrasena("Clave.Segura1", "santiago@correo.com")
        assertTrue(v.valida)
        assertEquals(ReglaContrasena.entries, v.cumplidas)
    }

    @Test
    fun `ejemplo del backend abc123`() {
        assertEquals(listOf(LARGO_MINIMO, MAYUSCULA, CARACTER_ESPECIAL), incumplidas("abc123"))
    }

    @Test
    fun `vacia incumple todo lo que pide algo`() {
        assertEquals(listOf(LARGO_MINIMO, MAYUSCULA, MINUSCULA, NUMERO, CARACTER_ESPECIAL), incumplidas(""))
    }

    // ---------- Cada regla por separado ----------

    @Test fun `sin mayuscula`() = assertEquals(listOf(MAYUSCULA), incumplidas("clave.segura1"))
    @Test fun `sin minuscula`() = assertEquals(listOf(MINUSCULA), incumplidas("CLAVE.SEGURA1"))
    @Test fun `sin numero`() = assertEquals(listOf(NUMERO), incumplidas("Clave.Segura"))
    @Test fun `sin caracter especial`() = assertEquals(listOf(CARACTER_ESPECIAL), incumplidas("ClaveSegura1"))
    @Test fun `con espacio`() = assertEquals(listOf(SIN_ESPACIOS), incumplidas("Clave Segura.1"))

    // ---------- Largo ----------

    private fun deLargo(n: Int) = "Aa1." + "x".repeat(n - 4)

    @Test fun `7 caracteres es corto`() = assertEquals(listOf(LARGO_MINIMO), incumplidas(deLargo(7)))
    @Test fun `8 caracteres vale`() = assertTrue(incumplidas(deLargo(8)).isEmpty())
    @Test fun `64 caracteres vale`() = assertTrue(incumplidas(deLargo(64)).isEmpty())
    @Test fun `65 caracteres es largo`() = assertEquals(listOf(LARGO_MAXIMO), incumplidas(deLargo(65)))

    @Test
    fun `el largo se cuenta en caracteres con tildes y emojis`() {
        assertTrue(incumplidas("Ññ1.áéíó").isEmpty()) // 8 caracteres
        assertEquals(listOf(LARGO_MINIMO), incumplidas("Aa1.💪xx")) // 💪 cuenta 1: 7 caracteres
        assertTrue(incumplidas("Aa1." + "ñ".repeat(60)).isEmpty()) // 64
    }

    // ---------- Espacios ----------

    @Test
    fun `tab salto de linea y espacio duro cuentan como espacio`() {
        assertTrue(SIN_ESPACIOS in incumplidas("Clave\tSegura.1"))
        assertTrue(SIN_ESPACIOS in incumplidas("Clave\nSegura.1"))
        assertTrue(SIN_ESPACIOS in incumplidas("Clave Segura.1"))
    }

    @Test
    fun `el espacio no cuenta como caracter especial`() {
        assertEquals(listOf(CARACTER_ESPECIAL, SIN_ESPACIOS), incumplidas("Clave Segura1"))
    }

    // ---------- Tildes y ñ ----------

    @Test
    fun `tildes y enie son letras y no especiales`() {
        assertEquals(listOf(CARACTER_ESPECIAL), incumplidas("Ñandú2024"))
        assertTrue(incumplidas("ÑANDÚ.2024").contains(MINUSCULA))
        assertTrue(incumplidas("ñandú.2024").contains(MAYUSCULA))
        assertTrue(incumplidas("Ñandú.2024").isEmpty())
        assertTrue(incumplidas("Árbol.2024").isEmpty()) // Á es mayúscula
    }

    // ---------- Símbolos ----------

    @Test
    fun `cualquier simbolo cuenta como especial`() {
        listOf("!", "@", "#", "$", "%", "&", "*", "?", ".", ",", "-", "_", "/", "(", ")", "€", "¿", "¡", "°", "💪")
            .forEach { s -> assertTrue("'$s' debería ser especial", incumplidas("Clave1${s}x").isEmpty()) }
    }

    // ---------- Correo ----------

    @Test
    fun `no puede contener la parte del correo`() {
        assertEquals(listOf(CONTIENE_CORREO), incumplidas("Santiago.2024", "santiago@correo.com"))
    }

    @Test
    fun `el correo se compara sin importar mayusculas`() {
        assertEquals(listOf(CONTIENE_CORREO), incumplidas("x.SANTIAGO1", "Santiago@correo.com"))
    }

    @Test
    fun `parte de 4 caracteres cuenta y de 3 no`() {
        assertEquals(listOf(CONTIENE_CORREO), incumplidas("Juan.2024x", "juan@correo.com"))
        assertTrue(incumplidas("Ana.2024xx", "ana@correo.com").isEmpty())
    }

    @Test
    fun `solo cuenta si aparece completa`() {
        assertTrue(incumplidas("Juan2024!", "juanito@correo.com").isEmpty())
    }

    @Test
    fun `sin correo o sin arroba no se revisa`() {
        assertTrue(incumplidas("Santiago.2024", null).isEmpty())
        assertTrue(incumplidas("Santiago.2024", "").isEmpty())
        assertTrue(incumplidas("Santiago.2024", "santiago").isEmpty())
    }

    @Test
    fun `correo con tilde y espacios alrededor`() {
        assertEquals(listOf(CONTIENE_CORREO), incumplidas("x.MARÍA2024", "  maría@correo.com"))
    }

    // ---------- Códigos del backend ----------

    @Test
    fun `codigos del backend`() {
        assertEquals(
            listOf("largo_minimo", "largo_maximo", "mayuscula", "minuscula", "numero", "caracter_especial", "sin_espacios", "contiene_correo"),
            ReglaContrasena.entries.map { it.codigo }
        )
        assertEquals(NUMERO, ReglaContrasena.desdeCodigo("numero"))
        assertNull(ReglaContrasena.desdeCodigo("otra_regla"))
        assertFalse(validarContrasena("abc").cumple(LARGO_MINIMO))
    }
}
