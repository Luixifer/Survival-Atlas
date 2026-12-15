package com.lusanstudios.survivalatlas.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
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
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.text.Normalizer
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.distinctUntilChanged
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
    fun matches(query: String): Boolean = searchMatches(query)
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
            strings("tags") + strings("aliases") + strings("environments") +
            strings("materials") + strings("warnings") + strings("mistakes") +
            listOf(getString("limitations")) + objects("steps") { it.getString("text") }).joinToString(" ")),
    )
}

@Entity
data class CatalogRow(@PrimaryKey val id: String, val locale: String, val json: String)

@Entity
data class Favorite(@PrimaryKey val id: String)

@Entity
data class Visit(@PrimaryKey val id: String, val timestamp: Long)

@Entity
data class FieldNote(@PrimaryKey val entryId: String, val title: String, val body: String, val updatedAt: Long)

internal const val maxFieldNoteLength = 2000

internal val migration1To2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `FieldNote` (`entryId` TEXT NOT NULL, `title` TEXT NOT NULL, " +
                "`body` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`entryId`))",
        )
    }
}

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
    @Query("SELECT * FROM FieldNote ORDER BY updatedAt DESC, entryId") fun notes(): kotlinx.coroutines.flow.Flow<List<FieldNote>>
    @Upsert suspend fun upsertNote(note: FieldNote)
    @Query("DELETE FROM FieldNote WHERE entryId = :id") suspend fun deleteNote(id: String)
    @Query("DELETE FROM FieldNote") suspend fun clearNotes()
}

@Database(entities = [CatalogRow::class, Favorite::class, Visit::class, FieldNote::class], version = 2)
abstract class AtlasDatabase : RoomDatabase() {
    abstract fun library(): LibraryDao
}

private val Context.settingsStore by preferencesDataStore("atlas")
data class Settings(val theme: String = "Oscuro", val textSize: String = "Sistema",
                    val history: Boolean = false, val gearLists: GearLists = readGearLists(androidx.datastore.preferences.core.emptyPreferences()),
                    val searches: List<String> = emptyList(), val academyCorrect: Set<String> = emptySet(),
                    val checkedFieldMaterials: Set<String> = emptySet())

class Library(private val context: Context, private val db: AtlasDatabase) {
    private val dao = db.library()
    private val store = context.settingsStore
    private val waypointKey = stringPreferencesKey("waypoints_v1")
    private val trailKey = TrailStore.key
    private val expeditionsKey = stringPreferencesKey("saved_expeditions_v1")
    private val journalKey = stringPreferencesKey("expedition_journal_v1")
    private val themeKey = stringPreferencesKey("theme")
    private val previousThemeKey = stringPreferencesKey("theme_before_field_night")
    private val sizeKey = stringPreferencesKey("text_size")
    private val historyKey = booleanPreferencesKey("history")
    private val searchesKey = stringPreferencesKey("recent_searches")
    private val academyCorrectKey = stringSetPreferencesKey("academy_correct_v1")

    private val fieldMaterialsKey = stringSetPreferencesKey("checked_field_materials_v1")

