package com.lusanstudios.survivalatlas.feature

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lusanstudios.survivalatlas.BuildConfig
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

    private fun change(action: suspend () -> Unit) {
        viewModelScope.launch {
            writes.withLock {
                try {
                    action()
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
    fun textSize(value: String) = change { library.textSize(value) }
    fun history(value: Boolean) = change { library.history(value) }
    fun checkGear(id: String, packed: Boolean) = change { library.checkGear(id, packed) }
    fun saveGear(id: String?, name: String) = change { library.saveGear(id, name) }
    fun removeGear(id: String) = change { library.removeGear(id) }
    fun resetGearProgress() = change { library.resetGearProgress() }
    fun reset() = change { library.reset() }
}
