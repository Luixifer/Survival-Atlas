package com.lusanstudios.survivalatlas.data

internal fun trueHeading(magnetic: Double, declination: Double): Double? {
    if (!magnetic.isFinite() || !declination.isFinite() || declination !in -180.0..180.0) return null
    return ((magnetic % 360 + declination) % 360 + 360) % 360
}

internal fun relativeBearing(targetTrue: Double, deviceTrue: Double): Double? {
    if (!targetTrue.isFinite() || !deviceTrue.isFinite()) return null
    return ((targetTrue % 360 - deviceTrue % 360 + 540) % 360) - 180
}

internal fun returnSensorUsable(accuracyAccepted: Boolean, faceUpCosine: Double, ageNanos: Long): Boolean =
    accuracyAccepted && faceUpCosine.isFinite() && faceUpCosine in 0.9063077..1.000001 &&
        ageNanos in 0L..2_000_000_000L