    val entries = dao.catalog().map { rows ->
        withContext(Dispatchers.Default) { rows.map { JSONObject(it.json).toEntry() } }
    }
    val favorites = dao.favorites().map { it.toSet() }
    val visits = dao.visits()
    val notes = dao.notes()
    val waypoints = store.data.map { readWaypoints(it[waypointKey]) }
    val trail = store.data.map { it[trailKey] }.distinctUntilChanged().map { readTrail(it) }
    internal val unfinishedTrailSession = store.data.map { it[TrailStore.sessionKey] != null }
    val expeditions = store.data.map { it[expeditionsKey] }.distinctUntilChanged().map { readExpeditions(it) }
    val journal = store.data.map { readJournal(it[journalKey]) }
    val settings = store.data.map { preferences ->
        Settings(preferences[themeKey] ?: "Oscuro", preferences[sizeKey] ?: "Sistema",
            preferences[historyKey] ?: false,
            readGearLists(preferences),
            recentSearches(preferences[searchesKey]),
            preferences[academyCorrectKey].orEmpty().intersect(academyQuestionIds),
            preferences[fieldMaterialsKey].orEmpty())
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
    suspend fun theme(value: String) {
        store.edit { preferences ->
            val current = preferences[themeKey] ?: "Oscuro"
            if (value == "Campo nocturno" && current != value) {
                preferences[previousThemeKey] = current
            }
            preferences[themeKey] = value
        }
    }

    suspend fun toggleFieldNight() {
        store.edit { preferences ->
            val current = preferences[themeKey] ?: "Oscuro"
            if (current == "Campo nocturno") {
                preferences[themeKey] = preferences[previousThemeKey]
                    ?.takeIf { it in listOf("Sistema", "Claro", "Oscuro") } ?: "Oscuro"
                preferences.remove(previousThemeKey)
            } else {
                preferences[previousThemeKey] = current
                preferences[themeKey] = "Campo nocturno"
            }
        }
    }
    suspend fun textSize(value: String) { store.edit { it[sizeKey] = value } }
    suspend fun history(value: Boolean) {
        store.edit {
            it[historyKey] = value
            if (!value) it.remove(searchesKey)
        }
        if (!value) dao.clearVisits()
    }
    private suspend fun updateGearLists(transform: (GearLists) -> GearLists) {
        store.edit { preferences ->
            val current = readGearLists(preferences)
            val updated = transform(current)
            if (updated != current) preferences[gearListsKey] = updated.encode()
        }
    }

    private suspend fun updateList(id: String, transform: (GearList) -> GearList) =
        updateGearLists { state -> state.copy(lists = state.lists.map { if (it.id == id) transform(it) else it }) }

    suspend fun selectGearList(id: String) = updateGearLists { state ->
        if (state.lists.any { it.id == id }) state.copy(activeId = id) else state
    }

    suspend fun createGearList(text: String, sourceId: String?) {
        val name = gearName(text)
        if (name.length !in 1..maxGearNameLength) return
        updateGearLists { state ->
            val source = state.lists.firstOrNull { it.id == sourceId }
            if (sourceId != null && source == null) return@updateGearLists state
            val id = UUID.randomUUID().toString()
            val list = GearList(id, name, source?.items.orEmpty().map { it.copy(packed = false) })
            state.copy(lists = state.lists + list, activeId = id)
        }
    }

    suspend fun createGearFromTemplate(templateId: String, name: String) =
        updateGearLists { state -> state.fromTemplate(templateId, name) { UUID.randomUUID().toString() } }

    suspend fun createExpeditionList(text: String, materials: List<String>) {
        val name = gearName(text)
        require(name.length in 1..maxGearNameLength && materials.isNotEmpty())
        updateGearLists { state ->
            val list = GearList(UUID.randomUUID().toString(), name, emptyList())
                .withMaterials(materials) { UUID.randomUUID().toString() }
            state.copy(lists = state.lists + list, activeId = list.id)
        }
    }

    suspend fun renameGearList(id: String, text: String) {
        val name = gearName(text)
        if (name.length !in 1..maxGearNameLength) return
        updateList(id) { it.copy(name = name) }
    }

    suspend fun removeGearList(id: String) = updateGearLists { state ->
        val remaining = state.lists.filterNot { it.id == id }
        if (remaining.isEmpty()) state
        else GearLists(remaining, if (state.activeId == id) remaining.first().id else state.activeId)
    }

    suspend fun saveGear(listId: String, id: String?, text: String) {
        val name = gearName(text)
        if (name.length !in 1..maxGearNameLength) return
        updateList(listId) { list ->
            val updated = if (id == null) list.items + GearItem(UUID.randomUUID().toString(), name)
            else list.items.map { if (it.id == id) it.copy(name = name) else it }
            list.copy(items = updated)
        }
    }

    suspend fun addMaterials(listId: String, materials: List<String>) = updateList(listId) { list ->
        list.withMaterials(materials) { UUID.randomUUID().toString() }
    }

    suspend fun checkGear(listId: String, id: String, packed: Boolean) = updateList(listId) { list ->
        list.copy(items = list.items.map { if (it.id == id) it.copy(packed = packed) else it })
    }
    suspend fun removeGear(listId: String, id: String) = updateList(listId) { list ->
        list.copy(items = list.items.filterNot { it.id == id })
    }
    suspend fun resetGearProgress(listId: String) = updateList(listId) { list ->
        list.copy(items = list.items.map { it.copy(packed = false) })
    }

    suspend fun saveNote(entryId: String, title: String, body: String) {
        val text = body.trim()
        if (text.length in 1..maxFieldNoteLength) {
            dao.upsertNote(FieldNote(entryId, title, text, System.currentTimeMillis()))
        }
    }

    suspend fun deleteNote(entryId: String) = dao.deleteNote(entryId)

    suspend fun saveJournal(id: String?, title: String, kind: String, body: String, lat: String, lon: String) {
        require(title.trim().length in 1..80 && body.trim().length in 1..2000)
        require(kind in journalKinds && lat.length <= 24 && lon.length <= 24 && journalCoordinatesValid(lat, lon))
        store.edit { preferences ->
            val previous = readJournal(preferences[journalKey])
            require(if (id == null) previous.size < maxJournalEntries else previous.any { it.id == id })
            val entry = JournalEntry(id ?: UUID.randomUUID().toString(), title.trim(), kind, body.trim(),
                lat.trim(), lon.trim(), System.currentTimeMillis())
            preferences[journalKey] = (previous.filterNot { it.id == entry.id } + entry).encodeJournal()
        }
    }

    suspend fun deleteJournal(id: String) {
        store.edit { preferences ->
            preferences[journalKey] = readJournal(preferences[journalKey]).filterNot { it.id == id }.encodeJournal()
        }
    }

    suspend fun saveWaypoint(name: String, kind: String, lat: Double, lon: Double, accuracy: Double?) {
        require(name.trim().length in 1..80 && kind in waypointKinds && validPoint(lat,lon))
        require(accuracy == null || (accuracy.isFinite() && accuracy in 0.0..100.0))
        store.edit { preferences ->
            val previous = readWaypoints(preferences[waypointKey])
            require(previous.size < maxWaypoints)
            val point = Waypoint(UUID.randomUUID().toString(),name.trim(),kind,lat,lon,accuracy,System.currentTimeMillis())
            preferences[waypointKey] = (previous + point).encodeWaypoints()
        }
    }

    suspend fun deleteWaypoint(id: String) {
        store.edit { preferences ->
            preferences[waypointKey] = readWaypoints(preferences[waypointKey]).filterNot { it.id == id }.encodeWaypoints()
        }
    }

    suspend fun appendTrail(point: TrailPoint): Boolean {
        var saved = false
        store.edit { preferences ->
            val previous = readTrail(preferences[trailKey])
            if (canAppendTrail(previous,point)) {
                preferences[trailKey] = (previous + point).encodeTrail()
                saved = true
            }
        }
        return saved
    }

    suspend fun clearTrail() { store.edit { it.remove(trailKey); it.remove(TrailStore.sessionKey) } }

    suspend fun archiveExpedition(name: String) {
        store.edit { prefs ->
            val active = readTrail(prefs[trailKey])
            val history = readExpeditions(prefs[expeditionsKey])
            require(canArchiveExpedition(history,active,name))
            val saved = SavedExpedition(UUID.randomUUID().toString(),name.trim(),System.currentTimeMillis(),active)
            prefs[expeditionsKey] = (history + saved).encodeExpeditions()
            prefs.remove(trailKey)
            prefs.remove(TrailStore.sessionKey)
        }
    }

    internal suspend fun importExpedition(imported: ImportedGpx) {
        store.edit { prefs ->
            val history = readExpeditions(prefs[expeditionsKey])
            require(canImportExpedition(history, imported))
            val saved=SavedExpedition(UUID.randomUUID().toString(),imported.name.trim(),System.currentTimeMillis(),imported.points,true)
            prefs[expeditionsKey]=(history+saved).encodeExpeditions()
        }
    }

    suspend fun restoreExpedition(id: String) {
        store.edit { prefs ->
            val saved = readExpeditions(prefs[expeditionsKey]).first { it.id == id }
            require(!saved.imported && canRestoreExpedition(readTrail(prefs[trailKey]),saved))
            prefs[trailKey] = saved.points.encodeTrail()
            prefs.remove(TrailStore.sessionKey)
        }
    }

    suspend fun renameExpedition(id: String, name: String) {
        require(validExpeditionName(name))
        store.edit { prefs ->
            val history = readExpeditions(prefs[expeditionsKey])
            require(history.any { it.id == id })
            prefs[expeditionsKey] = history.map { if(it.id==id) it.copy(name=name.trim()) else it }.encodeExpeditions()
        }
    }

    suspend fun deleteExpedition(id: String) {
        store.edit { prefs ->
            prefs[expeditionsKey] = readExpeditions(prefs[expeditionsKey]).filterNot { it.id==id }.encodeExpeditions()
        }
    }

    suspend fun setFieldMaterial(entryId: String, material: String, checked: Boolean) {
        store.edit { preferences ->
            val key = fieldMaterialKey(entryId, material)
            val previous = preferences[fieldMaterialsKey].orEmpty()
            preferences[fieldMaterialsKey] = if (checked) previous + key else previous - key
        }
    }

    suspend fun recordAcademyCorrect(questionId: String) {
        store.edit { preferences ->
            preferences[academyCorrectKey] = academyRecordCorrect(preferences[academyCorrectKey].orEmpty(), questionId)
        }
    }

    suspend fun reset() {
        db.withTransaction {
            dao.clearFavorites()
            dao.clearVisits()
            dao.clearNotes()
        }
        store.edit { it.clear() }
    }

    companion object {
        fun open(context: Context) = Library(context, Room.databaseBuilder(context, AtlasDatabase::class.java, "atlas.db").addMigrations(migration1To2).build())
    }
}

internal object TrailStore {
    val key = stringPreferencesKey("return_trail_v1")
    val sessionKey = stringPreferencesKey("return_trail_session_v1")
    suspend fun snapshot(context: Context): List<TrailPoint> = readTrail(context.settingsStore.data.first()[key])
    suspend fun isCurrent(context: Context, token: String): Boolean = context.settingsStore.data.first()[sessionKey]==token
    suspend fun begin(context: Context, token: String) {
        context.settingsStore.edit { it[sessionKey] = token }
    }
    // A stopped worker must never invalidate a newer recording session.
    suspend fun end(context: Context, token: String) {
        context.settingsStore.edit { prefs ->
            if (prefs[sessionKey] == token) prefs.remove(sessionKey)
        }
    }

    suspend fun appendRecording(context: Context, token: String, point: TrailPoint): TrailWriteResult {
        var result = TrailWriteResult.ENDED
        context.settingsStore.edit { prefs ->
            val previous = readTrail(prefs[key])
            result = recordingWriteDecision(prefs[sessionKey], token, previous, point)
            if (result == TrailWriteResult.SAVED) prefs[key] = (previous+point).encodeTrail()
        }
        return result
    }
}
