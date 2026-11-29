package com.example.pulseup.domain.model

/** Consejo para dormir mejor: un título corto y 1 o 2 frases. */
data class ConsejoSueno(val titulo: String, val texto: String)

/** Recomendaciones generales para adultos sanos (Harvard Health y la Academia Americana de Medicina del Sueño). */
val CONSEJOS_SUENO: List<ConsejoSueno> = listOf(
    ConsejoSueno("Horario regular", "Acuéstate y levántate a horas parecidas, también los fines de semana."),
    ConsejoSueno("Cafeína", "Evítala por la tarde. Como mínimo, no la tomes en las 6 horas antes de dormir."),
    ConsejoSueno("Alcohol", "Evítalo por la noche. Puede despertarte más tarde y reduce el sueño REM."),
    ConsejoSueno("Pantallas", "Guarda el celular y las pantallas durante la hora antes de dormir."),
    ConsejoSueno("Tu cuarto", "Que esté oscuro, silencioso y fresco (unos 18 a 20 °C)."),
    ConsejoSueno("Cena", "Termina de cenar al menos 3 horas antes de acostarte."),
    ConsejoSueno(
        "Ejercicio",
        "A muchas personas les cuesta dormir si entrenan en las 2 horas antes de acostarse. Prueba qué te funciona a ti."
    ),
    ConsejoSueno("Siestas", "De 30 minutos o menos y no muy tarde en el día.")
)

/** Categorías de los videos y enlaces (no hay categoría de alimentación). */
enum class CategoriaEnlace(val nombre: String) {
    CALISTENIA("Calistenia"),
    GIMNASIO("Gimnasio"),
    EN_CASA("En casa")
}

/** Canal externo de terceros: nombre, una línea de descripción y su dirección. */
data class EnlaceEntrenamiento(
    val categoria: CategoriaEnlace,
    val nombre: String,
    val descripcion: String,
    val url: String
)

/** Lista fija dentro de la app: se ve sin internet; abrir un enlace sí necesita conexión. */
val ENLACES_ENTRENAMIENTO: List<EnlaceEntrenamiento> = listOf(
    EnlaceEntrenamiento(
        CategoriaEnlace.CALISTENIA, "BUFF Academy", "Calistenia y retos de entrenamiento",
        "https://www.youtube.com/@buff-academy"
    ),
    EnlaceEntrenamiento(
        CategoriaEnlace.CALISTENIA, "Angel Franquines", "Fuerza y pérdida de grasa si tienes poco tiempo",
        "https://www.youtube.com/@angelfranquines"
    ),
    EnlaceEntrenamiento(
        CategoriaEnlace.GIMNASIO, "Gym Topz", "Rutinas de fuerza para el gimnasio",
        "https://www.youtube.com/@gymtopz"
    ),
    EnlaceEntrenamiento(
        CategoriaEnlace.GIMNASIO, "ATHLEAN-X en Español", "Entrenamiento de fuerza y rendimiento",
        "https://www.youtube.com/channel/UCAR76PvwLHcHqnbqFIos_Xg"
    ),
    EnlaceEntrenamiento(
        CategoriaEnlace.EN_CASA, "Fausto Murillo", "Rutinas en casa, cardio y abdomen",
        "https://www.youtube.com/@turbofausto"
    ),
    EnlaceEntrenamiento(
        CategoriaEnlace.EN_CASA, "Fisio andTherapies", "Ejercicio, recuperación de lesiones, Pilates y yoga",
        "https://www.youtube.com/@fisioandtherapies"
    )
)

/** Los enlaces de una categoría, en el orden de la lista. */
fun enlacesDe(categoria: CategoriaEnlace, enlaces: List<EnlaceEntrenamiento> = ENLACES_ENTRENAMIENTO): List<EnlaceEntrenamiento> =
    enlaces.filter { it.categoria == categoria }
