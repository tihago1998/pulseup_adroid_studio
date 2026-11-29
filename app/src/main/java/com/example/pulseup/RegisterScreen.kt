package com.example.pulseup

import com.example.pulseup.domain.model.normalizarCorreo
import com.example.pulseup.domain.model.validarCorreo
import com.example.pulseup.presentation.componentes.TECLADO_CORREO
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pulseup.data.RegisterRequest
import com.example.pulseup.data.RetrofitClient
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
import com.example.pulseup.ui.theme.PuTextMuted
import com.example.pulseup.ui.theme.PuTextPrimary

@Composable
fun RegisterScreen(
    onRegistroExitoso: () -> Unit = {},
    onVolverAlLoginClick: () -> Unit = {}
) {
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }
    var verPassword by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    // Reglas que el servidor rechazó en el último intento; se limpian al cambiar la contraseña o el correo
    var reglasServidor by remember { mutableStateOf(emptySet<ReglaContrasena>()) }

    val validacion = validarContrasena(password, email)
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PuBgBase)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Crear cuenta",
                fontSize = 28.sp,
                fontWeight = FontWeight.Medium,
                color = PuTextPrimary
            )
            Text(
                text = "Únete a PulseUp gratis",
                fontSize = 14.sp,
                color = PuTextMuted
            )
            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    reglasServidor = emptySet()
                },
                label = { Text("Correo electrónico") },
                singleLine = true,
                keyboardOptions = TECLADO_CORREO,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            CampoContrasena(
                valor = password,
                onCambio = {
                    password = it
                    reglasServidor = emptySet()
                },
                etiqueta = "Contraseña",
                visible = verPassword,
                onAlternarVisible = { verPassword = !verPassword }
            )
            Spacer(modifier = Modifier.height(8.dp))
            RequisitosContrasena(estadosRequisitos(validacion, reglasServidor))
            Spacer(modifier = Modifier.height(12.dp))

            CampoContrasena(
                valor = confirmarPassword,
                onCambio = { confirmarPassword = it },
                etiqueta = "Confirmar contraseña",
                visible = verPassword,
                onAlternarVisible = { verPassword = !verPassword }
            )
            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    mensajeError = ""

                    // Validaciones básicas ANTES de llamar al backend
                    if (nombre.isBlank() || email.isBlank() || password.isBlank()) {
                        mensajeError = "Completa todos los campos"
                        return@Button
                    }
                    // Formato del correo (algo@algo.algo, de 5 a 254 caracteres, sin espacios en los extremos)
                    validarCorreo(email)?.let {
                        mensajeError = it
                        return@Button
                    }
                    if (password != confirmarPassword) {
                        mensajeError = "Las contraseñas no coinciden"
                        return@Button
                    }

                    cargando = true
                    scope.launch {
                        try {
                            val respuesta = RetrofitClient.api.register(
                                RegisterRequest(nombre = nombre, email = normalizarCorreo(email), password = password)
                            )
                            if (respuesta.isSuccessful) {
                                onRegistroExitoso()
                            } else {
                                val error = errorDeContrasena(
                                    codigo = respuesta.code(),
                                    cuerpo = respuesta.errorBody()?.string(),
                                    mensajeGeneral = "No se pudo crear la cuenta. Inténtalo de nuevo.",
                                    mensajesPorCodigo = mapOf(409 to "Ese correo ya está registrado")
                                )
                                mensajeError = error.mensaje
                                reglasServidor = error.reglas
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            mensajeError = mensajeDeExcepcion(e)
                        } finally {
                            cargando = false
                        }
                    }
                },
                // Solo se puede enviar si la contraseña cumple todas las reglas
                enabled = !cargando && validacion.valida,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PuAccent,
                    contentColor = PuAccentDark
                )
            ) {
                Text(if (cargando) "Creando cuenta..." else "Crear cuenta", fontWeight = FontWeight.Medium)
            }

            if (mensajeError.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = mensajeError, color = PuAccentMid, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = onVolverAlLoginClick) {
                Text("¿Ya tienes cuenta? Inicia sesión", color = PuAccent, fontSize = 13.sp)
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14110F)
@Composable
fun RegisterScreenPreview() {
    RegisterScreen()
}
