package com.example.pulseup.presentation.plan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.pulseup.domain.model.EjercicioPlan
import com.example.pulseup.domain.model.MAX_EJERCICIOS_POR_DIA
import com.example.pulseup.presentation.componentes.EstadoCarga
import com.example.pulseup.presentation.componentes.EstadoError
import com.example.pulseup.presentation.componentes.EtiquetaPu
import com.example.pulseup.presentation.componentes.GaleriaFotos
import com.example.pulseup.presentation.componentes.ImagenRemota
import com.example.pulseup.presentation.componentes.PantallaPu
import com.example.pulseup.presentation.componentes.coloresCampoPu
import com.example.pulseup.presentation.ejercicios.nombreGrupoMuscular
import com.example.pulseup.presentation.ejercicios.textoDescansoPlan
import com.example.pulseup.presentation.ejercicios.textoSeriesPlan
import com.example.pulseup.presentation.ejercicios.textosRecomendacion
import com.example.pulseup.ui.theme.PuAccent
import com.example.pulseup.ui.theme.PuAccentDark
import com.example.pulseup.ui.theme.PuAccentMid
import com.example.pulseup.ui.theme.PuBgCard
import com.example.pulseup.ui.theme.PuBorder
import com.example.pulseup.ui.theme.PuRojo
import com.example.pulseup.ui.theme.PuTextMuted
import com.example.pulseup.ui.theme.PuTextPrimary
import com.example.pulseup.ui.theme.PuTextSecondary

@Composable
fun PlanDiaScreen(
    viewModel: PlanDiaViewModel,
    onVolver: () -> Unit,
    onAgregarEjercicio: () -> Unit,
    onVerEjercicio: (Int) -> Unit
) {
    val estado by viewModel.estado.collectAsState()

    PantallaPu(titulo = "Plan del ${estado.nombreDia}", onVolver = onVolver) {
        when {
            estado.cargando && estado.dia == null -> EstadoCarga()
            estado.error != null -> EstadoError(estado.error!!, viewModel::cargar)
            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { Encabezado(estado) }
                items(estado.notas) { nota -> TarjetaNota(nota, onCerrar = { viewModel.cerrarNota(nota) }) }
                items(estado.ejercicios, key = { it.itemId }) { e ->
                    TarjetaEjercicioPlan(
                        e = e,
                        habilitada = !estado.ocupado,
                        onEditar = { viewModel.abrirEdicion(e) },
                        onQuitar = { viewModel.pedirQuitar(e) },
                        onVerFotos = { viewModel.abrirFotos(e) },
                        calorias = textoCaloriasEjercicio(e.caloriasAprox, estado.sinPerfil)
                    )
                }
                item {
                    Button(
                        onClick = onAgregarEjercicio,
                        enabled = !estado.ocupado && !estado.lleno,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PuAccent, contentColor = PuAccentDark),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) { Text(if (estado.ocupado) "Guardando..." else "Agregar ejercicio") }
                    if (estado.lleno) {
                        Text(
                            "Máximo $MAX_EJERCICIOS_POR_DIA ejercicios por día.",
                            color = PuTextMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }
        }
    }

    estado.edicion?.let { edicion ->
        DialogoEdicion(
            e = edicion,
            onSeries = viewModel::cambiarSeries,
            onRepeticiones = viewModel::cambiarRepeticiones,
            onPeso = viewModel::cambiarPeso,
            onDescanso = viewModel::cambiarDescanso,
            onGuardar = viewModel::guardarEdicion,
            onCerrar = viewModel::cerrarEdicion
        )
    }

    estado.fotos?.let { fotos ->
        DialogoFotos(
            fotos = fotos,
            onReintentar = viewModel::reintentarFotos,
            onVerComoSeHace = {
                viewModel.cerrarFotos()
                onVerEjercicio(fotos.ejercicioId)
            },
            onCerrar = viewModel::cerrarFotos
        )
    }

    estado.porQuitar?.let { item ->
        AlertDialog(
            onDismissRequest = viewModel::cancelarQuitar,
            containerColor = PuBgCard,
            title = { Text("¿Quitar ${item.nombre}?", color = PuTextPrimary, fontSize = 18.sp) },
            text = {
                Text(
                    "Se quita del plan del ${estado.nombreDia}. Si era el último ejercicio, el día queda en descanso.",
                    color = PuTextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmarQuitar, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Quitar", color = PuRojo)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelarQuitar, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Cancelar", color = PuAccent)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Encabezado(estado: PlanDiaUiState) {
    val rutina = estado.dia?.rutina
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (rutina == null) {
            Text(
                "Día de descanso. Agrega un ejercicio para empezar a entrenar este día.",
                color = PuTextMuted,
                fontSize = 14.sp
            )
        } else {
            Text(rutina.nombre, color = PuTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Medium)
            val chips: @Composable () -> Unit = {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rutina.gruposMusculares.forEach { EtiquetaPu(nombreGrupoMuscular(it)) }
                }
            }
            // Total del día a la derecha de los chips (o debajo si no cabe); sin ejercicios no se muestra
            val total = textoTotalCalorias(estado.totalCalorias)
            if (total != null) {
                FilaChipsConInsignia(
                    chips = chips,
                    insignia = { InsigniaCalorias(total) },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                chips()
            }
            Text("Toca un ejercicio para editarlo", color = PuTextMuted, fontSize = 12.sp)
        }
    }
}

/**
 * Fila de un ejercicio del plan: tocar la tarjeta abre la edición, tocar la foto abre sus fotos
 * y la papelera pide confirmación para quitarlo. Los tres clics son independientes.
 */
@Composable
fun TarjetaEjercicioPlan(
    e: EjercicioPlan,
    habilitada: Boolean,
    onEditar: () -> Unit,
    onQuitar: () -> Unit,
    onVerFotos: () -> Unit,
    /** "≈ 30 kcal", "Sin estimación de calorías" o null (sin perfil: lo explica la insignia del día). */
    calorias: String? = null
) {
    val forma = RoundedCornerShape(12.dp)
    Card(
        shape = forma,
        colors = CardDefaults.cardColors(containerColor = PuBgCard),
        border = BorderStroke(0.5.dp, PuBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .clickable(enabled = habilitada, role = Role.Button, onClick = onEditar)
            .semantics { contentDescription = "Editar ${e.nombre}" }
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ImagenRemota(
                url = e.imagenMiniatura,
                descripcion = null,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button, onClick = onVerFotos)
                    .semantics { contentDescription = "Ver fotos de ${e.nombre}" }
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(e.nombre, color = PuTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text(textoSeriesPlan(e.series, e.repeticiones, e.unidad, e.pesoKg), color = PuAccentMid, fontSize = 14.sp)
                textoDescansoPlan(e.descansoSeg)?.let { Text(it, color = PuTextMuted, fontSize = 12.sp) }
                calorias?.let { LineaCalorias(it) }
            }
            IconButton(onClick = onQuitar, enabled = habilitada) {
                Icon(Icons.Default.Delete, contentDescription = "Quitar ${e.nombre}", tint = PuTextMuted)
            }
        }
    }
}

/** Ventana con las fotos del ejercicio, igual que la galería del detalle, y el acceso al detalle completo. */
@Composable
private fun DialogoFotos(
    fotos: FotosEjercicio,
    onReintentar: () -> Unit,
    onVerComoSeHace: () -> Unit,
    onCerrar: () -> Unit
) {
    Dialog(onDismissRequest = onCerrar) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PuBgCard),
            border = BorderStroke(0.5.dp, PuBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(fotos.nombre, color = PuTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                when {
                    fotos.cargando -> Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) { CircularProgressIndicator(color = PuAccent) }
                    fotos.error != null -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("No se pudieron cargar las fotos: ${fotos.error}", color = PuRojo, fontSize = 14.sp)
                        OutlinedButton(
                            onClick = onReintentar,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, PuAccent),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("Reintentar", color = PuAccent) }
                    }
                    fotos.sinFotos -> Text(
                        "Este ejercicio todavía no tiene fotos",
                        color = PuTextSecondary,
                        fontSize = 14.sp
                    )
                    else -> GaleriaFotos(fotos.imagenes, fotos.nombre, altura = 260.dp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TextButton(onClick = onCerrar, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Cerrar", color = PuTextMuted)
                    }
                    Button(
                        onClick = onVerComoSeHace,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PuAccent, contentColor = PuAccentDark),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Ver cómo se hace") }
                }
            }
        }
    }
}

