package com.example.pulseup.domain.model

/** Rol que se muestra de una persona: el más alto de los que tiene. */
enum class RolPrincipal(val nombre: String) {
    SUPER_ADMINISTRADOR("SuperAdministrador"),
    ADMINISTRADOR("Administrador"),
    USUARIO("Usuario")
}

/**
 * El rol más alto de una persona: SuperAdministrador, luego Administrador y luego Usuario.
 * Sin roles conocidos cuenta como Usuario.
 */
fun rolPrincipal(roles: List<String>): RolPrincipal = when {
    roles.any { it.trim() == RolPrincipal.SUPER_ADMINISTRADOR.nombre } -> RolPrincipal.SUPER_ADMINISTRADOR
    roles.any { it.trim() == RolPrincipal.ADMINISTRADOR.nombre } -> RolPrincipal.ADMINISTRADOR
    else -> RolPrincipal.USUARIO
}

/** Cuántas personas hay y cuántas tienen cada rol más alto. superAdmin + admin + usuario == personas. */
data class ResumenUsuarios(
    val personas: Int,
    val superAdmin: Int,
    val admin: Int,
    val usuario: Int
)

/**
 * Resumen por persona, no por asignación de rol: cada persona cuenta una sola vez, según su rol más
 * alto. [rolesPorPersona] tiene una entrada por persona con sus roles.
 */
fun resumenUsuarios(rolesPorPersona: List<List<String>>): ResumenUsuarios {
    val roles = rolesPorPersona.map(::rolPrincipal)
    return ResumenUsuarios(
        personas = roles.size,
        superAdmin = roles.count { it == RolPrincipal.SUPER_ADMINISTRADOR },
        admin = roles.count { it == RolPrincipal.ADMINISTRADOR },
        usuario = roles.count { it == RolPrincipal.USUARIO }
    )
}
