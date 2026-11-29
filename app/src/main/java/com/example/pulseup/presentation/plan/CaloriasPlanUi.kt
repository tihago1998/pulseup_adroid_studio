package com.example.pulseup.presentation.plan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pulseup.ui.theme.PuAccent
import com.example.pulseup.ui.theme.PuAccentDark
import com.example.pulseup.ui.theme.PuAccentMid
import com.example.pulseup.ui.theme.PuTextPrimary
import com.example.pulseup.ui.theme.PuTextSecondary

/** Llama + "≈ 30 kcal" (mismo ícono que la lista de ejercicios). */
@Composable
fun LineaCalorias(texto: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = PuAccent, modifier = Modifier.size(16.dp))
        Text(texto, color = PuTextSecondary, fontSize = 12.sp)
    }
}

/** Insignia del total del día: llama, "≈ 180 kcal" y la leyenda "Total del día", sobre lila oscuro. */
@Composable
fun InsigniaCalorias(texto: String, modifier: Modifier = Modifier) {
    val forma = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .clip(forma)
            .background(PuAccentDark)
            .border(BorderStroke(0.5.dp, PuAccent), forma)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = PuAccent, modifier = Modifier.size(20.dp))
        Column {
            Text(texto, color = PuTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text("Total del día", color = PuAccentMid, fontSize = 11.sp)
        }
    }
}

/**
 * Los chips de grupo muscular y, a la derecha en la misma fila, la [insignia]. Si los chips no dejan
 * sitio (muchos grupos), la insignia pasa a una fila propia justo debajo, alineada a la derecha.
 */
@Composable
fun FilaChipsConInsignia(
    chips: @Composable () -> Unit,
    insignia: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Layout(content = { chips(); insignia() }, modifier = modifier) { medibles, restricciones ->
        val ancho = restricciones.maxWidth
        val separacion = 8.dp.roundToPx()
        val libre = Constraints(maxWidth = ancho)
        val insigniaMedida = medibles[1].measure(libre)
        val anchoChips = medibles[0].maxIntrinsicWidth(Constraints.Infinity)

        if (insigniaEnLaMismaFila(anchoChips, insigniaMedida.width, separacion, ancho)) {
            val chipsMedidos = medibles[0].measure(Constraints(maxWidth = (ancho - insigniaMedida.width - separacion).coerceAtLeast(0)))
            val alto = maxOf(chipsMedidos.height, insigniaMedida.height)
            layout(ancho, alto) {
                chipsMedidos.placeRelative(0, (alto - chipsMedidos.height) / 2)
                insigniaMedida.placeRelative(ancho - insigniaMedida.width, (alto - insigniaMedida.height) / 2)
            }
        } else {
            val chipsMedidos = medibles[0].measure(libre)
            val espacio = if (chipsMedidos.height > 0) separacion else 0
            layout(ancho, chipsMedidos.height + espacio + insigniaMedida.height) {
                chipsMedidos.placeRelative(0, 0)
                insigniaMedida.placeRelative(ancho - insigniaMedida.width, chipsMedidos.height + espacio)
            }
        }
    }
}
