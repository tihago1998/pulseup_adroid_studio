package com.example.pulseup.presentation.bienestar

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.OndemandVideo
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pulseup.domain.model.CategoriaEnlace
import com.example.pulseup.domain.model.EnlaceEntrenamiento
import com.example.pulseup.domain.model.enlacesDe
import com.example.pulseup.presentation.componentes.ChipPu
import com.example.pulseup.presentation.componentes.PantallaPu
import com.example.pulseup.ui.theme.PuAccent
import com.example.pulseup.ui.theme.PuAccentDark
import com.example.pulseup.ui.theme.PuBgCard
import com.example.pulseup.ui.theme.PuBorder
import com.example.pulseup.ui.theme.PuTextMuted
import com.example.pulseup.ui.theme.PuTextPrimary
import com.example.pulseup.ui.theme.PuTextSecondary

private const val AVISO_ENLACES =
    "Enlaces externos de terceros. PulseUp no está afiliada a estos canales ni recibe nada de ellos. " +
        "Algunos ofrecen servicios de pago."

/** "Videos y enlaces": chips de categoría y la lista fija de canales (se ve sin internet). */
@Composable
fun VideosScreen(onVolver: () -> Unit) {
    val contexto = LocalContext.current
    var categoria by rememberSaveable { mutableStateOf(CategoriaEnlace.entries.first()) }

    PantallaPu(titulo = "Videos y enlaces", onVolver = onVolver) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CategoriaEnlace.entries.forEach { c ->
                    ChipPu(
                        texto = c.nombre,
                        seleccionado = c == categoria,
                        modifier = Modifier.heightIn(min = 48.dp),
                        onClick = { categoria = c }
                    )
                }
            }
            enlacesDe(categoria).forEach { enlace ->
                TarjetaEnlace(enlace, onClick = { abrirEnlace(contexto, enlace.url) })
            }
            Text(AVISO_ENLACES, color = PuTextSecondary, fontSize = 13.sp, lineHeight = 19.sp)
            Text("Para abrir un enlace necesitas conexión a internet.", color = PuTextMuted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun TarjetaEnlace(enlace: EnlaceEntrenamiento, onClick: () -> Unit) {
    val forma = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(forma)
            .background(PuBgCard)
            .border(0.5.dp, PuBorder, forma)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(PuAccentDark)
        ) {
            Icon(Icons.Default.OndemandVideo, contentDescription = null, tint = PuAccent, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(enlace.nombre, color = PuTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(enlace.descripcion, color = PuTextSecondary, fontSize = 13.sp)
        }
        Icon(
            Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = "Abrir enlace externo",
            tint = PuTextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * Abre el enlace con ACTION_VIEW: Android elige la app de YouTube si está instalada o, si no, el
 * navegador. Si no hay ninguna app que lo abra, muestra un aviso breve en vez de fallar.
 */
private fun abrirEnlace(contexto: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    try {
        contexto.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(contexto, "No hay una app para abrir este enlace.", Toast.LENGTH_SHORT).show()
    } catch (e: SecurityException) {
        Toast.makeText(contexto, "No se pudo abrir el enlace.", Toast.LENGTH_SHORT).show()
    }
}
