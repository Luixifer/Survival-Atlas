package com.lusanstudios.survivalatlas.core

import kotlin.math.pow

internal fun validPressure(hpa: Double): Boolean = hpa.isFinite() && hpa in 100.0..1200.0

/** Standard-atmosphere estimate; subtract two heights, never claim sea-level altitude. */
internal fun relativeBarometricHeight(reference: Double, current: Double): Double? {
    if (!validPressure(reference) || !validPressure(current)) return null
    fun standardHeight(p: Double) = 44330.0 * (1.0 - (p / 1013.25).pow(1.0 / 5.255))
    return standardHeight(current) - standardHeight(reference)
}
