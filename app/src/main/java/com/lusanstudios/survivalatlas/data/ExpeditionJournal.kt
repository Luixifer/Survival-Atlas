package com.lusanstudios.survivalatlas.data

import org.json.JSONArray
import org.json.JSONObject

data class JournalEntry(val id: String, val title: String, val kind: String, val body: String,
    val latitude: String, val longitude: String, val updatedAt: Long)

internal val journalKinds = listOf("Observación", "Incidencia", "Nota de ruta")
internal const val maxJournalEntries = 100

internal fun filterJournalEntries(entries: List<JournalEntry>, search: String, kind: String?): List<JournalEntry> {
    val query = normalized(search.trim())
    return entries.filter { entry ->
        (kind == null || entry.kind == kind) &&
            normalized(entry.title + " " + entry.kind + " " + entry.body).contains(query)
    }
}


internal fun journalCoordinatesValid(latitude: String, longitude: String): Boolean {
    if (latitude.isBlank() && longitude.isBlank()) return true
    val lat = latitude.trim().replace(',', '.').toDoubleOrNull() ?: return false
    val lon = longitude.trim().replace(',', '.').toDoubleOrNull() ?: return false
    return lat.isFinite() && lon.isFinite() && lat in -90.0..90.0 && lon in -180.0..180.0
}

internal fun readJournal(raw: String?): List<JournalEntry> {
    val array = JSONArray(raw ?: "[]")
    return List(array.length()) { index ->
        val item = array.getJSONObject(index)
        JournalEntry(item.getString("id"), item.getString("title"), item.getString("kind"),
            item.getString("body"), item.getString("latitude"), item.getString("longitude"),
            item.getLong("updatedAt"))
    }.sortedByDescending { it.updatedAt }
}

internal fun List<JournalEntry>.encodeJournal(): String = JSONArray().apply {
    forEach { entry ->
        put(JSONObject().put("id", entry.id).put("title", entry.title).put("kind", entry.kind)
            .put("body", entry.body).put("latitude", entry.latitude).put("longitude", entry.longitude)
            .put("updatedAt", entry.updatedAt))
    }
}.toString()
