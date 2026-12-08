package com.lusanstudios.survivalatlas.core

import java.util.Locale
import kotlin.math.ceil
import kotlin.math.roundToInt

internal const val LOCATION_STALE_SECONDS = 60L

internal fun coordinateText(value: Double, precise: Boolean): String =
    String.format(Locale.ROOT, if (precise) "%.5f" else "%.3f", value)

internal fun accuracyText(value: Float?): String =
    if (value != null && value.isFinite() && value >= 0f)
        "±${ceil(value.toDouble()).toLong()} m" else "No informada"

internal fun altitudeText(value: Double?): String =
    if (value != null && value.isFinite() && value in -100000.0..100000.0)
        "${value.roundToInt()} m" else "No disponible"

internal fun locationAgeSeconds(nowNanos: Long, fixNanos: Long): Long =
    ((nowNanos - fixNanos) / 1_000_000_000L).coerceAtLeast(0)

internal fun positionClipboard(latitude: String, longitude: String, accuracy: String, age: Long, approximate: Boolean): String =
    "Latitud: $latitude\nLongitud: $longitude\nPrecisión horizontal estimada: $accuracy\nAntigüedad: $age s" +
        if (approximate) "\nPermiso de ubicación aproximada" else ""
