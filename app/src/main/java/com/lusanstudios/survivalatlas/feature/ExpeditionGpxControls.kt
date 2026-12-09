package com.lusanstudios.survivalatlas.feature

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.lusanstudios.survivalatlas.data.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun ExpeditionGpxControls(model: AtlasViewModel, entries: List<SavedExpedition>) {
    val context=LocalContext.current
    val scope=rememberCoroutineScope()
    var selected by remember { mutableStateOf<SavedExpedition?>(null) }
    var chooseExport by remember { mutableStateOf(false) }
    var pendingImport by remember { mutableStateOf<ImportedGpx?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val export=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/gpx+xml")) { uri ->
        val item=selected
        selected=null
        if(uri!=null && item!=null) {
            busy=true
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val xml=exportExpeditionGpx(item)
                        checkNotNull(context.contentResolver.openOutputStream(uri,"wt")).use { out ->
                            out.write(xml.toByteArray(Charsets.UTF_8))
                        }
                    }
                    message="Archivo GPX guardado. Contiene coordenadas y fechas; compártelo solo si lo deseas."
                } catch(cancelled:CancellationException){throw cancelled}
                catch(_:Exception){message="No se pudo completar la exportación. Comprueba el archivo de destino."}
                finally { busy=false }
            }
        } else if(uri!=null) message="Selección perdida. Vuelve a exportar; comprueba el archivo creado."
    }
    val importer=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if(uri!=null) {
            busy=true
            scope.launch {
                try {
                    pendingImport=withContext(Dispatchers.IO) {
                        checkNotNull(context.contentResolver.openInputStream(uri)).use(::importExpeditionGpx)
                    }
                } catch(cancelled:CancellationException){throw cancelled}
                catch(_:Exception){message="Archivo no admitido o dañado. Esta versión restaura GPX de una sola pista y segmento con fecha y precisión Atlas."}
                finally { busy=false }
            }
        }
    }
    FieldSection("Archivos GPX")
    Text("Exporta para usar en otras aplicaciones compatibles. La importación inicial admite copias GPX con metadatos de precisión Atlas; no inventa la precisión ausente.")
    Text("Los archivos contienen ubicaciones y horas. El proveedor de archivos que elijas puede almacenarlos fuera del dispositivo.")
    OutlinedButton(onClick={chooseExport=true;message=""},enabled=!busy && entries.isNotEmpty(),
        modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("Exportar expedición GPX")}
    OutlinedButton(onClick={message="";importer.launch(arrayOf("*/*"))},enabled=!busy && entries.size<maxSavedExpeditions,
        modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("Importar copia GPX")}
    if(busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    if(message.isNotBlank()) Text(message)
    if(chooseExport) AlertDialog(
        onDismissRequest={chooseExport=false},title={Text("Elegir expedición")},
        text={Column(Modifier.heightIn(max=300.dp).verticalScroll(rememberScrollState())){
            entries.forEach { e -> TextButton(onClick={
                selected=e;chooseExport=false
                export.launch("survival-atlas-${e.savedAt}.gpx")
            },modifier=Modifier.fillMaxWidth()){Text(e.name)} }
        }},
        confirmButton={TextButton(onClick={chooseExport=false}){Text("Cancelar")}})
    pendingImport?.let { imported ->
        AlertDialog(onDismissRequest={pendingImport=null},title={Text("¿Importar expedición?")},
            text={Text("${imported.name} · ${imported.points.size} puntos. Se guardará una nueva copia en el historial sin modificar la ruta activa. Los datos del archivo no están verificados.")},
            confirmButton={TextButton(enabled=entries.size<maxSavedExpeditions,onClick={
                model.importExpedition(imported){pendingImport=null;message="Expedición importada en el historial."}
            }){Text("Importar")}},
            dismissButton={TextButton(onClick={pendingImport=null}){Text("Cancelar")}})
    }
}
