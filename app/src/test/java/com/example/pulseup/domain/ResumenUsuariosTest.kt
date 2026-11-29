package com.example.pulseup.domain

import com.example.pulseup.domain.model.ResumenUsuarios
import com.example.pulseup.domain.model.RolPrincipal
import com.example.pulseup.domain.model.resumenUsuarios
import com.example.pulseup.domain.model.rolPrincipal
import com.example.pulseup.presentation.usuarios.mensajeRolCambiado
import com.example.pulseup.presentation.usuarios.mensajeUsuarioEliminado
import com.example.pulseup.presentation.usuarios.textoConfirmarEliminar
import com.example.pulseup.presentation.usuarios.textoDesgloseRoles
import com.example.pulseup.presentation.usuarios.textoPersonas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ResumenUsuariosTest {

    @Test
    fun `una persona con dos roles cuenta una sola vez por su rol mas alto`() {
        val r = resumenUsuarios(
            listOf(
                listOf("Usuario", "Administrador"),
                listOf("Usuario"),
                listOf("SuperAdministrador", "Administrador", "Usuario")
            )
        )
        assertEquals(ResumenUsuarios(personas = 3, superAdmin = 1, admin = 1, usuario = 1), r)
        assertEquals(r.personas, r.superAdmin + r.admin + r.usuario)
    }

    @Test
    fun `lista vacia da cero en todo`() {
        val r = resumenUsuarios(emptyList())
        assertEquals(ResumenUsuarios(0, 0, 0, 0), r)
        assertEquals("0 personas", textoPersonas(r))
        assertEquals("0 SuperAdmin · 0 Admin · 0 Usuario", textoDesgloseRoles(r))
    }

    @Test
    fun `un solo usuario en singular`() {
        val r = resumenUsuarios(listOf(listOf("Usuario")))
        assertEquals(ResumenUsuarios(1, 0, 0, 1), r)
        assertEquals("1 persona", textoPersonas(r))
        assertEquals("0 SuperAdmin · 0 Admin · 1 Usuario", textoDesgloseRoles(r))
    }

    @Test
    fun `rol principal por prioridad y sin roles cuenta como usuario`() {
        assertEquals(RolPrincipal.SUPER_ADMINISTRADOR, rolPrincipal(listOf("Administrador", "SuperAdministrador")))
        assertEquals(RolPrincipal.ADMINISTRADOR, rolPrincipal(listOf("Usuario", "Administrador")))
        assertEquals(RolPrincipal.USUARIO, rolPrincipal(listOf("Usuario")))
        assertEquals(RolPrincipal.USUARIO, rolPrincipal(emptyList()))
    }

    @Test
    fun `los mensajes no tienen espacios dobles`() {
        assertEquals("Paola ahora es usuario.", mensajeRolCambiado(" Paola  ", ahoraEsAdmin = false))
        assertEquals("Ana María ahora es administrador.", mensajeRolCambiado("Ana  María", ahoraEsAdmin = true))
        assertEquals("Se eliminó la cuenta de Paola.", mensajeUsuarioEliminado("Paola "))
        assertEquals(
            "¿Eliminar a Paola? Se borrarán su cuenta y sus datos. No se puede deshacer.",
            textoConfirmarEliminar("Paola")
        )
        assertFalse(mensajeRolCambiado("  Paola ", false).contains("  "))
    }
}
