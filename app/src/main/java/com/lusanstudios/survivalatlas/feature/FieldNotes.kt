package com.lusanstudios.survivalatlas.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lusanstudios.survivalatlas.core.FieldIcon
import com.lusanstudios.survivalatlas.data.Entry
import com.lusanstudios.survivalatlas.data.FieldNote
import com.lusanstudios.survivalatlas.data.maxFieldNoteLength
import com.lusanstudios.survivalatlas.data.normalized

@Composable
internal fun NotesShortcut(count: Int, open: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(onClick = open, modifier = Modifier.fillMaxWidth(), shape = FieldShape,
        color = colors.primaryContainer, contentColor = colors.onPrimaryContainer) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            FieldIcon("book", colors.onPrimaryContainer)
            Column(Modifier.weight(1f)) {
                Text("Notas personales", style = MaterialTheme.typography.titleMedium)
                Text(when (count) {
                    0 -> "Tus apuntes de las fichas"
                    1 -> "1 nota"
                    else -> "$count notas"
                })
            }
            FieldIcon("next", colors.onPrimaryContainer)
        }
    }
}

@Composable
internal fun PersonalNote(note: FieldNote?, open: () -> Unit) {
    if (note == null) {
        TextButton(onClick = open) { Text("Añadir nota personal") }
    } else {
        Plate {
            Text("Tu nota personal", style = MaterialTheme.typography.titleMedium)
            Text(note.body, maxLines = 3, overflow = TextOverflow.Ellipsis)
            TextButton(onClick = open) { Text("Leer o editar tu nota") }
        }
    }
}

@Composable
internal fun FieldNotesPage(
    notes: List<FieldNote>,
    entries: List<Entry>,
    edit: (String) -> Unit,
    openEntry: (String) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val term = normalized(query.trim())
    val entriesById = entries.associateBy { it.id }
    val shown = notes.filter {
        term in normalized(entriesById[it.entryId]?.title ?: it.title) || term in normalized(it.body)
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FieldTitle("Notas personales", "journal")
                if (notes.isNotEmpty()) SearchField(query, { query = it }, "Buscar en notas")
            }
        }
        if (shown.isEmpty()) item {
            if (notes.isEmpty()) {
                PersonalEmpty(PersonalSpace.NOTES, "Aún no tienes notas",
                    "Abre una ficha y toca «Añadir nota personal» para guardar tu primer apunte.")
            } else {
                Plate { Text("Ninguna nota coincide con la búsqueda.") }
            }
        }
        items(shown, key = FieldNote::entryId) { note ->
            val entry = entriesById[note.entryId]
            Plate {
                Text(entry?.title ?: note.title, style = MaterialTheme.typography.titleMedium)
                Text(note.body, maxLines = 3, overflow = TextOverflow.Ellipsis)
                TextButton(onClick = { edit(note.entryId) }) { Text("Leer o editar tu nota") }
                if (entry != null) TextButton(onClick = { openEntry(entry.id) }) { Text("Abrir ficha") }
            }
        }
    }
}

@Composable
internal fun FieldNoteEditor(
    id: String,
    title: String,
    note: FieldNote?,
    model: AtlasViewModel,
    onDone: () -> Unit,
) {
    var draft by rememberSaveable(id) { mutableStateOf(note?.body.orEmpty()) }
    var confirmDelete by rememberSaveable(id) { mutableStateOf(false) }
    val trimmed = draft.trim()
    val tooLong = trimmed.length > maxFieldNoteLength
    Page {
        Heading("Tu nota personal")
        Text(title, style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = draft,
            onValueChange = { draft = it },
            label = { Text("Apunte de campo") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 8,
            isError = tooLong,
            supportingText = {
                if (tooLong) Text("Máximo $maxFieldNoteLength caracteres")
                else Text("Se guarda solo en este dispositivo.")
            },
        )
        Button(
            enabled = trimmed.isNotEmpty() && !tooLong && trimmed != note?.body,
            onClick = { model.saveNote(id, title, trimmed, onDone) },
        ) { Text("Guardar nota") }
        if (note != null) TextButton(onClick = { confirmDelete = true }) { Text("Borrar nota") }
    }

    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text("¿Borrar esta nota?") },
        confirmButton = {
            TextButton(onClick = {
                confirmDelete = false
                model.deleteNote(id, onDone)
            }) { Text("Borrar") }
        },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } },
    )
}