@Composable
private fun DialogoEdicion(
    e: EdicionEjercicio,
    onSeries: (String) -> Unit,
    onRepeticiones: (String) -> Unit,
    onPeso: (String) -> Unit,
    onDescanso: (String) -> Unit,
    onGuardar: () -> Unit,
    onCerrar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCerrar,
        containerColor = PuBgCard,
        title = { Text(e.item.nombre, color = PuTextPrimary, fontSize = 18.sp) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GuiaRecomendacion(e)
                if (!e.esCardio) Campo("Series", e.series, onSeries, numerico = true)
                Campo(etiquetaRepeticiones(e.item.unidad), e.repeticiones, onRepeticiones, numerico = e.item.unidad != "repeticiones")
                if (!e.esCardio) {
                    Campo("Peso (kg, opcional)", e.peso, onPeso, numerico = true, decimal = true)
                    Campo("Descanso (segundos)", e.descanso, onDescanso, numerico = true)
                }
                e.error?.let { Text(it, color = PuRojo, fontSize = 13.sp) }
            }
        },
        confirmButton = {
            TextButton(onClick = onGuardar, enabled = !e.guardando, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(if (e.guardando) "Guardando..." else "Guardar", color = PuAccent)
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar, enabled = !e.guardando, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = PuTextMuted)
            }
        }
    )
}

/** La recomendación es solo una guía: el usuario puede poner otros valores. */
@Composable
private fun GuiaRecomendacion(e: EdicionEjercicio) {
    val r = e.recomendacion
    when {
        e.cargandoRecomendacion -> Text("Buscando tu recomendación...", color = PuTextMuted, fontSize = 13.sp)
        r == null -> Text(
            "Este ejercicio no tiene recomendación para ti; elige los valores que prefieras.",
            color = PuTextMuted,
            fontSize = 13.sp
        )
        else -> {
            val t = textosRecomendacion(r)
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = PuAccentDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Guía · ${t.titulo}", color = PuAccentMid, fontSize = 12.sp)
                    Text(t.principal, color = PuTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    t.peso?.let { Text("Peso sugerido: $it", color = PuTextSecondary, fontSize = 13.sp) }
                    t.descanso?.let { Text(it, color = PuTextSecondary, fontSize = 13.sp) }
                    Text("Es una guía: puedes cambiar los valores.", color = PuAccentMid, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun Campo(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    numerico: Boolean,
    decimal: Boolean = false
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = when {
                decimal -> KeyboardType.Decimal
                numerico -> KeyboardType.Number
                else -> KeyboardType.Text
            }
        ),
        shape = RoundedCornerShape(10.dp),
        colors = coloresCampoPu(),
        modifier = Modifier.fillMaxWidth()
    )
}
