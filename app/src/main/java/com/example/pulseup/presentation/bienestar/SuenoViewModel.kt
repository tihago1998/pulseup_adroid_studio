package com.example.pulseup.presentation.bienestar

import androidx.lifecycle.ViewModel
import com.example.pulseup.domain.model.HORA_DESPERTAR_POR_DEFECTO
import com.example.pulseup.domain.model.OpcionSueno
import com.example.pulseup.domain.model.horasParaAcostarse
import com.example.pulseup.domain.model.horasParaDespertar
import com.example.pulseup.domain.repository.PreferenciasSuenoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalTime

data class SuenoUiState(
    /** Hora a la que quiero despertar (la última elegida o 6:00 a. m.). */
    val horaDespertar: LocalTime = HORA_DESPERTAR_POR_DEFECTO,
    /** "Dormir ahora": calcula a qué hora despertar si me acuesto ya. */
    val dormirAhora: Boolean = false,
    /** Hora del teléfono usada en "Dormir ahora" (sin segundos). */
    val horaActual: LocalTime = LocalTime.MIDNIGHT
) {
    /** Horas para acostarse, o para despertar en "Dormir ahora". Nunca menos de 7 h de sueño. */
    val opciones: List<OpcionSueno>
        get() = if (dormirAhora) horasParaDespertar(horaActual) else horasParaAcostarse(horaDespertar)
}

class SuenoViewModel(
    private val preferencias: PreferenciasSuenoRepository,
    private val reloj: () -> LocalTime = { LocalTime.now() }
) : ViewModel() {

    private val _estado = MutableStateFlow(
        SuenoUiState(
            horaDespertar = preferencias.leerHoraDespertar() ?: HORA_DESPERTAR_POR_DEFECTO,
            horaActual = ahora()
        )
    )
    val estado: StateFlow<SuenoUiState> = _estado.asStateFlow()

    private fun ahora(): LocalTime = reloj().withSecond(0).withNano(0)

    fun elegirHoraDespertar(hora: LocalTime) {
        val sinSegundos = hora.withSecond(0).withNano(0)
        preferencias.guardarHoraDespertar(sinSegundos)
        _estado.update { it.copy(horaDespertar = sinSegundos) }
    }

    fun cambiarDormirAhora(activo: Boolean) = _estado.update { it.copy(dormirAhora = activo, horaActual = ahora()) }

    /** La pantalla lo llama cada cierto tiempo para que "Dormir ahora" siga a la hora del teléfono. */
    fun actualizarHoraActual() = _estado.update { it.copy(horaActual = ahora()) }
}
