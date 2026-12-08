package com.lusanstudios.survivalatlas.core

import kotlin.math.floor
import kotlin.math.roundToInt

internal fun normalizeHeading(degrees: Double): Double = ((degrees % 360.0) + 360.0) % 360.0

internal fun headingDegrees(degrees: Double): Int = normalizeHeading(degrees).roundToInt() % 360

internal fun headingSector(degrees: Double): String {
    val sectors = listOf("Norte", "Nordeste", "Este", "Sudeste", "Sur", "Sudoeste", "Oeste", "Noroeste")
    return sectors[floor((normalizeHeading(degrees) + 22.5) / 45.0).toInt() % sectors.size]
}
