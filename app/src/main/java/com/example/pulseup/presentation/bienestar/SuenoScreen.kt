package com.example.pulseup.presentation.bienestar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.selection.toggleable
import com.example.pulseup.domain.model.OpcionSueno
import com.example.pulseup.domain.model.formatoHora12
import com.example.pulseup.domain.model.textoDuracionSueno
import com.example.pulseup.presentation.componentes.PantallaPu
import com.example.pulseup.ui.theme.PuAccent
import com.example.pulseup.ui.theme.PuAccentDark
import com.example.pulseup.ui.theme.PuBgCard
import com.example.pulseup.ui.theme.PuBorder
import com.example.pulseup.ui.theme.PuTextMuted
import com.example.pulseup.ui.theme.PuTextPrimary
import com.example.pulseup.ui.theme.PuTextSecondary
import kotlinx.coroutines.delay
import java.time.LocalTime

private const val TEXTO_CICLOS =
    "Un ciclo de sueño dura en promedio unos 90 minutos, pero varía entre personas y durante la noche. " +
        "Estos horarios son una estimación orientativa. Los adultos deben dormir 7 horas o más de forma regular."

private const val TEXTO_DORMIRSE = "Se suman unos 15 minutos para quedarte dormido (un supuesto aproximado)."

/** Calculadora de sueño: a qué hora acostarse para despertar a una hora, o "Dormir ahora". */
@Composable
fun SuenoScreen(viewModel: SuenoViewModel, onVolver: () -> Unit) {
    val estado by viewModel.estado.collectAsState()
    var elegirHora by remember { mutableStateOf(false) }

    // Con "Dormir ahora" el cálculo sigue a la hora del teléfono
    LaunchedEffect(estado.dormirAhora) {
        while (estado.dormirAhora) {
            viewModel.actualizarHoraActual()
            delay(30_000)
        }
    }

    if (elegirHora) {
        DialogoHora(
            inicial = estado.horaDespertar,
            onCancelar = { elegirHora = false },
            onAceptar = {
                elegirHora = false
                viewModel.elegirHoraDespertar(it)
            }
        )
    }

    PantallaPu(titulo = "Sueño", onVolver = onVolver) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // "Dormir ahora": toda la fila se toca (48 dp o más)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PuBgCard)
                    .toggleable(
                        value = estado.dormirAhora,
                        role = Role.Switch,
                        onValueChange = viewModel::cambiarDormirAhora
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Dormir ahora", color = PuTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Text("A qué hora despertar si te acuestas ya", color = PuTextSecondary, fontSize = 13.sp)
                }
                Switch(
                    checked = estado.dormirAhora,
                    onCheckedChange = null,
                    colors = SwitchDefaults.colors(checkedTrackColor = PuAccent, checkedThumbColor = PuAccentDark)
                )
            }

            if (estado.dormirAhora) {
                Text(
                    "Si te acuestas ahora (${formatoHora12(estado.horaActual)}), conviene despertar a las:",
                    color = PuTextSecondary,
                    fontSize = 15.sp
                )
            } else {
                Text("Quiero despertar a las", color = PuTextSecondary, fontSize = 15.sp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PuBgCard)
                        .border(0.5.dp, PuAccent, RoundedCornerShape(12.dp))
                        .clickable { elegirHora = true }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Alarm, contentDescription = null, tint = PuAccent)
                    Text(
                        formatoHora12(estado.horaDespertar),
                        color = PuTextPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Text("Cambiar", color = PuAccent, fontSize = 14.sp)
                }
                Text("Conviene acostarte a las:", color = PuTextSecondary, fontSize = 15.sp)
            }

            estado.opciones.forEach { TarjetaOpcion(it) }

            Text(TEXTO_CICLOS, color = PuTextSecondary, fontSize = 13.sp, lineHeight = 19.sp)
            Text(TEXTO_DORMIRSE, color = PuTextMuted, fontSize = 12.sp)
            Text(AVISO_BIENESTAR, color = PuTextMuted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun TarjetaOpcion(opcion: OpcionSueno) {
    val forma = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(if (opcion.recomendada) PuAccentDark else PuBgCard)
            .border(if (opcion.recomendada) 1.dp else 0.5.dp, if (opcion.recomendada) PuAccent else PuBorder, forma)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(formatoHora12(opcion.hora), color = PuTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Medium)
            Text(
                "${opcion.ciclos} ciclos · ${textoDuracionSueno(opcion.minutosSueno)}",
                color = PuTextSecondary,
                fontSize = 13.sp
            )
        }
        if (opcion.recomendada) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(PuAccent)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("Recomendado", color = PuAccentDark, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogoHora(inicial: LocalTime, onCancelar: () -> Unit, onAceptar: (LocalTime) -> Unit) {
    val estadoHora = rememberTimePickerState(
        initialHour = inicial.hour,
        initialMinute = inicial.minute,
        is24Hour = false
    )
    AlertDialog(
        onDismissRequest = onCancelar,
        containerColor = PuBgCard,
        title = { Text("Hora de despertar", color = PuTextPrimary) },
        text = { TimePicker(state = estadoHora) },
        confirmButton = {
            TextButton(
                onClick = { onAceptar(LocalTime.of(estadoHora.hour, estadoHora.minute)) },
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("Aceptar", color = PuAccent) }
        },
        dismissButton = {
            TextButton(onClick = onCancelar, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = PuTextPrimary)
            }
        }
    )
}
