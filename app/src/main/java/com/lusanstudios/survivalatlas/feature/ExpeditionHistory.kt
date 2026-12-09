package com.lusanstudios.survivalatlas.feature

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lusanstudios.survivalatlas.data.*
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun ExpeditionHistory(model: AtlasViewModel, active: List<TrailPoint>, onActiveChanged: () -> Unit) {
    val history by model.expeditions.collectAsState()
    var expanded by remember { mutableStateOf(false) }
    var previewId by remember { mutableStateOf<String?>(null) }
    var archive by remember { mutableStateOf(false) }
    var renameId by remember { mutableStateOf<String?>(null) }
    var deleteId by remember { mutableStateOf<String?>(null) }
    var restoreId by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf("") }
    val entries = history
    HorizontalDivider()
    FieldSection("Historial de expediciones")
    Text("Recorridos privados en este dispositivo. No se sincronizan con Internet.")
    if (entries == null) {
        Text("Historial aún no disponible.")
        return
    }
    Text("${entries.size} de $maxSavedExpeditions expediciones guardadas")
    Button(onClick={name="";archive=true},enabled=active.isNotEmpty() && entries.size<maxSavedExpeditions,
        modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)) { Text("Archivar recorrido y preparar otro") }
    if(entries.size>=maxSavedExpeditions) Text("Historial lleno. No se sobrescriben expediciones.")
    OutlinedButton(onClick={expanded=!expanded;previewId=null},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)) {
        Text(if(expanded) "Ocultar expediciones" else "Ver expediciones guardadas")
    }
    ExpeditionGpxControls(model,entries)
    if(expanded) {
        if(entries.isEmpty()) Text("Todavía no hay expediciones archivadas.")
        entries.forEach { e ->
            HorizontalDivider()
            Text(e.name,style=MaterialTheme.typography.titleLarge)
            if(e.imported) Text("GPX importado · datos no verificados · solo consulta")
            Text(DateFormat.getDateTimeInstance(DateFormat.MEDIUM,DateFormat.SHORT).format(Date(e.savedAt)))
            Text(String.format(Locale.getDefault(),"%d puntos · %.0f m entre muestras",e.points.size,trailSegmentMeters(e.points)))
            Text("Entre primera y última muestra: ${(e.points.last().recordedAt-e.points.first().recordedAt).coerceAtLeast(0L)/60_000L} min aprox.")
            OutlinedButton(onClick={previewId=if(previewId==e.id)null else e.id},modifier=Modifier.fillMaxWidth()) {
                Text(if(previewId==e.id) "Cerrar croquis" else "Ver croquis")
            }
            if(previewId==e.id) key(e.id) { TrailSketch(e.points,null,null) }
            Button(onClick={restoreId=e.id},enabled=active.isEmpty() && !e.imported,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){
                Text("Recuperar copia como recorrido activo")
            }
            if(e.imported) Text("Las rutas importadas no se activan como recorridos de regreso en esta versión.")
            else if(active.isNotEmpty()) Text("Archiva o borra el recorrido activo antes de recuperar otro.")
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                TextButton(onClick={renameId=e.id;name=e.name}){Text("Renombrar")}
                TextButton(onClick={deleteId=e.id}){Text("Eliminar")}
            }
        }
    }
    if(archive || renameId!=null) AlertDialog(
        onDismissRequest={archive=false;renameId=null},
        title={Text(if(archive) "Guardar expedición" else "Renombrar expedición")},
        text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
            if(archive) Text("Se guardará una copia completa y se vaciará el recorrido activo en la misma operación.")
            OutlinedTextField(name,{name=it.take(80)},label={Text("Nombre de la expedición")},singleLine=true)
        }},
        confirmButton={TextButton(enabled=validExpeditionName(name),onClick={
            if(archive) model.archiveExpedition(name){onActiveChanged();archive=false;expanded=true}
            else renameId?.let{id->model.renameExpedition(id,name){renameId=null}}
        }){Text("Guardar")}},
        dismissButton={TextButton(onClick={archive=false;renameId=null}){Text("Cancelar")}})
    deleteId?.let{id->
        AlertDialog(onDismissRequest={deleteId=null},title={Text("¿Eliminar expedición?")},
            text={Text("Se borrará únicamente la copia archivada. Esta acción no se puede deshacer.")},
            confirmButton={TextButton(onClick={model.deleteExpedition(id){deleteId=null;if(previewId==id)previewId=null}}){Text("Eliminar")}},
            dismissButton={TextButton(onClick={deleteId=null}){Text("Cancelar")}})
    }
    restoreId?.let{id->
        AlertDialog(onDismissRequest={restoreId=null},title={Text("¿Recuperar recorrido?")},
            text={Text("Se copiarán los puntos al recorrido activo vacío. El original permanecerá en el historial. No inicia el GPS.")},
            confirmButton={TextButton(enabled=active.isEmpty(),onClick={model.restoreExpedition(id){restoreId=null;onActiveChanged()}}){Text("Recuperar")}},
            dismissButton={TextButton(onClick={restoreId=null}){Text("Cancelar")}})
    }
}
