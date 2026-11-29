package com.example.pulseup.domain.model

import java.time.LocalTime

/** Duración promedio de un ciclo de sueño (varía entre personas y durante la noche). */
const val MINUTOS_POR_CICLO = 90L

/** Supuesto aproximado de lo que se tarda en dormirse. */
const val MINUTOS_PARA_DORMIRSE = 15L

/** Los adultos deben dormir 7 horas o más: nunca se ofrecen opciones más cortas. */
const val MINUTOS_SUENO_MINIMO = 7 * 60L

/** Ciclos que se ofrecen: 6 (9 h) y 5 (7 h 30 min). 5 es la recomendada. */
val CICLOS_SUENO = listOf(6, 5)
const val CICLOS_RECOMENDADOS = 5

/** Hora de despertar por defecto: 6:00 a. m. */
val HORA_DESPERTAR_POR_DEFECTO: LocalTime = LocalTime.of(6, 0)

/** Una opción: la hora (de acostarse o de despertar), cuántos ciclos y cuánto se duerme. */
data class OpcionSueno(
    val hora: LocalTime,
    val ciclos: Int,
    val minutosSueno: Long,
    val recomendada: Boolean
)

private fun minutosDormidos(ciclos: Int): Long = ciclos * MINUTOS_POR_CICLO

/** Solo los ciclos que dan 7 horas o más de sueño. */
private fun ciclosValidos(ciclos: List<Int>): List<Int> =
    ciclos.filter { minutosDormidos(it) >= MINUTOS_SUENO_MINIMO }

/**
 * A qué hora acostarse para despertar a [despertar]:
 * acostarse = despertar − (ciclos × 90 min + 15 min). LocalTime da la vuelta a la medianoche sola.
 * Orden: de la más temprana (6 ciclos) a la más tarde (5 ciclos).
 */
fun horasParaAcostarse(despertar: LocalTime, ciclos: List<Int> = CICLOS_SUENO): List<OpcionSueno> =
    ciclosValidos(ciclos).sortedDescending().map { c ->
        OpcionSueno(
            hora = despertar.minusMinutes(minutosDormidos(c) + MINUTOS_PARA_DORMIRSE),
            ciclos = c,
            minutosSueno = minutosDormidos(c),
            recomendada = c == CICLOS_RECOMENDADOS
        )
    }

/**
 * "Dormir ahora": a qué hora despertar si me acuesto a [ahora]:
 * despertar = ahora + 15 min + ciclos × 90 min. Orden: 5 ciclos y luego 6.
 */
fun horasParaDespertar(ahora: LocalTime, ciclos: List<Int> = CICLOS_SUENO): List<OpcionSueno> =
    ciclosValidos(ciclos).sorted().map { c ->
        OpcionSueno(
            hora = ahora.plusMinutes(MINUTOS_PARA_DORMIRSE + minutosDormidos(c)),
            ciclos = c,
            minutosSueno = minutosDormidos(c),
            recomendada = c == CICLOS_RECOMENDADOS
        )
    }

/** Hora de 12 horas en español: "10:15 p. m.", "6:00 a. m.", "12:00 a. m." (medianoche). */
fun formatoHora12(hora: LocalTime): String {
    val h = hora.hour % 12
    val sufijo = if (hora.hour < 12) "a. m." else "p. m."
    return "${if (h == 0) 12 else h}:${hora.minute.toString().padStart(2, '0')} $sufijo"
}

/** "9 h", "7 h 30 min". */
fun textoDuracionSueno(minutos: Long): String {
    val h = minutos / 60
    val m = minutos % 60
    return if (m == 0L) "$h h" else "$h h $m min"
}
