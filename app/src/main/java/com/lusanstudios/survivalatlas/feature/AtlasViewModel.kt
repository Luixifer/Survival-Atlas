package com.lusanstudios.survivalatlas.feature

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lusanstudios.survivalatlas.BuildConfig
import com.lusanstudios.survivalatlas.data.FieldNote
import com.lusanstudios.survivalatlas.data.TrailPoint
import com.lusanstudios.survivalatlas.data.SavedExpedition
import com.lusanstudios.survivalatlas.data.ImportedGpx
import com.lusanstudios.survivalatlas.core.TrailRecorder
import com.lusanstudios.survivalatlas.data.Waypoint
import com.lusanstudios.survivalatlas.data.JournalEntry
import com.lusanstudios.survivalatlas.data.Library
import com.lusanstudios.survivalatlas.data.Settings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class AtlasViewModel(application: Application) : AndroidViewModel(application) {
    private val library = Library.open(application)
    private val writes = Mutex()
    val loading = MutableStateFlow(true)
    val error = MutableStateFlow<String?>(null)
    val entries = library.entries.catch { error.value = "No se pudo leer el catálogo." }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val favorites = library.favorites.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())
    val visits = library.visits.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val notes = library.notes
        .catch { error.value = "No se pudieron leer tus notas." }
        .stateIn<List<FieldNote>?>(viewModelScope, SharingStarted.Eagerly, null)
    val waypoints = library.waypoints.catch { error.value = "No se pudieron leer los puntos." }
        .stateIn<List<Waypoint>?>(viewModelScope, SharingStarted.Eagerly, null)
    val trail = library.trail.catch { error.value = "No se pudo leer el recorrido." }
        .stateIn<List<TrailPoint>?>(viewModelScope, SharingStarted.Eagerly, null)
    internal val unfinishedTrailSession = library.unfinishedTrailSession
        .catch { error.value = "No se pudo comprobar el estado del registro GPS." }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val expeditions = library.expeditions.catch { error.value = "No se pudo leer el historial de expediciones." }
        .stateIn<List<SavedExpedition>?>(viewModelScope, SharingStarted.Eagerly, null)
    val journal = library.journal.catch { error.value = "No se pudo leer el diario." }
        .stateIn<List<JournalEntry>?>(viewModelScope, SharingStarted.Eagerly, null)
    val settings = library.settings.catch { error.value = "No se pudieron leer los ajustes." }
        .stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    init { reload() }

    fun reload() {
        viewModelScope.launch {
            loading.value = true
            try {
                library.importCatalog(BuildConfig.DEBUG)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error.value = "No se pudo cargar el catálogo local."
            } finally {
                loading.value = false
            }
        }
    }

    private fun change(onSuccess: () -> Unit = {}, action: suspend () -> Unit) {
        viewModelScope.launch {
            writes.withLock {
                try {
                    action()
                    onSuccess()
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    error.value = "No se pudo guardar el cambio."
                }
            }
        }
    }

    fun favorite(id: String) = change { library.toggleFavorite(id) }
    fun visit(id: String) = change { library.visit(id) }
    fun clearHistory() = change { library.clearHistory() }
    fun rememberSearch(query: String) = change { library.rememberSearch(query) }
    fun theme(value: String) = change { library.theme(value) }
    fun toggleFieldNight() = change { library.toggleFieldNight() }
    fun textSize(value: String) = change { library.textSize(value) }
    fun history(value: Boolean) = change { library.history(value) }
    fun selectGearList(id: String) = change { library.selectGearList(id) }
    fun createGearList(name: String, sourceId: String?) = change { library.createGearList(name, sourceId) }
    fun createGearFromTemplate(templateId: String, name: String, onSaved: () -> Unit) =
        change(onSaved) { library.createGearFromTemplate(templateId, name) }
    fun createExpeditionList(name: String, materials: List<String>, onSaved: () -> Unit) =
        change(onSaved) { library.createExpeditionList(name, materials) }
    fun renameGearList(id: String, name: String) = change { library.renameGearList(id, name) }
    fun removeGearList(id: String) = change { library.removeGearList(id) }
    fun checkGear(listId: String, id: String, packed: Boolean) = change { library.checkGear(listId, id, packed) }
    fun saveGear(listId: String, id: String?, name: String) = change { library.saveGear(listId, id, name) }
    fun removeGear(listId: String, id: String) = change { library.removeGear(listId, id) }
    fun setFieldMaterial(entryId: String, material: String, checked: Boolean) =
        change { library.setFieldMaterial(entryId, material, checked) }

    fun addMaterials(listId: String, materials: List<String>) = change { library.addMaterials(listId, materials) }
    fun resetGearProgress(listId: String) = change { library.resetGearProgress(listId) }
    fun saveNote(id: String, title: String, body: String, onSaved: () -> Unit) = change(onSaved) { library.saveNote(id, title, body) }
    fun deleteNote(id: String, onDeleted: () -> Unit) = change(onDeleted) { library.deleteNote(id) }
    fun saveJournal(id: String?, title: String, kind: String, body: String, lat: String, lon: String, onSaved: () -> Unit) =
        change(onSaved) { library.saveJournal(id, title, kind, body, lat, lon) }
    fun deleteJournal(id: String, onDeleted: () -> Unit) = change(onDeleted) { library.deleteJournal(id) }
    fun saveWaypoint(name: String, kind: String, lat: Double, lon: Double, accuracy: Double?, onSaved: () -> Unit) =
        change(onSaved) { library.saveWaypoint(name,kind,lat,lon,accuracy) }
    fun deleteWaypoint(id: String, onDeleted: () -> Unit) = change(onDeleted) { library.deleteWaypoint(id) }
    fun appendTrail(point: TrailPoint) = change { library.appendTrail(point) }
    internal suspend fun recordTrailSample(point: TrailPoint): Boolean = writes.withLock { library.appendTrail(point) }
    fun clearTrail() = change { library.clearTrail() }
    fun archiveExpedition(name: String, onSaved: () -> Unit) = change(onSaved) {
        require(!TrailRecorder.state.value.active)
        library.archiveExpedition(name)
    }
    internal fun importExpedition(imported: ImportedGpx, onSaved: () -> Unit) = change(onSaved) {
        library.importExpedition(imported)
    }
    fun restoreExpedition(id: String, onSaved: () -> Unit) = change(onSaved) {
        require(!TrailRecorder.state.value.active)
        library.restoreExpedition(id)
    }
    fun renameExpedition(id: String, name: String, onSaved: () -> Unit) = change(onSaved) { library.renameExpedition(id,name) }
    fun deleteExpedition(id: String, onSaved: () -> Unit) = change(onSaved) { library.deleteExpedition(id) }
    fun recordAcademyCorrect(id: String) = change { library.recordAcademyCorrect(id) }
    fun reset() {
        com.lusanstudios.survivalatlas.core.TrailRecorder.stop(getApplication<Application>())
        change { library.reset() }
    }
}
