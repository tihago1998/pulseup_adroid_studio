package com.example.pulseup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pulseup.data.RetrofitClient
import com.example.pulseup.data.Session
import com.example.pulseup.data.UpdateRolesRequest
import com.example.pulseup.data.Usuario
import com.example.pulseup.data.repository.ejecutar
import com.example.pulseup.domain.Resultado
import com.example.pulseup.domain.model.RolPrincipal
import com.example.pulseup.domain.model.resumenUsuarios
import com.example.pulseup.domain.model.rolPrincipal
import com.example.pulseup.presentation.componentes.EstadoCarga
import com.example.pulseup.presentation.componentes.EstadoError
import com.example.pulseup.presentation.usuarios.mensajeRolCambiado
import com.example.pulseup.presentation.usuarios.mensajeUsuarioEliminado
import com.example.pulseup.presentation.usuarios.textoConfirmarEliminar
import com.example.pulseup.presentation.usuarios.textoConfirmarHacerAdmin
import com.example.pulseup.presentation.usuarios.textoConfirmarQuitarAdmin
import com.example.pulseup.presentation.usuarios.textoDesgloseRoles
import com.example.pulseup.presentation.usuarios.textoPersonas
import kotlinx.coroutines.launch
import retrofit2.Response
import androidx.compose.ui.draw.clip
import com.example.pulseup.ui.theme.PuAccent
import com.example.pulseup.ui.theme.PuAccentDark
import com.example.pulseup.ui.theme.PuAccentMid
import com.example.pulseup.ui.theme.PuBgBase
import com.example.pulseup.ui.theme.PuBgCard
import com.example.pulseup.ui.theme.PuBorder
import com.example.pulseup.ui.theme.PuRojo
import com.example.pulseup.ui.theme.PuTextMuted
import com.example.pulseup.ui.theme.PuTextPrimary
import com.example.pulseup.ui.theme.PuTextSecondary

/** Acción que espera confirmación en un diálogo. */
private enum class TipoAccion { HACER_ADMIN, QUITAR_ADMIN, ELIMINAR }

private data class AccionPendiente(val usuario: Usuario, val tipo: TipoAccion)

