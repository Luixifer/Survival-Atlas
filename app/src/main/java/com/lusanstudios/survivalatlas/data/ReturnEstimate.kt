package com.lusanstudios.survivalatlas.data

import kotlin.math.*

internal data class ReturnEstimate(val meters: Double, val bearing: Double?, val accuracySum: Double?)

internal fun returnEstimate(direction: WaypointDirection, currentAccuracy: Double, savedAccuracy: Double?): ReturnEstimate {
    require(currentAccuracy.isFinite() && currentAccuracy >= 0)
    require(savedAccuracy == null || (savedAccuracy.isFinite() && savedAccuracy >= 0))
    val combined = savedAccuracy?.let { currentAccuracy + it }
    // Accuracy is an estimate, not a guaranteed error radius.
    val bearing = direction.bearing?.takeIf { direction.meters > maxOf(10.0, combined ?: currentAccuracy) }
    return ReturnEstimate(direction.meters, bearing, combined)
}

internal fun bearingLabel(degrees: Double): String {
    require(degrees.isFinite())
    val normalized = ((degrees % 360) + 360) % 360
    return listOf("N", "NE", "E", "SE", "S", "SO", "O", "NO")[
        floor((normalized + 22.5) / 45).toInt() % 8]
}
internal fun bearingDisplayDegrees(degrees: Double): Int = ((degrees.roundToInt() % 360) + 360) % 360
