package com.lusanstudios.survivalatlas.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.lusanstudios.survivalatlas.data.GearLists
import com.lusanstudios.survivalatlas.data.gearName
import com.lusanstudios.survivalatlas.data.maxGearNameLength

private enum class ListEdit { New, Duplicate, Rename }

@Composable
internal fun GearListsPage(state: GearLists, model: AtlasViewModel, openTemplates: (() -> Unit)? = null, openActive: () -> Unit) {
    var edit by rememberSaveable { mutableStateOf<ListEdit?>(null) }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    var draft by rememberSaveable { mutableStateOf("") }
    var deleting by rememberSaveable { mutableStateOf(false) }
    var requested by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(state.active.id, requested) {
        if (state.active.id == requested) {
            requested = null
            openActive()
        }
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FieldTitle("Mis listas de equipo", "equipment")
                Button(onClick = { selected = null; draft = ""; edit = ListEdit.New }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Nueva lista") }
                if (openTemplates != null) FieldQuickAction("equipment", "Plantillas de expedición", "Empieza con material sugerido", onClick = openTemplates)
            }
        }
        items(state.lists, key = { it.id }) { list ->
            Plate {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(list.name, style = MaterialTheme.typography.titleLarge)
                        if (list.id == state.active.id) Text("Lista activa", color = MaterialTheme.colorScheme.primary)
                    }
                    IconAction("settings", "Editar lista ${list.name}") {
                        selected = list.id
                        draft = list.name
                        edit = ListEdit.Rename
                    }
                }
                GearProgressPanel(list.items)
                Button(onClick = { requested = list.id; model.selectGearList(list.id) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).semantics { contentDescription = "Abrir ${list.name}" }) {
                    Text("Abrir lista")
                }
                TextButton(onClick = { selected = list.id; draft = ""; edit = ListEdit.Duplicate },
                    modifier = Modifier.semantics { contentDescription = "Duplicar ${list.name}" }) {
                    Text("Duplicar para otra salida")
                }
            }
        }
    }

    edit?.let { mode ->
        val title = when (mode) {
            ListEdit.New -> "Nueva lista"
            ListEdit.Duplicate -> "Duplicar lista"
            ListEdit.Rename -> "Renombrar lista"
        }
        AlertDialog(
            onDismissRequest = { edit = null },
            title = { Text(title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (mode == ListEdit.Duplicate) Text("La nueva lista conserva el material y empieza con todo pendiente.")
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        label = { Text("Nombre de la lista") },
                        singleLine = true,
                        isError = gearName(draft).length > maxGearNameLength,
                        supportingText = {
                            if (gearName(draft).length > maxGearNameLength) Text("Máximo $maxGearNameLength caracteres")
                        },
                    )
                    if (mode == ListEdit.Rename && state.lists.size > 1) TextButton(
                        onClick = { edit = null; deleting = true },
                    ) { Text("Borrar lista") }
                }
            },
            confirmButton = {
                TextButton(enabled = gearName(draft).length in 1..maxGearNameLength, onClick = {
                    when (mode) {
                        ListEdit.New -> model.createGearList(draft, null)
                        ListEdit.Duplicate -> selected?.let { model.createGearList(draft, it) }
                        ListEdit.Rename -> selected?.let { model.renameGearList(it, draft) }
                    }
                    edit = null
                }) { Text("Guardar lista") }
            },
            dismissButton = { TextButton(onClick = { edit = null }) { Text("Cancelar") } },
        )
    }

    if (deleting) AlertDialog(
        onDismissRequest = { deleting = false },
        title = { Text("¿Borrar esta lista?") },
        text = { Text(state.lists.firstOrNull { it.id == selected }?.name.orEmpty()) },
        confirmButton = {
            TextButton(onClick = {
                selected?.let(model::removeGearList)
                deleting = false
            }) { Text("Borrar") }
        },
        dismissButton = { TextButton(onClick = { deleting = false }) { Text("Cancelar") } },
    )
}
