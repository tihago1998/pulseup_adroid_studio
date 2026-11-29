package com.example.pulseup.presentation.bienestar

import com.example.pulseup.domain.model.formatoHora12
import com.example.pulseup.domain.repository.PreferenciasSuenoRepository
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalTime

class SuenoViewModelTest {

    private class PreferenciasFalsas(var hora: LocalTime? = null) : PreferenciasSuenoRepository {
        override fun leerHoraDespertar(): LocalTime? = hora
        override fun guardarHoraDespertar(hora: LocalTime) { this.hora = hora }
    }

    @Test
    fun `sin hora guardada usa las 6 y muestra 8 45 pm y 10 15 pm`() {
        val vm = SuenoViewModel(PreferenciasFalsas()) { LocalTime.of(21, 0) }
        assertEquals(LocalTime.of(6, 0), vm.estado.value.horaDespertar)
        assertEquals(listOf("8:45 p. m.", "10:15 p. m."), vm.estado.value.opciones.map { formatoHora12(it.hora) })
    }

    @Test
    fun `usa y guarda la ultima hora elegida`() {
        val prefs = PreferenciasFalsas(LocalTime.of(7, 0))
        val vm = SuenoViewModel(prefs) { LocalTime.of(21, 0) }
        assertEquals(LocalTime.of(7, 0), vm.estado.value.horaDespertar)
        vm.elegirHoraDespertar(LocalTime.of(5, 30))
        assertEquals(LocalTime.of(5, 30), prefs.hora)
        assertEquals(listOf("8:15 p. m.", "9:45 p. m."), vm.estado.value.opciones.map { formatoHora12(it.hora) })
    }

    @Test
    fun `dormir ahora calcula desde la hora del reloj`() {
        val vm = SuenoViewModel(PreferenciasFalsas()) { LocalTime.of(23, 10, 42) }
        vm.cambiarDormirAhora(true)
        // 11:10 p. m. + 7 h 45 min = 6:55 a. m.; + 9 h 15 min = 8:25 a. m.
        assertEquals(listOf("6:55 a. m.", "8:25 a. m."), vm.estado.value.opciones.map { formatoHora12(it.hora) })
    }
}
