package com.lusanstudios.survivalatlas.data

import org.json.JSONArray
import org.json.JSONObject

data class SavedExpedition(val id: String, val name: String, val savedAt: Long, val points: List<TrailPoint>, val imported: Boolean = false)
internal const val maxSavedExpeditions = 30

internal enum class ExpeditionSource { ALL, RECORDED, IMPORTED }

private fun expeditionSearchKey(text: String): String =
    java.text.Normalizer.normalize(text.trim().lowercase(java.util.Locale.ROOT), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "")

internal fun filterExpeditions(history: List<SavedExpedition>, query: String, source: ExpeditionSource): List<SavedExpedition> {
    val term = expeditionSearchKey(query)
    return history.filter { entry ->
        (source == ExpeditionSource.ALL || (source == ExpeditionSource.IMPORTED && entry.imported) ||
            (source == ExpeditionSource.RECORDED && !entry.imported)) &&
            expeditionSearchKey(entry.name).contains(term)
    }
}

internal fun validExpeditionName(name: String): Boolean = name.trim().length in 1..80
internal fun canArchiveExpedition(history: List<SavedExpedition>, points: List<TrailPoint>, name: String): Boolean =
    history.size < maxSavedExpeditions && validExpeditionName(name) &&
        points.size in 1..maxTrailPoints && points.all(::validTrailPoint)
internal fun canRestoreExpedition(active: List<TrailPoint>, saved: SavedExpedition): Boolean =
    active.isEmpty() && saved.points.size in 1..maxTrailPoints && saved.points.all(::validTrailPoint)

internal fun readExpeditions(raw: String?): List<SavedExpedition> {
    val array = JSONArray(raw ?: "[]")
    require(array.length() <= maxSavedExpeditions)
    return List(array.length()) { i ->
        val v = array.getJSONObject(i)
        SavedExpedition(v.getString("id"),v.getString("name"),v.getLong("savedAt"),
            readTrail(v.getJSONArray("points").toString()),v.optBoolean("imported",false)).also {
            require(it.id.isNotBlank() && validExpeditionName(it.name) && it.savedAt>0 &&
                it.points.isNotEmpty())
        }
    }.sortedByDescending { it.savedAt }
}
internal fun List<SavedExpedition>.encodeExpeditions(): String = JSONArray().apply {
    forEach { e -> put(JSONObject().put("id",e.id).put("name",e.name).put("savedAt",e.savedAt)
        .put("points",JSONArray(e.points.encodeTrail())).put("imported",e.imported)) }
}.toString()
