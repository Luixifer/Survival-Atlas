package com.lusanstudios.survivalatlas.data

import kotlin.math.*

internal data class TrailReturnHint(
    val target: ReturnEstimate,
    val segmentOffset: Double?,
    val possibleDeviation: Boolean,
    val nearTarget: Boolean,
    val recordedRemaining: Double
)

// The straight chord is only a comparison with recorded samples, not a path.
internal fun trailReturnHint(points: List<TrailPoint>, index: Int, current: TrailPoint): TrailReturnHint? {
    if (index !in points.indices || !validTrailPoint(current) || points.any { !validTrailPoint(it) }) return null
    val target = points[index]
    val estimate = returnEstimate(waypointDirection(current.latitude,current.longitude,target.latitude,target.longitude),
        current.accuracy,target.accuracy)
    val next = points.getOrNull(index+1)
    val offset = next?.let { segmentOffset(target,it,current) }
    val threshold = next?.let { maxOf(30.0,current.accuracy + maxOf(target.accuracy,it.accuracy)) }
    return TrailReturnHint(estimate,offset,offset != null && threshold != null && offset > threshold,
        estimate.meters <= maxOf(10.0,current.accuracy+target.accuracy),
        trailSegmentMeters(points.take(index+1)))
}

private fun segmentOffset(a: TrailPoint, b: TrailPoint, p: TrailPoint): Double? {
    if (listOf(a,b,p).any { abs(it.latitude)>80 }) return null
    val ab=waypointDirection(a.latitude,a.longitude,b.latitude,b.longitude)
    val ap=waypointDirection(a.latitude,a.longitude,p.latitude,p.longitude)
    if (ab.meters !in 10.0..500.0 || ap.meters > 20_000.0) return null
    val bearing=ab.bearing ?: return null
    if (ap.meters < 1.0) return ap.meters
    val direction=ap.bearing ?: return null
    val angle=Math.toRadians(direction-bearing)
    val along=ap.meters*cos(angle)
    val across=ap.meters*sin(angle)
    return hypot(across,along-along.coerceIn(0.0,ab.meters))
}
