package com.lusanstudios.survivalatlas.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import androidx.room.withTransaction
import java.text.Normalizer
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class Category(val id: String, val title: String, val description: String)

val categories = listOf(
    Category("fire", "Fuego", "Prevención de incendios"),
    Category("water", "Agua", "Agua e higiene"),
    Category("knots", "Nudos", "Cuerdas y prácticas sin carga"),
    Category("shelter", "Refugio", "Refugios y protección térmica"),
    Category("navigation", "Orientación", "Mapas y referencias de ruta"),
    Category("plants", "Flora", "Observación y prevención"),
    Category("tracking", "Rastros", "Huellas y observación"),
    Category("fishing", "Pesca", "Normativa y pesca responsable"),
    Category("bushcraft", "Campo", "Habilidades de campo"),
    Category("rescue", "Rescate", "Referencias y señalización"),
    Category("first_aid", "Primeros auxilios", "Preparación y material"),
    Category("weather", "Meteorología", "Pronósticos y avisos"),
    Category("equipment", "Equipamiento", "Preparación del material"),
    Category("mobility", "Desplazamiento", "Rutas y riesgos acuáticos"),
    Category("environments", "Entornos extremos", "Condiciones del destino"),
    Category("home", "Emergencias domésticas", "Preparación en casa"),
)

private val accents = Regex("\\p{M}+")
fun normalized(text: String): String =
    Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFD).replace(accents, "")

data class Step(val text: String, val asset: String?, val alt: String?)
data class Source(val title: String, val organization: String, val url: String, val accessDate: String)

data class Entry(
    val id: String, val category: String, val title: String, val summary: String,
    val difficulty: String, val minutes: Int, val materials: List<String>,
    val warnings: List<String>, val steps: List<Step>, val limitations: String,
    val mistakes: List<String>, val environments: List<String>, val type: String,
    val related: List<String>, val sources: List<Source>, val demo: Boolean,
    val reviewer: String?, val revision: String?, val searchText: String,
) {
    fun matches(query: String): Boolean =
        normalized(query).split(Regex("\\s+")).all(searchText::contains)
}

private fun JSONObject.strings(key: String) = getJSONArray(key).let { array ->
    List(array.length(), array::getString)
}
private fun JSONObject.optional(key: String) = if (isNull(key)) null else getString(key)
private fun <T> JSONObject.objects(key: String, transform: (JSONObject) -> T): List<T> =
    getJSONArray(key).let { array -> List(array.length()) { transform(array.getJSONObject(it)) } }

fun JSONObject.toEntry(): Entry {
    val category = categories.first { it.id == getString("categoryId") }
    val title = getString("title")
    val summary = getString("summary")
    return Entry(
        id = getString("id"), category = category.id, title = title, summary = summary,
        difficulty = getString("difficulty"), minutes = getInt("minutes"),
        materials = strings("materials"), warnings = strings("warnings"),
        steps = objects("steps") { Step(it.getString("text"), it.optional("assetId"), it.optional("alt")) },
        limitations = getString("limitations"), mistakes = strings("mistakes"),
        environments = strings("environments"), type = getString("type"), related = strings("relatedIds"),
        sources = objects("sources") {
            Source(it.getString("title"), it.getString("organization"), it.getString("url"), it.getString("accessDate"))
        },
        demo = getString("reviewStatus") == "demo", reviewer = optional("reviewerRole"),
        revision = optional("revisionDate"),
        searchText = normalized((listOf(title, summary, category.title, category.description) +
            strings("tags") + strings("aliases") + strings("environments")).joinToString(" ")),
    )
}

@Entity
data class CatalogRow(@PrimaryKey val id: String, val locale: String, val json: String)

@Entity
data class Favorite(@PrimaryKey val id: String)

@Entity
data class Visit(@PrimaryKey val id: String, val timestamp: Long)

@Dao
interface LibraryDao {
    @Query("SELECT * FROM CatalogRow WHERE locale = 'es' ORDER BY id")
    fun catalog(): kotlinx.coroutines.flow.Flow<List<CatalogRow>>
    @Query("SELECT * FROM CatalogRow")
    suspend fun catalogSnapshot(): List<CatalogRow>
    @Upsert suspend fun upsertCatalog(rows: List<CatalogRow>)
    @Query("DELETE FROM CatalogRow WHERE id IN (:ids)") suspend fun removeCatalog(ids: List<String>)
    @Query("SELECT id FROM Favorite") fun favorites(): kotlinx.coroutines.flow.Flow<List<String>>
    @Query("SELECT EXISTS(SELECT 1 FROM Favorite WHERE id = :id)") suspend fun hasFavorite(id: String): Boolean
    @Upsert suspend fun saveFavorite(favorite: Favorite)
    @Query("DELETE FROM Favorite WHERE id = :id") suspend fun deleteFavorite(id: String)
    @Query("DELETE FROM Favorite") suspend fun clearFavorites()
    @Query("SELECT id FROM Visit ORDER BY timestamp DESC") fun visits(): kotlinx.coroutines.flow.Flow<List<String>>
    @Upsert suspend fun visit(visit: Visit)
    @Query("DELETE FROM Visit") suspend fun clearVisits()
}

@Database(entities = [CatalogRow::class, Favorite::class, Visit::class], version = 1)
abstract class AtlasDatabase : RoomDatabase() {
    abstract fun library(): LibraryDao
}

private val Context.settingsStore by preferencesDataStore("atlas")
data class GearItem(val id: String, val name: String, val packed: Boolean = false)

private val starterGear = listOf(
    GearItem("water", "Agua"),
    GearItem("map", "Mapa de la ruta"),
    GearItem("layers", "Ropa según el pronóstico"),
    GearItem("first_aid", "Botiquín personal"),
)

