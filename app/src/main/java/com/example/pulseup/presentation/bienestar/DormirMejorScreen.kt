package com.example.pulseup.presentation.bienestar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pulseup.domain.model.CONSEJOS_SUENO
import com.example.pulseup.domain.model.ConsejoSueno
import com.example.pulseup.presentation.componentes.PantallaPu
import com.example.pulseup.ui.theme.PuAccent
import com.example.pulseup.ui.theme.PuBgCard
import com.example.pulseup.ui.theme.PuTextMuted
import com.example.pulseup.ui.theme.PuTextPrimary
import com.example.pulseup.ui.theme.PuTextSecondary

/** Íconos de los 8 consejos, en el mismo orden que CONSEJOS_SUENO. */
private val ICONOS_CONSEJOS: List<ImageVector> = listOf(
    Icons.Default.Schedule,      // Horario regular
    Icons.Default.LocalCafe,     // Cafeína
    Icons.Default.LocalBar,      // Alcohol
    Icons.Default.PhoneAndroid,  // Pantallas
    Icons.Default.Bed,           // Tu cuarto
    Icons.Default.Restaurant,    // Cena
    Icons.Default.FitnessCenter, // Ejercicio
    Icons.Default.Snooze         // Siestas
)

/** "Dormir mejor": 8 tarjetas que se despliegan al tocarlas. */
@Composable
fun DormirMejorScreen(onVolver: () -> Unit) {
    PantallaPu(titulo = "Dormir mejor", onVolver = onVolver) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Toca un hábito para leerlo.", color = PuTextSecondary, fontSize = 14.sp)
            CONSEJOS_SUENO.forEachIndexed { i, consejo ->
                TarjetaConsejo(i + 1, consejo, ICONOS_CONSEJOS.getOrElse(i) { Icons.Default.Bed })
            }
            Text(
                "Son recomendaciones generales para adultos sanos. Si tienes insomnio frecuente o dudas, " +
                    "consulta a un profesional de la salud.",
                color = PuTextSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                "Basado en Harvard Health y la Academia Americana de Medicina del Sueño.",
                color = PuTextMuted,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun TarjetaConsejo(numero: Int, consejo: ConsejoSueno, icono: ImageVector) {
    var abierta by rememberSaveable(numero) { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(PuBgCard)
            .clickable { abierta = !abierta }
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icono, contentDescription = null, tint = PuAccent, modifier = Modifier.size(24.dp))
            Text(
                "$numero. ${consejo.titulo}",
                color = PuTextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Icon(
                if (abierta) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = if (abierta) "Ocultar" else "Mostrar",
                tint = PuTextMuted
            )
        }
        AnimatedVisibility(visible = abierta) {
            Text(
                consejo.texto,
                color = PuTextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(start = 36.dp, top = 6.dp, bottom = 2.dp)
            )
        }
    }
}
