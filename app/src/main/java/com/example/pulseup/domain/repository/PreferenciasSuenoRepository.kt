package com.example.pulseup.domain.repository

import java.time.LocalTime

/** Guarda solo en el teléfono la última hora de despertar elegida en la calculadora de sueño. */
interface PreferenciasSuenoRepository {
    /** null si todavía no se eligió ninguna. */
    fun leerHoraDespertar(): LocalTime?

    fun guardarHoraDespertar(hora: LocalTime)
}
