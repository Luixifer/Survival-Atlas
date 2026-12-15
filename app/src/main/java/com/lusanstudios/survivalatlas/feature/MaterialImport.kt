package com.lusanstudios.survivalatlas.feature

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.lusanstudios.survivalatlas.data.GearList
import com.lusanstudios.survivalatlas.data.missingGearNames

@Composable
internal fun MaterialImport(
    materials: List<String>,
    list: GearList,
    demo: Boolean,
    add: (String, List<String>) -> Unit,
    readerStyle: Boolean = false,
) {
    val missing = missingGearNames(list.items, materials)
    var confirm by rememberSaveable(list.id) { mutableStateOf(false) }
    if (readerStyle) ReaderBodyText("Lista activa: ${list.name}") else Text("Lista activa: ${list.name}")
    if (missing.isEmpty()) {
        if (readerStyle) ReaderBodyText("No hay material nuevo que añadir a esta lista.", quiet = true)
        else Text("No hay material nuevo que añadir a esta lista.")
    } else if (readerStyle) {
        ReaderAction("Añadir material a mi lista (${missing.size})", "reader-pack",
            androidx.compose.ui.Modifier) { confirm = true }
    } else {
        OutlinedButton(onClick = { confirm = true }) {
            Text("Añadir material a mi lista (${missing.size})")
        }
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("Añadir material a ${list.name}") },
        text = {
            Text(
                "Se añadirán ${missing.size} elementos nuevos sin marcar. " +
                    "Se conservará lo que ya tienes preparado. " +
                    (if (demo) "Esta ficha es una demo sin revisar; los elementos son solo ejemplos."
                    else "Comprueba que el material sea adecuado para tu salida.")
            )
        },
        confirmButton = {
            TextButton(enabled = missing.isNotEmpty(), onClick = {
                confirm = false
                add(list.id, missing)
            }) { Text("Añadir") }
        },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } },
    )
}
