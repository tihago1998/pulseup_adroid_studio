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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pulseup.presentation.componentes.PantallaPu
import com.example.pulseup.ui.theme.PuAccent
import com.example.pulseup.ui.theme.PuAccentDark
import com.example.pulseup.ui.theme.PuBgCard
import com.example.pulseup.ui.theme.PuBorder
import com.example.pulseup.ui.theme.PuTextMuted
import com.example.pulseup.ui.theme.PuTextPrimary
import com.example.pulseup.ui.theme.PuTextSecondary

/** Aviso que acompaña a todo el contenido de Bienestar. */
const val AVISO_BIENESTAR = "Contenido informativo. No reemplaza la guía de un profesional de la salud."

/** Menú de Bienestar: Sueño, Dormir mejor y Videos y enlaces. Todo funciona dentro de la app. */
@Composable
fun BienestarScreen(
    onVolver: () -> Unit,
    onSuenoClick: () -> Unit,
    onDormirMejorClick: () -> Unit,
    onVideosClick: () -> Unit
) {
    PantallaPu(titulo = "Bienestar", onVolver = onVolver) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Duerme mejor y entrena donde quieras.", color = PuTextSecondary, fontSize = 15.sp)
            TarjetaBienestar(Icons.Default.Bedtime, "Sueño", "Calcula a qué hora acostarte", onSuenoClick)
            TarjetaBienestar(Icons.Default.Hotel, "Dormir mejor", "Hábitos que cambian tu noche", onDormirMejorClick)
            TarjetaBienestar(Icons.Default.PlayCircle, "Videos y enlaces", "Calistenia, gimnasio y en casa", onVideosClick)
            Text(
                AVISO_BIENESTAR,
                color = PuTextMuted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun TarjetaBienestar(icono: ImageVector, titulo: String, subtitulo: String, onClick: () -> Unit) {
    val forma = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clip(forma)
            .background(PuBgCard)
            .border(0.5.dp, PuBorder, forma)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(PuAccentDark)
        ) {
            Icon(icono, contentDescription = null, tint = PuAccent, modifier = Modifier.size(24.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(titulo, color = PuTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(subtitulo, color = PuTextSecondary, fontSize = 13.sp)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = PuTextMuted)
    }
}