@Composable
fun UsersScreen(onVolverClick: () -> Unit = {}) {
    var usuarios by remember { mutableStateOf<List<Usuario>>(emptyList()) }
    var mensaje by remember { mutableStateOf("") }
    var mensajeEsError by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(true) }
    var errorCarga by remember { mutableStateOf<String?>(null) }
    var pendiente by remember { mutableStateOf<AccionPendiente?>(null) }

    val scope = rememberCoroutineScope()
    val miId = Session.usuario?.id_usuario
    val soySuperAdmin = Session.isSuperAdmin

    // El resumen se calcula en la app con la lista: una persona cuenta una sola vez, por su rol más alto
    val resumen = remember(usuarios) { resumenUsuarios(usuarios.map { it.roles }) }

    // Trae la lista de usuarios con el mismo manejo de errores del resto de la app.
    // Devuelve el mensaje del error, o null si salió bien.
    suspend fun recargar(): String? {
        val rUsuarios = ejecutar({ RetrofitClient.api.getUsers(Session.bearer()) }) { it.usuarios.orEmpty() }
        if (rUsuarios is Resultado.Exito) usuarios = rUsuarios.datos
        return (rUsuarios as? Resultado.Fallo)?.mensaje
    }

    fun cargar() {
        scope.launch {
            cargando = true
            errorCarga = recargar()
            cargando = false
        }
    }

    // Cambiar rol o eliminar: muestra el resultado y, si salió bien, recarga la lista
    fun <D> accion(textoExito: String, textoFallo: String, llamada: suspend () -> Response<D>) {
        scope.launch {
            when (val r = ejecutar(llamada) { }) {
                is Resultado.Exito -> {
                    mensaje = textoExito
                    mensajeEsError = false
                    recargar()?.let {
                        mensaje = "$textoExito No se pudo actualizar la lista: $it"
                        mensajeEsError = true
                    }
                }
                is Resultado.Fallo -> {
                    mensaje = "$textoFallo: ${r.mensaje}"
                    mensajeEsError = true
                }
            }
        }
    }

    fun confirmar(p: AccionPendiente) {
        val u = p.usuario
        when (p.tipo) {
            TipoAccion.QUITAR_ADMIN ->
                accion(mensajeRolCambiado(u.nombre, ahoraEsAdmin = false), "No se pudo quitar el rol") {
                    RetrofitClient.api.updateRoles(Session.bearer(), u.id_usuario, UpdateRolesRequest(role_ids = listOf(2)))
                }
            TipoAccion.HACER_ADMIN ->
                accion(mensajeRolCambiado(u.nombre, ahoraEsAdmin = true), "No se pudo asignar el rol") {
                    RetrofitClient.api.updateRoles(Session.bearer(), u.id_usuario, UpdateRolesRequest(role_ids = listOf(1)))
                }
            TipoAccion.ELIMINAR ->
                accion(mensajeUsuarioEliminado(u.nombre), "No se pudo eliminar") {
                    RetrofitClient.api.eliminarUsuario(Session.bearer(), u.id_usuario)
                }
        }
    }

    LaunchedEffect(Unit) { cargar() }

    pendiente?.let { p ->
        DialogoConfirmacion(
            accion = p,
            onCancelar = { pendiente = null },
            onConfirmar = {
                pendiente = null
                confirmar(p)
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PuBgBase)
            // Espacio de la barra de estado y de la barra de navegación del sistema
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text("Usuarios del sistema", fontSize = 22.sp, fontWeight = FontWeight.Medium, color = PuTextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Los usuarios se registran ellos mismos desde la pantalla de inicio.",
                fontSize = 12.sp,
                color = PuTextMuted
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Resumen por persona: "N personas" y "X SuperAdmin · Y Admin · Z Usuario"
            if (usuarios.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(PuAccentDark)
                        .padding(12.dp)
                ) {
                    Text(textoPersonas(resumen), fontSize = 15.sp, fontWeight = FontWeight.Medium, color = PuTextPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(textoDesgloseRoles(resumen), fontSize = 13.sp, color = PuAccentMid)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (mensaje.isNotEmpty()) {
                Text(mensaje, color = if (mensajeEsError) PuRojo else PuAccentMid, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Sin datos todavía: carga, o error con Reintentar. Con datos: la lista.
            if (usuarios.isEmpty() && (cargando || errorCarga != null)) {
                Box(modifier = Modifier.weight(1f)) {
                    if (cargando) EstadoCarga()
                    else EstadoError(errorCarga.orEmpty(), onReintentar = { cargar() })
                }
            } else LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(usuarios, key = { it.id_usuario }) { u ->
                    val esAdmin = u.roles.contains("Administrador")
                    val esSuperAdmin = u.roles.contains("SuperAdministrador")
                    val esYoMismo = u.id_usuario == miId

                    // Un Administrador normal solo puede tocar cuentas que hoy son Usuario común.
                    // El SuperAdministrador puede tocar cualquiera (salvo eliminarse a sí mismo).
                    val puedoModificarRol = soySuperAdmin || (!esAdmin && !esSuperAdmin)
                    val puedoEliminar = soySuperAdmin && !esYoMismo

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(PuBgCard)
                            .padding(12.dp)
                    ) {
                        Text(u.nombre, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = PuTextPrimary)
                        Text(u.email, fontSize = 12.sp, color = PuTextMuted)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            EtiquetaRol(rolPrincipal(u.roles))
                            if (esYoMismo) Text("Tu cuenta", fontSize = 12.sp, color = PuTextSecondary)
                        }

                        val muestraRol = puedoModificarRol && !esSuperAdmin
                        if (muestraRol || puedoEliminar) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Cambiar rol: visible solo si tengo permiso sobre esta cuenta
                                if (muestraRol) {
                                    if (esAdmin) {
                                        OutlinedButton(
                                            onClick = { pendiente = AccionPendiente(u, TipoAccion.QUITAR_ADMIN) },
                                            modifier = Modifier.heightIn(min = 48.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PuAccent)
                                        ) {
                                            Text("Quitar admin", fontSize = 13.sp)
                                        }
                                    } else {
                                        Button(
                                            onClick = { pendiente = AccionPendiente(u, TipoAccion.HACER_ADMIN) },
                                            modifier = Modifier.heightIn(min = 48.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = PuAccent, contentColor = PuAccentDark)
                                        ) {
                                            Text("Hacer admin", fontSize = 13.sp)
                                        }
                                    }
                                }

                                // Eliminar: exclusivo del SuperAdministrador, nunca sobre su propia cuenta
                                if (puedoEliminar) {
                                    OutlinedButton(
                                        onClick = { pendiente = AccionPendiente(u, TipoAccion.ELIMINAR) },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PuRojo)
                                    ) {
                                        Text("Eliminar", fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onVolverClick, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Volver", color = PuAccent)
            }
        }
    }
}

/** Rol más alto con su color: SuperAdministrador morado, Administrador lila y Usuario gris. */
@Composable
private fun EtiquetaRol(rol: RolPrincipal) {
    val (fondo: Color, texto: Color) = when (rol) {
        RolPrincipal.SUPER_ADMINISTRADOR -> PuAccent to PuAccentDark
        RolPrincipal.ADMINISTRADOR -> PuAccentMid to PuAccentDark
        RolPrincipal.USUARIO -> PuBorder to PuTextSecondary
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(fondo)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(rol.nombre, color = texto, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

/** Diálogo antes de cambiar un rol o eliminar. Cancelar (o tocar fuera) no hace nada. */
@Composable
private fun DialogoConfirmacion(
    accion: AccionPendiente,
    onCancelar: () -> Unit,
    onConfirmar: () -> Unit
) {
    val nombre = accion.usuario.nombre
    val (titulo, texto, boton) = when (accion.tipo) {
        TipoAccion.ELIMINAR -> Triple("Eliminar cuenta", textoConfirmarEliminar(nombre), "Eliminar")
        TipoAccion.HACER_ADMIN -> Triple("Hacer admin", textoConfirmarHacerAdmin(nombre), "Hacer admin")
        TipoAccion.QUITAR_ADMIN -> Triple("Quitar admin", textoConfirmarQuitarAdmin(nombre), "Quitar admin")
    }
    AlertDialog(
        onDismissRequest = onCancelar,
        containerColor = PuBgCard,
        title = { Text(titulo, color = PuTextPrimary) },
        text = { Text(texto, color = PuTextSecondary) },
        confirmButton = {
            TextButton(onClick = onConfirmar, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(boton, color = if (accion.tipo == TipoAccion.ELIMINAR) PuRojo else PuAccent)
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = PuTextPrimary)
            }
        }
    )
}
