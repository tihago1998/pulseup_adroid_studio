package com.example.pulseup.data.local

import android.content.Context
import com.example.pulseup.domain.repository.PreferenciasSuenoRepository
import java.time.LocalTime

/** SharedPreferences del teléfono: la hora se guarda como minutos desde la medianoche. Nada va al servidor. */
class PreferenciasSuenoLocal(contexto: Context) : PreferenciasSuenoRepository {

    private val preferencias = contexto.applicationContext.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)

    override fun leerHoraDespertar(): LocalTime? {
        val minutos = preferencias.getInt(CLAVE_HORA_DESPERTAR, -1)
        return if (minutos in 0 until 24 * 60) LocalTime.of(minutos / 60, minutos % 60) else null
    }

    override fun guardarHoraDespertar(hora: LocalTime) {
        preferencias.edit().putInt(CLAVE_HORA_DESPERTAR, hora.hour * 60 + hora.minute).apply()
    }

    private companion object {
        const val ARCHIVO = "pulseup_bienestar"
        const val CLAVE_HORA_DESPERTAR = "hora_despertar_minutos"
    }
}
