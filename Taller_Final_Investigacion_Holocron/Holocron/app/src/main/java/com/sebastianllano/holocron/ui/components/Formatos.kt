package com.sebastianllano.holocron.ui.components

import java.text.NumberFormat
import java.util.Locale

const val DESCONOCIDO = "Desconocido"

private val formatoNumero: NumberFormat =
    NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CO")).apply {
        maximumFractionDigits = 1
    }

fun Int?.comoAltura(): String = this?.let { "$it cm" } ?: DESCONOCIDO

fun Double?.comoMasa(): String = this?.let { "${formatoNumero.format(it)} kg" } ?: DESCONOCIDO

fun String.textoOSinDato(): String = when (lowercase()) {
    "unknown", "none", "" -> DESCONOCIDO
    "n/a" -> "No aplica"
    else -> this
}

fun String.generoEnEspanol(): String = when (lowercase()) {
    "male" -> "Masculino"
    "female" -> "Femenino"
    "hermaphrodite" -> "Hermafrodita"
    else -> textoOSinDato()
}
