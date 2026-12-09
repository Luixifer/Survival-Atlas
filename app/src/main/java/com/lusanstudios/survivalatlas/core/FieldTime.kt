package com.lusanstudios.survivalatlas.core

import java.util.Locale

internal const val maxFieldTimeMs = 24 * 60 * 60 * 1000L

/** Monotonic time, not wall-clock time. No alarm scheduling. */
internal fun fieldElapsed(accumulated: Long, startedAt: Long?, now: Long): Long {
    val base = accumulated.coerceIn(0L, maxFieldTimeMs)
    val delta = if (startedAt == null || now < startedAt) 0L else (now - startedAt).coerceAtMost(maxFieldTimeMs)
    return (base + delta).coerceAtMost(maxFieldTimeMs)
}

internal fun fieldRemaining(duration: Long, elapsed: Long): Long =
    (duration.coerceIn(0L, maxFieldTimeMs) - elapsed.coerceIn(0L, maxFieldTimeMs)).coerceAtLeast(0L)

internal fun fieldTimeLabel(millis: Long, roundUp: Boolean = false): String {
    val safe = millis.coerceIn(0L, maxFieldTimeMs)
    val seconds = (safe + if (roundUp) 999L else 0L) / 1000L
    return String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60)
}
