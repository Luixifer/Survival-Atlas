package com.lusanstudios.survivalatlas.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.lusanstudios.survivalatlas.core.FieldIcon
import com.lusanstudios.survivalatlas.data.GearItem
import com.lusanstudios.survivalatlas.data.GearList
import com.lusanstudios.survivalatlas.data.gearName
import com.lusanstudios.survivalatlas.data.maxGearNameLength

internal fun gearProgress(gear: List<GearItem>): String =
    if (gear.isEmpty()) "Añade lo que necesitas para tu salida"
    else "${gear.count(GearItem::packed)} de ${gear.size} preparados"

@Composable
internal fun GearProgressPanel(gear: List<GearItem>) {
    val packed = gear.count(GearItem::packed)
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(gearProgress(gear), style = MaterialTheme.typography.titleLarge)
        if (gear.isNotEmpty()) {
            val fraction = packed.toFloat() / gear.size
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("${(packed * 100L / gear.size).toInt()} %", Modifier.weight(1f),
                    style = com.lusanstudios.survivalatlas.core.InstrumentText, color = colors.primary)
                Text("${gear.size - packed} pendientes", style = MaterialTheme.typography.bodyMedium)
            }
            LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth())
            if (packed == gear.size) Text("Has marcado todos los elementos. Revisa las condiciones reales antes de salir.",
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
internal fun GearShortcut(list: GearList, open: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(onClick = open, modifier = Modifier.fillMaxWidth(), shape = FieldShape,
        color = colors.primaryContainer, contentColor = colors.onPrimaryContainer) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FieldIcon("equipment", colors.onPrimaryContainer)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Preparar mi equipo", style = MaterialTheme.typography.titleMedium)
                Text("${list.name} · ${gearProgress(list.items)}")
            }
            FieldIcon("next", colors.onPrimaryContainer)
        }
    }
}

@Composable
internal fun GearPage(list: GearList, model: AtlasViewModel, openLists: () -> Unit) {
    val gear = list.items
    var pendingOnly by rememberSaveable { mutableStateOf(false) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var draft by rememberSaveable { mutableStateOf("") }
    var removeId by rememberSaveable { mutableStateOf<String?>(null) }
    var reset by rememberSaveable { mutableStateOf(false) }
    val pending = gear.filterNot(GearItem::packed)
    val rows = if (pendingOnly) pending else gear

    LazyColumn(Modifier.fillMaxSize().testTag("gear-list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FieldTitle("Lista de equipo", "equipment")
                Text(list.name, modifier = Modifier.testTag("gear-active-title"),
                    style = MaterialTheme.typography.titleLarge)
                val addMaterial = {
                    selectedId = null
                    draft = ""
                    editing = true
                }
                if (LocalDensity.current.fontScale > 1.35f) {
                    Button(onClick = addMaterial, modifier = Modifier.fillMaxWidth()) { Text("Añadir material") }
                    TextButton(onClick = openLists, modifier = Modifier.fillMaxWidth()) { Text("Mis listas") }
                } else {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = addMaterial, modifier = Modifier.weight(1f)) { Text("Añadir material") }
                        TextButton(onClick = openLists) { Text("Mis listas") }
                    }
                }
                Plate {
                    Text("Preparación de la salida", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    GearProgressPanel(gear)
                    if (pending.size < gear.size) TextButton(onClick = { reset = true }) { Text("Desmarcar todo") }
                }
                if (gear.isNotEmpty()) FilterChip(
                    selected = pendingOnly,
                    onClick = { pendingOnly = !pendingOnly },
                    label = { Text("Solo pendientes (${pending.size})") },
                )
            }
        }
        if (gear.isEmpty()) item {
            Plate {
                Text("Tu lista está vacía", style = MaterialTheme.typography.titleMedium)
                Text("Añade material para esta salida. Tu lista queda guardada en el dispositivo y puedes editarla sin conexión.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (gear.isNotEmpty() && rows.isEmpty()) item {
            Plate { Text("Todo preparado. Desactiva el filtro para ver tu lista.") }
        }
        items(rows, key = GearItem::id) { item ->
            Surface(Modifier.fillMaxWidth(), shape = FieldShape,
                color = if (item.packed) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerHigh,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.weight(1f).heightIn(min = 52.dp)
                        .toggleable(item.packed, role = Role.Checkbox,
                            onValueChange = { model.checkGear(list.id, item.id, it) })
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Checkbox(checked = item.packed, onCheckedChange = null)
                        Text(item.name, style = MaterialTheme.typography.bodyLarge,
                            color = if (item.packed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                    }
                    IconAction("settings", "Editar ${item.name}") {
                        selectedId = item.id
                        draft = item.name
                        editing = true
                    }
                }
            }
        }
    }

    if (editing) {
        val valid = gearName(draft).length in 1..maxGearNameLength
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text(if (selectedId == null) "Añadir material" else "Editar material") },
            text = {
                Column {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        label = { Text("Nombre del material") },
                        singleLine = true,
                        isError = gearName(draft).length > maxGearNameLength,
                        supportingText = {
                            if (gearName(draft).length > maxGearNameLength) Text("Máximo $maxGearNameLength caracteres")
                        },
                    )
                    selectedId?.let { id ->
                        TextButton(onClick = { editing = false; removeId = id }) { Text("Quitar de la lista") }
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = valid, onClick = {
                    model.saveGear(list.id, selectedId, draft)
                    editing = false
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { editing = false }) { Text("Cancelar") } },
        )
    }

    removeId?.let { id ->
        AlertDialog(
            onDismissRequest = { removeId = null },
            title = { Text("¿Quitar este material?") },
            text = { Text(gear.firstOrNull { it.id == id }?.name.orEmpty()) },
            confirmButton = {
                TextButton(onClick = { model.removeGear(list.id, id); removeId = null }) { Text("Quitar") }
            },
            dismissButton = { TextButton(onClick = { removeId = null }) { Text("Cancelar") } },
        )
    }

    if (reset) AlertDialog(
        onDismissRequest = { reset = false },
        title = { Text("¿Desmarcar todo?") },
        text = { Text("Podrás usar la misma lista para preparar la próxima salida.") },
        confirmButton = {
            TextButton(onClick = { model.resetGearProgress(list.id); reset = false }) { Text("Desmarcar") }
        },
        dismissButton = { TextButton(onClick = { reset = false }) { Text("Cancelar") } },
    )
}
