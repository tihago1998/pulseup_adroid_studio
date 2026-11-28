package com.example.pulseup.domain.model

/** Valores que acepta el backend para objetivo y nivel (se muestran como filtros). */
object Catalogos {
    val OBJETIVOS = listOf("general", "fuerza", "hipertrofia", "resistencia")
    val NIVELES = listOf("principiante", "intermedio", "avanzado")

    /** Dónde se puede hacer un ejercicio (filtro "Gimnasio / Casa / Calistenia" del catálogo). */
    val AMBIENTES = listOf("gimnasio", "casa", "calistenia")
}

/**
 * Ejercicio del listado. Los tres últimos campos solo llegan en el catálogo; las rutinas
 * traen la forma básica y quedan con sus valores por defecto.
 */
data class Ejercicio(
    val id: Int,
    val nombre: String,
    val grupoMuscular: String,
    val musculosSecundarios: List<String>,
    val equipo: String,
    val nivel: String,
    val instrucciones: List<String>,
    val musculoPrincipal: String = grupoMuscular,
    val ambientes: List<String> = emptyList(),
    /** URL completa de la foto de inicio, o null si el ejercicio no tiene fotos. */
    val imagenMiniatura: String? = null,
    /** Recomendación breve y calorías (solo en el catálogo); null si no hay perfil o no hay regla. */
    val resumen: ResumenRecomendacion? = null
)

/**
 * Lo recomendado para el usuario en la lista del catálogo, con los valores que quedarían en el plan.
 * [repeticiones] es texto ("10", "8-12"); con [unidad] "segundos" o "minutos" es la duración.
 * [caloriasAprox] es null si no hay peso o el ejercicio no tiene MET.
 */
data class ResumenRecomendacion(
    val series: Int?,
    val repeticiones: String?,
    val unidad: String,
    val descansoSeg: Int?,
    val pesoKg: Double?,
    val nivel: String?,
    val caloriasAprox: Int?,
    val precaucion: String?
)

/** Valores disponibles para los filtros del catálogo (GET api/ejercicios/filtros). */
data class FiltrosCatalogo(
    val ambientes: List<String>,
    val musculos: List<String>,
    val equipos: List<String>,
    val niveles: List<String>
)

data class EjercicioDeRutina(
    val orden: Int,
    val series: Int,
    val repeticiones: String,
    val descansoSeg: Int,
    val ejercicio: Ejercicio
)

data class Rutina(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val objetivo: String,
    val nivel: String,
    val duracionMin: Int,
    val totalEjercicios: Int,
    val esPlantilla: Boolean,
    val ejercicios: List<EjercicioDeRutina>,
    /** "plan" = la creó el plan semanal para un día; null = plantilla o rutina hecha por el usuario. */
    val origen: String? = null
) {
    val esDelPlan: Boolean get() = origen == ORIGEN_PLAN
}

/** Valor de `origen` de las rutinas que crea el plan semanal al agregar ejercicios a un día. */
const val ORIGEN_PLAN = "plan"

/**
 * Rutinas que el usuario puede ver y elegir: sin las que creó el plan para un día
 * (esas solo se ven dentro del plan de ese día).
 */
fun List<Rutina>.sinLasDelPlan(): List<Rutina> = filterNot { it.esDelPlan }

data class ItemNuevaRutina(
    val idEjercicio: Int,
    val series: Int,
    val repeticiones: String,
    val descansoSeg: Int
)

data class NuevaRutina(
    val nombre: String,
    val descripcion: String,
    val objetivo: String,
    val nivel: String,
    val duracionMin: Int,
    val items: List<ItemNuevaRutina>
)