internal const val maxGearNameLength = 80
internal fun gearName(text: String): String = text.trim()

data class Settings(val theme: String = "Sistema", val textSize: String = "Sistema",
                    val history: Boolean = false, val gear: List<GearItem> = starterGear,
                    val searches: List<String> = emptyList())

class Library(private val context: Context, private val db: AtlasDatabase) {
    private val dao = db.library()
    private val store = context.settingsStore
    private val themeKey = stringPreferencesKey("theme")
    private val sizeKey = stringPreferencesKey("text_size")
    private val historyKey = booleanPreferencesKey("history")
    private val gearKey = stringPreferencesKey("gear_v1")
    private val searchesKey = stringPreferencesKey("recent_searches")

    val entries = dao.catalog().map { rows ->
        withContext(Dispatchers.Default) { rows.map { JSONObject(it.json).toEntry() } }
    }
    val favorites = dao.favorites().map { it.toSet() }
    val visits = dao.visits()
    val settings = store.data.map { preferences ->
        Settings(preferences[themeKey] ?: "Sistema", preferences[sizeKey] ?: "Sistema",
            preferences[historyKey] ?: false,
            readGear(preferences),
            recentSearches(preferences[searchesKey]))
    }

    suspend fun importCatalog(allowDemo: Boolean) = withContext(Dispatchers.IO) {
        val rows = context.assets.list("").orEmpty().filter { it.endsWith(".json") }.flatMap { path ->
            val array = JSONArray(context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() })
            List(array.length()) { index ->
                val json = array.getJSONObject(index)
                require(json.getInt("schemaVersion") == 1)
                require(json.getString("reviewStatus") == "approved" || allowDemo && json.getString("reviewStatus") == "demo")
                val entry = json.toEntry()
                val locale = json.getString("locale")
                CatalogRow("${entry.id}:$locale", locale, json.toString())
            }
        }
        check(rows.map { it.id }.toSet().size == rows.size)
        db.withTransaction {
            val current = dao.catalogSnapshot()
            val old = current.associateBy { it.id }
            val newIds = rows.map { it.id }.toSet()
            val obsolete = old.keys - newIds
            if (obsolete.isNotEmpty()) dao.removeCatalog(obsolete.toList())
            val changed = rows.filter { old[it.id] != it }
            if (changed.isNotEmpty()) dao.upsertCatalog(changed)
        }
    }

    suspend fun toggleFavorite(id: String) = db.withTransaction {
        if (dao.hasFavorite(id)) dao.deleteFavorite(id) else dao.saveFavorite(Favorite(id))
    }
    suspend fun visit(id: String) {
        if (store.data.first()[historyKey] == true) dao.visit(Visit(id, System.currentTimeMillis()))
    }
    suspend fun clearHistory() {
        store.edit { it.remove(searchesKey) }
        dao.clearVisits()
    }
    private fun recentSearches(value: String?): List<String> {
        val array = JSONArray(value ?: "[]")
        return List(array.length(), array::getString)
    }
    suspend fun rememberSearch(query: String) {
        val term = query.trim().take(100)
        if (term.isEmpty()) return
        store.edit { preferences ->
            if (preferences[historyKey] == true) {
                val previous = recentSearches(preferences[searchesKey])
                val latest = listOf(term) + previous.filterNot { normalized(it) == normalized(term) }
                preferences[searchesKey] = JSONArray(latest.take(8)).toString()
            }
        }
    }
    suspend fun theme(value: String) { store.edit { it[themeKey] = value } }
    suspend fun textSize(value: String) { store.edit { it[sizeKey] = value } }
    suspend fun history(value: Boolean) {
        store.edit {
            it[historyKey] = value
            if (!value) it.remove(searchesKey)
        }
        if (!value) dao.clearVisits()
    }
    private fun readGear(preferences: Preferences): List<GearItem> {
        val saved = preferences[gearKey]
        if (saved == null) {
            return starterGear.mapIndexed { index, item ->
                item.copy(packed = preferences[booleanPreferencesKey("check_$index")] == true)
            }
        }
        val array = JSONArray(saved)
        return List(array.length()) { index ->
            val item = array.getJSONObject(index)
            GearItem(item.getString("id"), item.getString("name"), item.getBoolean("packed"))
        }
    }

    private suspend fun updateGear(transform: (List<GearItem>) -> List<GearItem>) {
        store.edit { preferences ->
            val current = readGear(preferences)
            val updated = transform(current)
            if (updated != current) {
                val array = JSONArray()
                updated.forEach { item ->
                    array.put(JSONObject().put("id", item.id).put("name", item.name).put("packed", item.packed))
                }
                preferences[gearKey] = array.toString()
            }
        }
    }

    suspend fun saveGear(id: String?, text: String) {
        val name = gearName(text)
        if (name.length !in 1..maxGearNameLength) return
        updateGear { current ->
            if (id == null) current + GearItem(UUID.randomUUID().toString(), name)
            else current.map { if (it.id == id) it.copy(name = name) else it }
        }
    }
    suspend fun checkGear(id: String, packed: Boolean) =
        updateGear { list -> list.map { if (it.id == id) it.copy(packed = packed) else it } }
    suspend fun removeGear(id: String) = updateGear { it.filterNot { item -> item.id == id } }
    suspend fun resetGearProgress() = updateGear { it.map { item -> item.copy(packed = false) } }

    suspend fun reset() {
        db.withTransaction {
            dao.clearFavorites()
            dao.clearVisits()
        }
        store.edit { it.clear() }
    }

    companion object {
        fun open(context: Context) = Library(context, Room.databaseBuilder(context, AtlasDatabase::class.java, "atlas.db").build())
    }
}
