package com.example.pulseup.domain.model

import java.time.LocalDate

/** Frase de un escritor o poeta para la pantalla de Inicio. */
data class Frase(val texto: String, val autor: String)

/** Las 10 frases del Inicio, en el orden en que se muestran (una por día). */
val FRASES_DEL_DIA: List<Frase> = listOf(
    Frase("Todo vale la pena si el alma no es pequeña.", "Fernando Pessoa"),
    Frase("Caminante, no hay camino, se hace camino al andar.", "Antonio Machado"),
    Frase("El que lee mucho y anda mucho, ve mucho y sabe mucho.", "Miguel de Cervantes"),
    Frase("No es que tengamos poco tiempo, sino que perdemos mucho.", "Séneca"),
    Frase("Nada grande se logró jamás sin entusiasmo.", "Ralph Waldo Emerson"),
    Frase("Quien tiene un porqué para vivir encontrará casi siempre el cómo.", "Friedrich Nietzsche"),
    Frase("La fortuna ayuda a los audaces.", "Virgilio"),
    Frase("Un viaje de mil millas comienza con un solo paso.", "Lao Tse"),
    Frase("Lo esencial es invisible a los ojos.", "Antoine de Saint-Exupéry"),
    Frase("La vida es sueño, y los sueños, sueños son.", "Pedro Calderón de la Barca")
)

/**
 * Frase del día: la misma durante todo el día y la siguiente de la lista al día siguiente, volviendo
 * al inicio tras la última. Se cuentan los días desde el 1 de enero de 1970 (toEpochDay), así no hay
 * saltos al cambiar de año ni en años bisiestos. floorMod evita índices negativos en fechas antiguas.
 */
fun fraseDelDia(fecha: LocalDate, frases: List<Frase> = FRASES_DEL_DIA): Frase =
    frases[Math.floorMod(fecha.toEpochDay(), frases.size.toLong()).toInt()]
