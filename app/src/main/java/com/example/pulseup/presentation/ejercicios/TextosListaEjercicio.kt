package com.example.pulseup.presentation.ejercicios

import com.example.pulseup.domain.model.ResumenRecomendacion

// Lógica pura (sin Compose ni Android): textos de la recomendación y las calorías en la lista del catálogo.

/** Se usa si el backend no manda "calorias_nota". */
const val NOTA_CALORIAS = "Estimación aproximada: el gasto real varía según la persona y la intensidad."

/** Textos de la tarjeta de un ejercicio: [recomendacion] y [precaucion] solo si hay algo que decir. */
data class TextosResumenEjercicio(
    /** "Para ti: 4 × 18 · descanso 1 min", "Para ti: 3 × 30 s · descanso 45 s" o "Para ti: 35 min". */
    val recomendacion: String?,
    /** "≈ 30 kcal" o un texto amable que explica por qué no hay cifra (nunca "0 kcal"). */
    val calorias: String,
    val precaucion: String?
)

/**
 * Textos de una tarjeta del catálogo.
 * - Con resumen y calorías: "Para ti: …" y "≈ N kcal".
 * - Con resumen sin calorías (sin peso o sin datos del ejercicio): "Calorías: sin estimación para este ejercicio".
 * - Sin resumen porque falta el perfil ([sinPerfil]): "Completa tu perfil para ver tus calorías".
 * - Sin resumen con perfil (el ejercicio no tiene regla): "Aún no hay recomendación para este ejercicio".
 */
fun textosResumenEjercicio(resumen: ResumenRecomendacion?, sinPerfil: Boolean): TextosResumenEjercicio {
    if (resumen == null) {
        return TextosResumenEjercicio(
            recomendacion = null,
            calorias = if (sinPerfil) TEXTO_SIN_PERFIL_CALORIAS
            else "Aún no hay recomendación para este ejercicio",
            precaucion = null
        )
    }
    return TextosResumenEjercicio(
        recomendacion = textoRecomendacionBreve(resumen),
        calorias = resumen.caloriasAprox?.let(::textoCalorias) ?: "Calorías: sin estimación para este ejercicio",
        precaucion = resumen.precaucion
    )
}

/** 30 -> "≈ 30 kcal". Formato único de calorías (lista, plan y calendario). */
fun textoCalorias(kcal: Int): String = "≈ $kcal kcal"

/** Texto amable cuando falta el perfil físico (mismo en la lista y en el plan). */
const val TEXTO_SIN_PERFIL_CALORIAS = "Completa tu perfil para ver tus calorías"

/** "Para ti: 4 × 18 · 40 kg · descanso 1 min"; null si faltan las series o las repeticiones. */
fun textoRecomendacionBreve(r: ResumenRecomendacion): String? {
    val repeticiones = r.repeticiones ?: return null
    val series = r.series ?: if (r.unidad == "minutos") 1 else return null
    val partes = listOfNotNull(
        textoSeriesPlan(series, repeticiones, r.unidad, r.pesoKg),
        r.descansoSeg?.takeIf { it > 0 }?.let { "descanso ${duracionDescanso(it)}" }
    )
    return "Para ti: " + partes.joinToString(" · ")
}

/**
 * Nombre para mostrar de un grupo muscular del backend (que llegan sin tildes):
 * "biceps" -> "Bíceps", "cuerpo completo" -> "Cuerpo completo". El valor que se envía al filtrar no cambia.
 */
fun nombreGrupoMuscular(valor: String): String = when (valor.trim().lowercase()) {
    "biceps" -> "Bíceps"
    "triceps" -> "Tríceps"
    "gluteos" -> "Glúteos"
    "cuadriceps" -> "Cuádriceps"
    "isquiotibiales" -> "Isquiotibiales"
    else -> valor.trim().replaceFirstChar { it.uppercase() }
}
