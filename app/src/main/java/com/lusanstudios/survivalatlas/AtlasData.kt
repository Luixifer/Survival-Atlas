package com.lusanstudios.survivalatlas

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer
import java.util.Locale

@Entity
data class Card(@PrimaryKey val id: String, val category: String, val title: String, val json: String) {
    fun details() = JSONObject(json)
}

@Entity
data class Saved(@PrimaryKey val id: String)

@Entity
data class Recent(@PrimaryKey val id: String, val time: Long)

@Entity
data class ImportStamp(@PrimaryKey val key: Int = 0, val fingerprint: String)

@Dao
interface AtlasDao {
    @Query("SELECT * FROM Card ORDER BY title") fun cards(): kotlinx.coroutines.flow.Flow<List<Card>>
    @Query("SELECT id FROM Saved ORDER BY id") fun saved(): kotlinx.coroutines.flow.Flow<List<String>>
    @Query("SELECT id FROM Recent ORDER BY time DESC LIMIT 20") fun recent(): kotlinx.coroutines.flow.Flow<List<String>>
    @Query("SELECT fingerprint FROM ImportStamp WHERE key = 0") suspend fun fingerprint(): String?
    @Query("DELETE FROM Card") suspend fun removeCards()
    @Query("DELETE FROM Saved WHERE id = :id") suspend fun unsave(id: String)
    @Query("DELETE FROM Recent") suspend fun clearRecent()
    @Query("DELETE FROM Saved") suspend fun clearSaved()
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertCards(cards: List<Card>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun save(saved: Saved)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun record(recent: Recent)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun mark(stamp: ImportStamp)
}

@Database(entities = [Card::class, Saved::class, Recent::class, ImportStamp::class], version = 1)
abstract class AtlasDatabase : RoomDatabase() {
    abstract fun atlas(): AtlasDao

    companion object {
        @Volatile private var instance: AtlasDatabase? = null
        fun get(context: Context): AtlasDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AtlasDatabase::class.java, "atlas.db")
                .build().also { instance = it }
        }
    }
}

internal fun JSONArray.strings() = (0 until length()).map(::getString)
internal fun JSONArray.objects() = (0 until length()).map(::getJSONObject)
internal fun normalized(text: String): String = Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFD)
    .replace(Regex("\\p{M}+"), "")

internal fun matches(query: String, text: String): Boolean {
    val index = normalized(text)
    return normalized(query).trim().split(Regex("\\s+")).all(index::contains)
}

internal fun parseCatalog(sources: List<String>, debug: Boolean): List<Card> {
    val cards = sources.flatMap { JSONArray(it).objects() }.mapNotNull { item ->
        require(item.getInt("schemaVersion") == 1)
        val status = item.getString("reviewStatus")
        require(status == "approved" || (debug && status == "draft"))
        val category = item.getString("categoryId")
        require(category in categories)
        if (item.getString("locale") != "es") return@mapNotNull null
        Card(item.getString("id"), category, item.getString("title"), item.toString())
    }
    require(cards.map(Card::id).distinct().size == cards.size)
    return cards
}

internal class CatalogRepository(private val database: AtlasDatabase) {
    suspend fun import(sources: List<String>, debug: Boolean) {
        val cards = parseCatalog(sources, debug)
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        sources.forEach { digest.update(it.toByteArray(Charsets.UTF_8)); digest.update(0.toByte()) }
        val fingerprint = digest.digest().joinToString("") { "%02x".format(it) }
        database.withTransaction {
            val dao = database.atlas()
            if (dao.fingerprint() != fingerprint) {
                dao.removeCards()
                dao.insertCards(cards)
                dao.mark(ImportStamp(fingerprint = fingerprint))
            }
        }
    }
}

private val Context.settings by preferencesDataStore("settings")
private val themeKey = stringPreferencesKey("theme")
private val historyKey = booleanPreferencesKey("history")
private val textKey = booleanPreferencesKey("large_text")
private val searchesKey = stringPreferencesKey("searches")
private val kitKey = stringPreferencesKey("kit")

data class AtlasError(val message: String, val canReload: Boolean)

class AtlasModel(private val app: Application) : AndroidViewModel(app) {
    private val database = AtlasDatabase.get(app)
    private val dao = database.atlas()
    private val preferences = app.settings
    val error = MutableStateFlow<AtlasError?>(null)
    val loading = MutableStateFlow(true)
    private val start = SharingStarted.Eagerly
    val cards = dao.cards().stateIn(viewModelScope, start, emptyList())
    val saved = dao.saved().stateIn(viewModelScope, start, emptyList())
    val recent = dao.recent().stateIn(viewModelScope, start, emptyList())
    val theme = preferences.data.map { it[themeKey] ?: "Sistema" }.stateIn(viewModelScope, start, "Sistema")
    val history = preferences.data.map { it[historyKey] ?: false }.stateIn(viewModelScope, start, false)
    val largeText = preferences.data.map { it[textKey] ?: false }.stateIn(viewModelScope, start, false)
    val searches = preferences.data.map { values ->
        JSONArray(values[searchesKey] ?: "[]").strings()
    }.stateIn(viewModelScope, start, emptyList())
    val kit = preferences.data.map { it[kitKey].orEmpty().split('|').filter(String::isNotBlank).toSet() }
        .stateIn(viewModelScope, start, emptySet())

    init { load() }

    fun load() {
        loading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val files = app.assets.list("").orEmpty().filter { it.endsWith(".json") }.sorted()
                val contents = files.map { app.assets.open(it).bufferedReader().use { reader -> reader.readText() } }
                CatalogRepository(database).import(contents, app.packageName.endsWith(".debug"))
                error.value = null
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error.value = AtlasError("No se pudo cargar la biblioteca local.", canReload = true)
            } finally {
                loading.value = false
            }
        }
    }

    private fun change(action: suspend () -> Unit) {
        viewModelScope.launch {
            try { action() }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { error.value = AtlasError("No se pudo guardar el cambio local.", canReload = false) }
        }
    }

    fun save(id: String, enabled: Boolean) = change {
        if (enabled) dao.save(Saved(id)) else dao.unsave(id)
    }

    fun record(id: String) {
        if (history.value) change { dao.record(Recent(id, System.currentTimeMillis())) }
    }

    fun setHistory(enabled: Boolean) = change {
        preferences.edit {
            it[historyKey] = enabled
            if (!enabled) it.remove(searchesKey)
        }
        if (!enabled) dao.clearRecent()
    }
    fun clearHistory() = change {
        dao.clearRecent()
        preferences.edit { it.remove(searchesKey) }
    }
    fun recordSearch(query: String) = change {
        val term = query.trim().take(120)
        if (term.isNotEmpty()) preferences.edit { settings ->
            if (settings[historyKey] == true) {
                val previous = JSONArray(settings[searchesKey] ?: "[]").strings()
                val updated = (listOf(term) + previous.filter { normalized(it) != normalized(term) }).take(8)
                settings[searchesKey] = JSONArray(updated).toString()
            }
        }
    }
    fun setTheme(value: String) = change { preferences.edit { it[themeKey] = value } }
    fun setLargeText(value: Boolean) = change { preferences.edit { it[textKey] = value } }
    fun setKit(id: String, checked: Boolean) = change {
        preferences.edit { settings ->
            val selected = settings[kitKey].orEmpty().split('|').filter(String::isNotBlank).toSet()
            settings[kitKey] = (if (checked) selected + id else selected - id).joinToString("|")
        }
    }
    fun clearLocal() = change {
        preferences.edit { it.clear() }
        database.withTransaction { dao.clearSaved(); dao.clearRecent() }
    }
}
