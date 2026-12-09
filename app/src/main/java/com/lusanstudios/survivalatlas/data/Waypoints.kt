package com.lusanstudios.survivalatlas.data

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.*

data class Waypoint(val id: String, val name: String, val kind: String,
    val latitude: Double, val longitude: Double, val accuracy: Double?, val createdAt: Long)
internal val waypointKinds = listOf("Campamento", "Vehículo", "Refugio", "Referencia")
internal const val maxWaypoints = 50
internal fun validPoint(lat: Double, lon: Double) = lat.isFinite() && lon.isFinite() &&
    lat in -90.0..90.0 && lon in -180.0..180.0
internal data class WaypointDirection(val meters: Double, val bearing: Double?)
internal fun waypointDirection(lat: Double, lon: Double, targetLat: Double, targetLon: Double): WaypointDirection {
    require(validPoint(lat, lon) && validPoint(targetLat, targetLon))
    val a = Math.toRadians(lat)
    val b = Math.toRadians(targetLat)
    val d = Math.toRadians(targetLon - lon)
    val h = (sin((b-a)/2).pow(2) + cos(a)*cos(b)*sin(d/2).pow(2)).coerceIn(0.0,1.0)
    val meters = 6371008.8 * 2 * asin(sqrt(h))
    val y = sin(d)*cos(b)
    val x = cos(a)*sin(b)-sin(a)*cos(b)*cos(d)
    val bearing = if (meters < 1 || hypot(x,y) < 1e-12) null
        else (Math.toDegrees(atan2(y,x)) + 360) % 360
    return WaypointDirection(meters,bearing)
}
internal fun readWaypoints(raw: String?): List<Waypoint> {
    val array = JSONArray(raw ?: "[]")
    return List(array.length()) { i ->
        val v = array.getJSONObject(i)
        Waypoint(v.getString("id"),v.getString("name"),v.getString("kind"),
            v.getDouble("lat"),v.getDouble("lon"),if (v.isNull("accuracy")) null else v.getDouble("accuracy"),
            v.getLong("createdAt"))
    }.sortedByDescending { it.createdAt }
}
internal fun List<Waypoint>.encodeWaypoints(): String = JSONArray().apply {
    forEach { v -> put(JSONObject().put("id",v.id).put("name",v.name).put("kind",v.kind)
        .put("lat",v.latitude).put("lon",v.longitude).put("accuracy",v.accuracy ?: JSONObject.NULL)
        .put("createdAt",v.createdAt)) }
}.toString()
