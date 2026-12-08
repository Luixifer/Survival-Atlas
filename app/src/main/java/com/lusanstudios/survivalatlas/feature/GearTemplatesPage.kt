package com.lusanstudios.survivalatlas.feature

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.lusanstudios.survivalatlas.core.FieldIcon
import com.lusanstudios.survivalatlas.data.gearName
import com.lusanstudios.survivalatlas.data.gearTemplates
import com.lusanstudios.survivalatlas.data.maxGearNameLength

@Composable
internal fun GearTemplatesPage(model: AtlasViewModel, onCreated: () -> Unit) {
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    var name by rememberSaveable { mutableStateOf("") }
    val template = gearTemplates.firstOrNull { it.id == selected }
    val largeText = LocalDensity.current.fontScale > 1.35f
    LazyColumn(
        Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!largeText) Cover(categoryArt("equipment"), Modifier.fillMaxWidth().height(132.dp))
                Heading("Plantillas de expedición")
                Text("Empieza con una lista y adáptala a tus necesidades.")
                Text("Ejemplos de desarrollo no revisados. No son listas completas ni garantizan que estés preparado.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (template == null) {
            items(gearTemplates, key = { it.id }) { entry ->
                Card(onClick = { selected = entry.id; name = entry.title }, modifier = Modifier.fillMaxWidth(), shape = FieldShape) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (!largeText) Cover(categoryArt(entry.category), Modifier.fillMaxWidth().height(110.dp))
                        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            if (largeText) FieldIcon(entry.category)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(entry.title, style = MaterialTheme.typography.titleLarge)
                                Text(entry.description)
                                Text("${entry.materials.size} elementos · Ver plantilla",
                                    style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                            FieldIcon("next")
                        }
                    }
                }
            }
        } else {
            item {
                Plate {
                    Text(template.title, style = MaterialTheme.typography.headlineSmall)
                    Text(template.description)
                    OutlinedTextField(value = name, onValueChange = { name = it }, singleLine = true,
                        modifier = Modifier.fillMaxWidth(), label = { Text("Nombre de la nueva lista") },
                        isError = gearName(name).length > maxGearNameLength)
                    Text("Se creará una lista independiente con todos los elementos pendientes.")
                    Button(onClick = {
                        val id = template.id
                        val title = gearName(name)
                        selected = null
                        model.createGearFromTemplate(id, title, onCreated)
                    }, enabled = gearName(name).length in 1..maxGearNameLength,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text("Crear lista desde plantilla")
                    }
                    TextButton(onClick = { selected = null }) { Text("Elegir otra plantilla") }
                }
            }
            item { FieldSection("Vista previa del material") }
            items(template.materials) { material ->
                Plate {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FieldIcon("list")
                        Text(material)
                    }
                }
            }
            item { Text("Revisa el material y las condiciones reales de tu salida. Podrás añadir, editar y quitar elementos después de crear la lista.") }
        }
    }
}
