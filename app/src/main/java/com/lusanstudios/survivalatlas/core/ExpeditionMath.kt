package com.lusanstudios.survivalatlas.core

import kotlin.math.roundToLong

internal fun expeditionNumber(text: String): Double? {
    val cleaned = text.trim()
    if (!Regex("[0-9]{1,6}([.,][0-9]{1,4})?").matches(cleaned)) return null
    return cleaned.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }
}

internal fun expeditionDurationMinutes(distanceKm: Double, speedKmh: Double, breaksMinutes: Double): Long? {
    if (!distanceKm.isFinite() || distanceKm !in 0.01..10000.0 ||
        !speedKmh.isFinite() || speedKmh !in 0.1..100.0 ||
        !breaksMinutes.isFinite() || breaksMinutes !in 0.0..14400.0) return null
    return (distanceKm / speedKmh * 60 + breaksMinutes).roundToLong()
}

internal fun expeditionAverageSpeed(distanceKm: Double, minutes: Double): Double? {
    if (!distanceKm.isFinite() || distanceKm !in 0.01..10000.0 ||
        !minutes.isFinite() || minutes !in 1.0..144000.0) return null
    return distanceKm * 60 / minutes
}

internal fun expeditionSupplies(people: Int, days: Double, amount: Double, extraPercent: Double): Double? {
    if (people !in 1..100 || !days.isFinite() || days !in 0.01..100.0 ||
        !amount.isFinite() || amount !in 0.01..1000.0 ||
        !extraPercent.isFinite() || extraPercent !in 0.0..100.0) return null
    return people * days * amount * (1 + extraPercent / 100)
}
