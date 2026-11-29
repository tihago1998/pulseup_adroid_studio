package com.example.pulseup.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * Esquema de colores de PulseUp, hecho con la paleta Pu* (Color.kt). Todas las pantallas tienen fondo
 * oscuro propio (PuBgBase), así que el tema es SIEMPRE oscuro: no depende del modo claro/oscuro del
 * teléfono ni del color dinámico de Android 12+. Antes se usaba el esquema claro (o el dinámico), cuyo
 * onSurface es casi negro: por eso los campos de texto, sus etiquetas, el ojo de la contraseña, los
 * diálogos y el selector de fecha que no tenían colores propios salían oscuros sobre el fondo oscuro.
 *
 * Lo que usan los campos (OutlinedTextField) por defecto:
 *  texto escrito ............ onSurface        = PuTextPrimary (blanco)
 *  etiqueta, ayuda, ícono,
 *  marcador de posición ..... onSurfaceVariant = PuTextSecondary
 *  borde normal ............. outline          = PuTextMuted
 *  borde, etiqueta y cursor
 *  enfocados ................ primary          = PuAccent (el morado de la app)
 *  error .................... error            = PuRojo
 */
private val PulseUpColorScheme = darkColorScheme(
    primary = PuAccent,
    onPrimary = PuAccentDark,
    primaryContainer = PuAccentDark,
    onPrimaryContainer = PuAccentMid,
    inversePrimary = PuAccentDark,
    secondary = PuAccentMid,
    onSecondary = PuAccentDark,
    secondaryContainer = PuAccentDark,
    onSecondaryContainer = PuAccentMid,
    tertiary = PuAdvertencia,
    onTertiary = PuBgBase,
    background = PuBgBase,
    onBackground = PuTextPrimary,
    surface = PuBgSurface,
    onSurface = PuTextPrimary,
    surfaceVariant = PuBgCard,
    onSurfaceVariant = PuTextSecondary,
    surfaceTint = PuAccent,
    inverseSurface = PuTextPrimary,
    inverseOnSurface = PuBgBase,
    error = PuRojo,
    onError = PuBgBase,
    errorContainer = PuBgCard,
    onErrorContainer = PuRojo,
    outline = PuTextMuted,
    outlineVariant = PuBorder,
    surfaceBright = PuBgCard,
    surfaceDim = PuBgBase,
    surfaceContainerLowest = PuBgBase,
    surfaceContainerLow = PuBgSurface,
    surfaceContainer = PuBgCard,
    surfaceContainerHigh = PuBgCard,
    surfaceContainerHighest = PuBgCard
)

@Composable
fun PulseupTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PulseUpColorScheme,
        typography = Typography
    ) {
        // Color por defecto de textos e íconos que no indican uno (también fuera de un Surface)
        CompositionLocalProvider(LocalContentColor provides PuTextPrimary, content = content)
    }
}
