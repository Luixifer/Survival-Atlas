package com.lusanstudios.survivalatlas.data

import kotlin.math.*

internal data class TrailXY(val east: Double, val north: Double)
internal data class TrailPlot(val points: List<TrailXY>, val center: TrailXY, val spanMeters: Double)

// Local azimuthal-equidistant sketch, centered at the first saved point.
// Reject wide-area tracks and high latitudes rather than imply map accuracy.
internal fun trailPlot(points: List<TrailPoint>): TrailPlot? {
    if (points.isEmpty() || points.any { !validTrailPoint(it) || abs(it.latitude) > 80.0 }) return null
    val origin = points.first()
    val projected = points.mapIndexed { index, p ->
        if (index == 0) TrailXY(0.0,0.0)
        else {
            val d = waypointDirection(origin.latitude,origin.longitude,p.latitude,p.longitude)
            if (d.meters > 20_000.0) return null
            if (d.meters < 1.0) TrailXY(0.0,0.0)
            else {
                val angle = Math.toRadians(d.bearing ?: return null)
                TrailXY(d.meters*sin(angle),d.meters*cos(angle))
            }
        }
    }
    val left = projected.minOf { it.east }; val right = projected.maxOf { it.east }
    val bottom = projected.minOf { it.north }; val top = projected.maxOf { it.north }
    return TrailPlot(projected,TrailXY((left+right)/2,(bottom+top)/2),
        maxOf(40.0,right-left,top-bottom))
}
