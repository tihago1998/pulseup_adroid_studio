package com.example.pulseup

import com.example.pulseup.presentation.componentes.TECLADO_CONTRASENA
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pulseup.data.ChangePasswordRequest
import com.example.pulseup.data.RetrofitClient
import com.example.pulseup.data.Session
import com.example.pulseup.data.mapper.errorDeContrasena
import com.example.pulseup.domain.model.ReglaContrasena
import com.example.pulseup.domain.model.validarContrasena
import com.example.pulseup.presentation.componentes.CampoContrasena
import com.example.pulseup.presentation.componentes.RequisitosContrasena
import com.example.pulseup.presentation.componentes.estadosRequisitos
import kotlinx.coroutines.CancellationException
import com.example.pulseup.data.mapper.mensajeDeExcepcion
import kotlinx.coroutines.launch
import com.example.pulseup.ui.theme.PuAccent
import com.example.pulseup.ui.theme.PuAccentDark
import com.example.pulseup.ui.theme.PuAccentMid
import com.example.pulseup.ui.theme.PuBgBase
import com.example.pulseup.ui.theme.PuTextPrimary

@Composable
fun ChangePasswordScreen(onVolverClick: () -> Unit = {}) {
    var actual by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var verNueva by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    // Reglas que el servidor rechazó en el último intento; se limpian al cambiar la contraseña nueva
    var reglasServidor by remember { mutableStateOf(emptySet<ReglaContrasena>()) }

    // La regla del correo usa el correo guardado del usuario, igual que el backend
    val validacion = validarContrasena(nueva, Session.usuario?.email)
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PuBgBase)
            .padding(24.dp)
    ) {
        Column(modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())) {
            Text("Cambiar contraseña", fontSize = 22.sp, fontWeight = FontWeight.Medium, color = PuTextPrimary)
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = actual,
                onValueChange = { actual = it },
                label = { Text("Contraseña actual") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = TECLADO_CONTRASENA,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            CampoContrasena(
                valor = nueva,
                onCambio = {
                    nueva = it
                    reglasServidor = emptySet()
                },
                etiqueta = "Nueva contraseña",
                visible = verNueva,
                onAlternarVisible = { verNueva = !verNueva }
            )
            Spacer(modifier = Modifier.height(8.dp))
            RequisitosContrasena(estadosRequisitos(validacion, reglasServidor))
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (actual.isBlank()) {
                        mensaje = "Escribe tu contraseña actual"
                        return@Button
                    }
                    cargando = true
                    mensaje = ""
                    scope.launch {
                        try {
                            val resp = RetrofitClient.api.changePassword(
                                Session.bearer(), ChangePasswordRequest(current_password = actual, new_password = nueva)
                            )
                            if (resp.isSuccessful) {
                                mensaje = "✅ Contraseña cambiada"
                            } else {
                                // 400 sin reglas_incumplidas (contraseña actual incorrecta): el mensaje tal cual
                                val error = errorDeContrasena(
                                    codigo = resp.code(),
                                    cuerpo = resp.errorBody()?.string(),
                                    mensajeGeneral = "No se pudo cambiar la contraseña. Inténtalo de nuevo."
                                )
                                mensaje = error.mensaje
                                reglasServidor = error.reglas
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            mensaje = mensajeDeExcepcion(e)
                        } finally {
                            cargando = false
                        }
                    }
                },
                // Solo se puede enviar si la contraseña nueva cumple todas las reglas
                enabled = !cargando && validacion.valida,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PuAccent, contentColor = PuAccentDark)
            ) {
                Text(if (cargando) "Actualizando..." else "Actualizar", fontWeight = FontWeight.Medium)
            }

            if (mensaje.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(mensaje, color = PuAccentMid, fontSize = 13.sp)
            }

            TextButton(onClick = onVolverClick) {
                Text("Volver", color = PuAccent)
            }
        }
    }
}
