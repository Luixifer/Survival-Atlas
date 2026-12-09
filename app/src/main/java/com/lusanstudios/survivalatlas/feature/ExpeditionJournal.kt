package com.lusanstudios.survivalatlas.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import com.lusanstudios.survivalatlas.core.FieldIcon
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lusanstudios.survivalatlas.data.*
import java.text.DateFormat
import java.util.Date

@Composable
internal fun ExpeditionJournalPage(entries: List<JournalEntry>?, model: AtlasViewModel) {
    var editing by rememberSaveable { mutableStateOf(false) }
    var id by rememberSaveable { mutableStateOf<String?>(null) }
    var title by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableStateOf(journalKinds.first()) }
    var body by rememberSaveable { mutableStateOf("") }
    var latitude by rememberSaveable { mutableStateOf("") }
    var longitude by rememberSaveable { mutableStateOf("") }
    var search by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    var removing by rememberSaveable { mutableStateOf<String?>(null) }
    fun edit(entry: JournalEntry?) {
        id = entry?.id
        title = entry?.title.orEmpty()
        kind = entry?.kind ?: journalKinds.first()
        body = entry?.body.orEmpty()
        latitude = entry?.latitude.orEmpty()
        longitude = entry?.longitude.orEmpty()
        editing = true
    }
    Page {
        FieldTitle("Diario de expedición", "journal")
        Text("Registro personal sin conexión. No envía avisos ni comparte tu posición.")
        if (entries == null) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        } else if (editing) {
            Plate {
                FieldSection(if (id == null) "Nuevo registro" else "Editar registro")
                OutlinedTextField(title, { title = it.take(80) }, label = { Text("Nombre de la salida") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Text("Tipo de registro", style = MaterialTheme.typography.titleMedium)
                journalKinds.forEach { option ->
                    FilterChip(selected = kind == option, onClick = { kind = option },
                        label = { Text(option) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp))
                }
                OutlinedTextField(body, { body = it.take(2000) }, label = { Text("Anotación") }, minLines = 4, modifier = Modifier.fillMaxWidth())
                Text("${body.length}/2000", style = MaterialTheme.typography.bodySmall)
                Text("Coordenadas opcionales · grados decimales introducidos manualmente")
                OutlinedTextField(latitude, { latitude = it.take(24) }, label = { Text("Latitud") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(longitude, { longitude = it.take(24) }, label = { Text("Longitud") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                val validCoordinates = journalCoordinatesValid(latitude, longitude)
                if (!validCoordinates) Text("Introduce ambas coordenadas válidas o deja ambos campos vacíos.", color = MaterialTheme.colorScheme.error)
                Button(enabled = title.isNotBlank() && body.isNotBlank() && validCoordinates,
                    onClick = { model.saveJournal(id, title, kind, body, latitude, longitude) { editing = false; search = ""; filter = null } },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Guardar registro") }
                OutlinedButton(onClick = { editing = false }, modifier = Modifier.fillMaxWidth()) { Text("Cancelar") }
            }
        } else {
            if (entries.isEmpty()) {
                PersonalEmpty(PersonalSpace.JOURNAL, "Todavía no tienes anotaciones.",
                    "Anota una observación, un cambio de ruta o qué llevarías la próxima vez.") {
                    Button(onClick = { edit(null) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                        Text("Nuevo registro")
                    }
                }
            } else {
                Button(onClick = { edit(null) }, enabled = entries.size < maxJournalEntries,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Nuevo registro") }
                Text("${entries.size} de $maxJournalEntries registros")
                if (entries.size >= maxJournalEntries) Text("Has alcanzado el límite. Borra un registro para añadir otro.")
                SearchField(search, { search = it.take(200) }, label = "Buscar registros")
                FieldSection("Tipo de anotación")
                FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("Todos los registros") })
                journalKinds.forEach { option ->
                    FilterChip(selected = filter == option, onClick = { filter = option },
                        label = { Text(option) }, modifier = Modifier.heightIn(min = 48.dp))
                }
                val shown = remember(entries, search, filter) { filterJournalEntries(entries, search, filter) }
                Text("${shown.size} de ${entries.size} registros", style = MaterialTheme.typography.labelLarge)
                if (shown.isEmpty()) Text("No hay registros que coincidan.")
                if (search.isNotBlank() || filter != null) TextButton(onClick = { search = ""; filter = null }) { Text("Limpiar filtros") }
                shown.forEach { entry -> key(entry.id) {
                    Plate {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            FieldIcon(when (entry.kind) {
                                "Incidencia" -> "warning"
                                "Nota de ruta" -> "route"
                                else -> "book"
                            }, if (entry.kind == "Incidencia") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary, 30)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(entry.title, style = MaterialTheme.typography.titleLarge)
                                Text(entry.kind, style = MaterialTheme.typography.labelLarge,
                                    color = if (entry.kind == "Incidencia") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary)
                                Text("Editado: " + DateFormat.getDateTimeInstance().format(Date(entry.updatedAt)),
                                    style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Text(entry.body, style = MaterialTheme.typography.bodyLarge)
                        if (entry.latitude.isNotBlank()) {
                            Surface(shape = FieldShape, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Coordenadas manuales", style = MaterialTheme.typography.labelLarge)
                                    Text("Latitud: ${entry.latitude} · Longitud: ${entry.longitude}")
                                }
                            }
                        }
                        OutlinedButton(onClick = { edit(entry) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Editar registro") }
                        TextButton(onClick = { removing = entry.id }) { Text("Eliminar registro") }
                    }
                } }
            }
        }
    }
    removing?.let { target ->
        AlertDialog(onDismissRequest = { removing = null }, title = { Text("¿Eliminar registro?") },
            text = { Text("Esta anotación se eliminará del dispositivo.") },
            confirmButton = { TextButton(onClick = { model.deleteJournal(target) { removing = null } }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { removing = null }) { Text("Cancelar") } })
    }
}
