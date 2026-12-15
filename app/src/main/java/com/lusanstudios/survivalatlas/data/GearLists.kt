package com.lusanstudios.survivalatlas.data

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import org.json.JSONArray
import org.json.JSONObject

data class GearItem(val id: String, val name: String, val packed: Boolean = false)
data class GearList(val id: String, val name: String, val items: List<GearItem>)
data class GearLists(val lists: List<GearList>, val activeId: String) {
    val active: GearList get() = lists.firstOrNull { it.id == activeId } ?: lists.first()
}

internal const val maxGearNameLength = 80
internal fun gearName(text: String): String = text.trim()

// Preserve existing entries (including their checked state) and add unique, valid names.
internal fun missingGearNames(existing: List<GearItem>, materials: List<String>): List<String> {
    fun key(name: String) = normalized(name.trim().replace(Regex("\\s+"), " "))
    val seen = existing.mapTo(mutableSetOf()) { key(it.name) }
    return materials.map(::gearName).filter { name ->
        name.length in 1..maxGearNameLength && seen.add(key(name))
    }
}

internal fun GearList.withMaterials(materials: List<String>, newId: () -> String): GearList {
    val added = missingGearNames(items, materials).map { GearItem(newId(), it) }
    return if (added.isEmpty()) this else copy(items = items + added)
}

private val starterGear = listOf(
    GearItem("water", "Agua"),
    GearItem("map", "Mapa de la ruta"),
    GearItem("layers", "Ropa según el pronóstico"),
    GearItem("first_aid", "Botiquín personal"),
)

internal val gearListsKey = stringPreferencesKey("gear_v2")

internal fun readGearLists(preferences: Preferences): GearLists {
    preferences[gearListsKey]?.let { saved ->
        val json = JSONObject(saved)
        val lists = json.getJSONArray("lists")
        return GearLists(List(lists.length()) { index ->
            val list = lists.getJSONObject(index)
            GearList(list.getString("id"), list.getString("name"), readItems(list.getJSONArray("items")))
        }, json.getString("active"))
    }
    val legacy = preferences[stringPreferencesKey("gear_v1")]
    val items = if (legacy != null) readItems(JSONArray(legacy)) else starterGear.mapIndexed { index, item ->
        item.copy(packed = preferences[booleanPreferencesKey("check_$index")] == true)
    }
    val original = GearList("day_trip", "Salida de día", items)
    return GearLists(listOf(original), original.id)
}

private fun readItems(array: JSONArray): List<GearItem> = List(array.length()) { index ->
    val item = array.getJSONObject(index)
    GearItem(item.getString("id"), item.getString("name"), item.getBoolean("packed"))
}

internal fun GearLists.encode(): String = JSONObject()
    .put("active", activeId)
    .put("lists", JSONArray().apply {
        lists.forEach { list ->
            put(JSONObject().put("id", list.id).put("name", list.name).put("items", JSONArray().apply {
                list.items.forEach { item ->
                    put(JSONObject().put("id", item.id).put("name", item.name).put("packed", item.packed))
                }
            }))
        }
    })
    .toString()

internal fun fieldMaterialKey(entryId: String, material: String) = "$entryId/$material"
