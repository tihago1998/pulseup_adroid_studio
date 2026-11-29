package com.example.pulseup.presentation.plan

import com.example.pulseup.presentation.ejercicios.TEXTO_SIN_PERFIL_CALORIAS
import com.example.pulseup.presentation.ejercicios.textoCalorias

// Lógica pura (sin Compose ni Android): total de calorías de un día del plan y sus textos.

/** Total de calorías de un día, listo para mostrar. */
sealed interface TotalCalorias {
    /** [parcial] = algún ejercicio del día no tiene estimación y no está incluido. */
    data class Estimado(val kcal: Int, val parcial: Boolean) : TotalCalorias
    /** Hay ejercicios, pero ninguno tiene estimación (y el usuario sí tiene perfil, o no se sabe). */
    data object SinEstimacion : TotalCalorias
    /** Ninguna estimación porque falta el perfil físico. */
    data object SinPerfil : TotalCalorias
    /** Día sin ejercicios (descanso): no se muestra nada. */
    data object SinEjercicios : TotalCalorias
}

/**
 * Total de un día a partir de las calorías de sus ejercicios ([calorias], una por ejercicio) y del
 * total que manda el backend ([totalBackend], calorias_dia_aprox). No recalcula nada:
 * - null o 0 en un ejercicio = sin estimación: no suma y marca el total como parcial;
 * - si el backend manda el total (> 0) se usa ese; si no, se suman las estimaciones del front;
 * - sin ninguna estimación: [TotalCalorias.SinPerfil] si falta el perfil, si no [TotalCalorias.SinEstimacion].
 */
fun totalCaloriasDia(calorias: List<Int?>, totalBackend: Int?, sinPerfil: Boolean): TotalCalorias {
    if (calorias.isEmpty()) return TotalCalorias.SinEjercicios
    val estimadas = calorias.filterNotNull().filter { it > 0 }
    if (estimadas.isEmpty()) return if (sinPerfil) TotalCalorias.SinPerfil else TotalCalorias.SinEstimacion
    val total = totalBackend?.takeIf { it > 0 } ?: estimadas.sum()
    return TotalCalorias.Estimado(total, parcial = estimadas.size < calorias.size)
}

/** "≈ 180 kcal", "≈ 150 kcal (parcial)", el texto de perfil, "Sin estimación de calorías" o null (sin ejercicios). */
fun textoTotalCalorias(total: TotalCalorias): String? = when (total) {
    is TotalCalorias.Estimado -> textoCalorias(total.kcal) + if (total.parcial) " (parcial)" else ""
    TotalCalorias.SinPerfil -> TEXTO_SIN_PERFIL_CALORIAS
    TotalCalorias.SinEstimacion -> TEXTO_SIN_ESTIMACION
    TotalCalorias.SinEjercicios -> null
}

const val TEXTO_SIN_ESTIMACION = "Sin estimación de calorías"

/**
 * Calorías de un ejercicio del plan: "≈ 30 kcal" o "Sin estimación de calorías".
 * Sin perfil devuelve null: el aviso de completar el perfil ya está en la insignia del día.
 */
fun textoCaloriasEjercicio(kcal: Int?, sinPerfil: Boolean): String? = when {
    kcal != null && kcal > 0 -> textoCalorias(kcal)
    sinPerfil -> null
    else -> TEXTO_SIN_ESTIMACION
}

/**
 * ¿La insignia cabe en la misma fila que los chips? Si no, va en una fila propia debajo.
 * Todo en píxeles.
 */
fun insigniaEnLaMismaFila(anchoChips: Int, anchoInsignia: Int, separacion: Int, anchoDisponible: Int): Boolean =
    anchoChips + (if (anchoChips > 0) separacion else 0) + anchoInsignia <= anchoDisponible
