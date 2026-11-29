package com.example.pulseup.presentation.usuarios

import com.example.pulseup.domain.model.ResumenUsuarios

/** "1 persona" / "5 personas". */
fun textoPersonas(resumen: ResumenUsuarios): String =
    if (resumen.personas == 1) "1 persona" else "${resumen.personas} personas"

/** "1 SuperAdmin · 2 Admin · 7 Usuario". */
fun textoDesgloseRoles(resumen: ResumenUsuarios): String =
    "${resumen.superAdmin} SuperAdmin · ${resumen.admin} Admin · ${resumen.usuario} Usuario"

/** Nombre sin espacios de más (al principio, al final ni repetidos), para los mensajes. */
fun nombreLimpio(nombre: String): String = nombre.trim().replace(Regex("\\s+"), " ")

/** Mensaje tras cambiar el rol: "Paola ahora es usuario." */
fun mensajeRolCambiado(nombre: String, ahoraEsAdmin: Boolean): String =
    "${nombreLimpio(nombre)} ahora es ${if (ahoraEsAdmin) "administrador" else "usuario"}."

/** Mensaje tras eliminar: "Se eliminó la cuenta de Paola." */
fun mensajeUsuarioEliminado(nombre: String): String = "Se eliminó la cuenta de ${nombreLimpio(nombre)}."

/** Texto del diálogo antes de eliminar. */
fun textoConfirmarEliminar(nombre: String): String =
    "¿Eliminar a ${nombreLimpio(nombre)}? Se borrarán su cuenta y sus datos. No se puede deshacer."

/** Texto del diálogo antes de dar el rol de administrador. */
fun textoConfirmarHacerAdmin(nombre: String): String =
    "¿Hacer administrador a ${nombreLimpio(nombre)}?"

/** Texto del diálogo antes de quitar el rol de administrador. */
fun textoConfirmarQuitarAdmin(nombre: String): String =
    "¿Quitar el rol de administrador a ${nombreLimpio(nombre)}? Pasará a ser usuario."
