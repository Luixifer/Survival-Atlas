package com.lusanstudios.survivalatlas.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lusanstudios.survivalatlas.core.FieldIcon
import com.lusanstudios.survivalatlas.data.Entry
import com.lusanstudios.survivalatlas.data.GearList

internal data class FieldCollection(val id: String, val title: String, val summary: String, val categories: Set<String>) {
    fun entriesIn(entries: List<Entry>) = entries.filter { it.category in categories }
}

internal val fieldCollections = listOf(
    FieldCollection("plan", "Antes de salir", "Equipo, meteorología y orientación", setOf("equipment", "weather", "navigation")),
    FieldCollection("route", "Durante la ruta", "Agua, desplazamiento y protección térmica", setOf("water", "mobility", "shelter")),
    FieldCollection("observe", "Observar el entorno", "Flora, rastros y distintos paisajes", setOf("plants", "tracking", "environments")),
)

@Composable
internal fun FieldHome(
    entries: List<Entry>,
    recent: Entry?,
    gear: GearList,
    search: () -> Unit,
    emergency: () -> Unit,
    checklist: () -> Unit,
    browse: () -> Unit,
    tools: () -> Unit,
    openCollection: (String) -> Unit,
    openEntry: (String) -> Unit,
    academy: (() -> Unit)? = null,
) {
    Page {
        ExpeditionCover(Panorama, search)
        EmergencyLink(emergency)
        recent?.let {
            FieldSection("Continuar leyendo")
            EntryCard(it, openEntry)
        }
        FieldSection("Guías para tu salida", "Explorar", browse)
        val largeText = LocalDensity.current.fontScale > 1.35f
        fieldCollections.forEach { collection ->
            val count = collection.entriesIn(entries).size
            Surface(
                onClick = { openCollection(collection.id) },
                shape = FieldShape,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(Modifier.fillMaxWidth()) {
                    if (!largeText) {
                        Cover(categoryArt(collection.categories.first()),
                            Modifier.fillMaxWidth().height(116.dp).padding(6.dp))
                    }
                    Row(Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        if (largeText) FieldIcon(collection.categories.first(), dimension = 30)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(collection.title, style = MaterialTheme.typography.titleLarge)
                            Text(collection.summary, style = MaterialTheme.typography.bodyMedium)
                            if (entries.isNotEmpty()) {
                                Text(if (count == 1) "1 ficha" else "$count fichas",
                                    modifier = Modifier.testTag("collection-count-${collection.id}"),
                                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        FieldIcon("next")
                    }
                }
            }
        }
        if (academy != null) {
            FieldSection("Aprende y practica")
            ActionTile("book", "Academia de campo", "Ejercicios offline · Prototipo", Modifier.fillMaxWidth(), academy)
        }
        FieldSection("Tu equipo")
        GearShortcut(gear, checklist)
        ActionTile("tools", "Instrumentos", "Brújula, posición y luz", Modifier.fillMaxWidth(), tools)
    }
}
