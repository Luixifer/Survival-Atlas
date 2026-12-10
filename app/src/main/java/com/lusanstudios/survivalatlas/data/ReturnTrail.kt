package com.lusanstudios.survivalatlas.data

import org.json.JSONArray
import org.json.JSONObject

data class TrailPoint(val latitude: Double, val longitude: Double, val accuracy: Double, val recordedAt: Long)
internal const val maxTrailPoints = 1000
internal const val maxImportedTrailPoints = 10_000
// Unknown external horizontal accuracy. Never valid for a live or restored trail.
internal const val unknownImportedAccuracy = -1.0
internal const val trailCapacityWarningPoints = 100
internal const val trailSampleIntervalMillis = 15_000L
internal const val screenOffTrailIntervalMillis = 30_000L
internal const val economyTrailIntervalMillis = 60_000L
internal fun automaticTrailIntervalMillis(economy: Boolean): Long =
    if (economy) economyTrailIntervalMillis else screenOffTrailIntervalMillis
internal enum class TrailWriteResult { SAVED, SKIPPED, ENDED }
internal fun recordingWriteDecision(activeToken: String?, token: String, points: List<TrailPoint>, point: TrailPoint): TrailWriteResult =
    if (activeToken != token) TrailWriteResult.ENDED
    else if (canAppendTrail(points,point)) TrailWriteResult.SAVED else TrailWriteResult.SKIPPED
internal fun trailSampleFresh(ageNanos: Long): Boolean = ageNanos in 0L..30_000_000_000L
internal fun validTrailPoint(point: TrailPoint): Boolean =
    validPoint(point.latitude, point.longitude) && point.accuracy.isFinite() &&
        point.accuracy in 0.0..30.0 && point.recordedAt > 0

internal fun validImportedTrailPoint(point: TrailPoint): Boolean =
    validPoint(point.latitude, point.longitude) && point.recordedAt > 0 &&
        (point.accuracy == unknownImportedAccuracy || point.accuracy.isFinite() && point.accuracy >= 0.0)

internal fun canAppendTrail(points: List<TrailPoint>, point: TrailPoint): Boolean {
    if (points.size >= maxTrailPoints || !validTrailPoint(point)) return false
    val previous = points.lastOrNull() ?: return true
    return point.recordedAt > previous.recordedAt &&
        waypointDirection(previous.latitude, previous.longitude, point.latitude, point.longitude).meters >
        maxOf(10.0, previous.accuracy + point.accuracy)
}

internal fun trailSegmentMeters(points: List<TrailPoint>): Double =
    points.zipWithNext().sumOf { (a,b) -> waypointDirection(a.latitude,a.longitude,b.latitude,b.longitude).meters }

internal fun readTrail(raw: String?, imported: Boolean = false): List<TrailPoint> {
    val array = JSONArray(raw ?: "[]")
    require(array.length() <= if (imported) maxImportedTrailPoints else maxTrailPoints)
    return List(array.length()) { i ->
        val v = array.getJSONObject(i)
        TrailPoint(v.getDouble("lat"),v.getDouble("lon"),v.getDouble("accuracy"),v.getLong("time"))
            .also { require(if (imported) validImportedTrailPoint(it) else validTrailPoint(it)) }
    }
}

internal fun List<TrailPoint>.encodeTrail(): String = JSONArray().apply {
    forEach { p -> put(JSONObject().put("lat",p.latitude).put("lon",p.longitude)
        .put("accuracy",p.accuracy).put("time",p.recordedAt)) }
}.toString()
