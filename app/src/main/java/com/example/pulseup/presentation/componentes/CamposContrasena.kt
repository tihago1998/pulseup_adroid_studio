package com.example.pulseup.presentation.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pulseup.domain.model.ReglaContrasena
import com.example.pulseup.domain.model.ValidacionContrasena
import com.example.pulseup.ui.theme.PuAccent
import com.example.pulseup.ui.theme.PuRojo
import com.example.pulseup.ui.theme.PuTextMuted
import com.example.pulseup.ui.theme.PuTextPrimary

/**
 * Teclado de contraseña sin autocorrección: Android no sugiere ni aprende lo que se escribe
 * (KeyboardType.Password ya pide a Gboard y otros que no lo guarden en su diccionario).
 */
val TECLADO_CONTRASENA = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false)

/** Teclado de correo (con @ a mano) sin autocorrección ni mayúscula inicial. */
val TECLADO_CORREO = KeyboardOptions(keyboardType = KeyboardType.Email, autoCorrectEnabled = false)

/** Campo de contraseña con el botón para mostrarla u ocultarla. */
@Composable
fun CampoContrasena(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    visible: Boolean,
    onAlternarVisible: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = TECLADO_CONTRASENA,
        trailingIcon = {
            IconButton(onClick = onAlternarVisible) {
                Icon(
                    if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (visible) "Ocultar contraseña" else "Mostrar contraseña",
                    tint = PuTextMuted
                )
            }
        },
        modifier = modifier.fillMaxWidth()
    )
}

/** Estado de una regla en la lista de requisitos. */
enum class EstadoRequisito { CUMPLIDO, PENDIENTE, RECHAZADO }

/**
 * Estado de cada regla: lo que dice la validación local y, encima, las reglas que el servidor
 * marcó como incumplidas en el último intento ([delServidor]).
 */
fun estadosRequisitos(
    validacion: ValidacionContrasena,
    delServidor: Set<ReglaContrasena>
): List<Pair<ReglaContrasena, EstadoRequisito>> = ReglaContrasena.entries.map { regla ->
    regla to when {
        regla in delServidor -> EstadoRequisito.RECHAZADO
        validacion.cumple(regla) -> EstadoRequisito.CUMPLIDO
        else -> EstadoRequisito.PENDIENTE
    }
}

/** Lista de requisitos que se marca mientras se escribe: ícono + texto (no solo color). */
@Composable
fun RequisitosContrasena(estados: List<Pair<ReglaContrasena, EstadoRequisito>>, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("La contraseña debe tener:", color = PuTextMuted, fontSize = 12.sp)
        estados.forEach { (regla, estado) ->
            val (icono, color, lectura) = when (estado) {
                EstadoRequisito.CUMPLIDO -> Triple(Icons.Default.CheckCircle, PuAccent, "cumplido")
                EstadoRequisito.PENDIENTE -> Triple(Icons.Default.RadioButtonUnchecked, PuTextMuted, "pendiente")
                EstadoRequisito.RECHAZADO -> Triple(Icons.Default.Cancel, PuRojo, "no cumplido")
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.clearAndSetSemantics { contentDescription = "${regla.texto}: $lectura" }
            ) {
                Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
                Text(
                    regla.texto,
                    color = if (estado == EstadoRequisito.CUMPLIDO) PuTextPrimary else color,
                    fontSize = 13.sp
                )
            }
        }
    }
}
