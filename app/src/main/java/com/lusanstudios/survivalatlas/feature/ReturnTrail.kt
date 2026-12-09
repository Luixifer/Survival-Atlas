package com.lusanstudios.survivalatlas.feature

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.lusanstudios.survivalatlas.core.TrailRecorder
import android.os.Build
import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lusanstudios.survivalatlas.data.*
import java.util.Locale

@Composable
internal fun ReturnTrailCard(model: AtlasViewModel, position: Location?) {
    val trail by model.trail.collectAsState()
    var selected by remember { mutableStateOf<Int?>(null) }
    var confirmClear by remember { mutableStateOf(false) }
    val points = trail
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val recordingState by TrailRecorder.state.collectAsState()
    val recording = recordingState.active
    val unfinishedSession by model.unfinishedTrailSession.collectAsState()
    var permissionMessage by remember { mutableStateOf("") }
    var economy by rememberSaveable { mutableStateOf(false) }
    val fine = Manifest.permission.ACCESS_FINE_LOCATION
    val coarse = Manifest.permission.ACCESS_COARSE_LOCATION
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        if (context.checkSelfPermission(fine) == PackageManager.PERMISSION_GRANTED &&
            TrailRecorder.notificationsAllowed(context) &&
            owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            permissionMessage = ""
            TrailRecorder.start(context,economy)
        } else permissionMessage = "Se requieren ubicación precisa y notificaciones. Si ya las concediste, pulsa iniciar de nuevo."
    }
    fun startRecording() {
        if (!owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) return
        selected = null
        permissionMessage = ""
        val missing = mutableListOf<String>()
        if (context.checkSelfPermission(fine) != PackageManager.PERMISSION_GRANTED) {
            missing.add(fine); missing.add(coarse)
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            missing.add(Manifest.permission.POST_NOTIFICATIONS)
        if (missing.isNotEmpty()) permission.launch(missing.toTypedArray())
        else TrailRecorder.start(context,economy)
    }
    Plate {
        FieldTitle("Ruta de regreso", "route")
        Text("Registro local · sin conexión")
        Text("Guarda puntos manualmente o inicia un registro con notificación. Puede continuar al bloquear la pantalla o cambiar de app. Detén el registro al finalizar.")
        if (points == null) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        } else {
            val distance = remember(points) { trailSegmentMeters(points) }
            NavigationPanel(if (recording) "Registro GPS activo" else "Recorrido local", "route", recording) {
                Text("${points.size} de $maxTrailPoints puntos", style = MaterialTheme.typography.titleLarge)
                Text(String.format(Locale.getDefault(), "%.0f m entre puntos registrados", distance),
                    style = MaterialTheme.typography.bodyMedium)
            }
            val remainingPoints = maxTrailPoints - points.size
            if (remainingPoints in 1..trailCapacityWarningPoints) {
                Text("Quedan $remainingPoints puntos disponibles. Prepara el cierre y guardado de la expedición antes de alcanzar el límite.", color = MaterialTheme.colorScheme.error)
            }
            Text("La suma de tramos rectos no equivale a la distancia real caminada.")
            if (!recording && unfinishedSession) {
                Text(
                    "El registro anterior no tiene un cierre confirmado. Hay ${points.size} puntos disponibles; pueden faltar tramos. Comprueba tu ubicación antes de continuar.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (recording) {
                Button(onClick = { TrailRecorder.stop(context) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Detener registro automático") }
            } else {
                Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Modo ahorro GPS", style = MaterialTheme.typography.titleSmall)
                        Text("Menos consultas; pueden perderse más curvas y cambios de dirección.", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(checked = economy, onCheckedChange = { economy = it })
                }
                OutlinedButton(onClick = { startRecording() }, enabled = points.size < maxTrailPoints, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Iniciar registro automático") }
            }
            if (permissionMessage.isNotBlank()) Text(permissionMessage)
            if (recordingState.message.isNotBlank()) Text(recordingState.message)
            val effectiveEconomy = if (recording) recordingState.economy else economy
            val intervalSeconds = automaticTrailIntervalMillis(effectiveEconomy) / 1000
            Text("${if (effectiveEconomy) "Ahorro" else "Estándar"} · pausa de $intervalSeconds s entre consultas, más el tiempo de obtención del GPS.")
            Text("Android puede suspender el registro. Si se interrumpe, los puntos guardados se conservan; no se reanuda automáticamente y pueden faltar tramos.")
            val candidate = position?.takeIf {
                it.hasAccuracy() && SystemClock.elapsedRealtimeNanos() - it.elapsedRealtimeNanos in 0L..30_000_000_000L
            }?.let { TrailPoint(it.latitude,it.longitude,it.accuracy.toDouble(),it.time) }
            Button(onClick = {
                val fix = position
                if (fix != null && fix.hasAccuracy() &&
                    SystemClock.elapsedRealtimeNanos() - fix.elapsedRealtimeNanos in 0L..30_000_000_000L) {
                    val point = TrailPoint(fix.latitude,fix.longitude,fix.accuracy.toDouble(),fix.time)
                    if (canAppendTrail(points,point)) model.appendTrail(point)
                }
            }, enabled = !recording && candidate != null && canAppendTrail(points,candidate),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text(if (points.isEmpty()) "Guardar inicio" else "Añadir punto del recorrido")
            }
            Text(if (points.size >= maxTrailPoints) "Límite alcanzado. Conserva los puntos existentes."
                else "Consulta el GPS antes de guardar. Se requiere precisión estimada de 30 m o mejor y separación superior a la incertidumbre de ambos puntos.")
            if (points.isNotEmpty()) {
                TrailSketch(points, selected, if (recording) null else { index -> selected = index })
            }
            if (points.isNotEmpty() && !recording) {
                HorizontalDivider()
                FieldSection("Regreso por puntos")
                Text("Orden inverso. Selecciona manualmente un punto; no hay detección automática de llegada.")
                val index = selected?.takeIf { it in points.indices }
                if (index == null) {
                    Button(onClick = { selected = points.lastIndex }, modifier = Modifier.fillMaxWidth()) { Text("Iniciar regreso desde el último punto") }
                } else {
                    val p = points[index]
                    Text("Punto ${index + 1} de ${points.size}" + if (index == 0) " · Inicio" else "")
                    Text(String.format(Locale.US,"%.5f, %.5f",p.latitude,p.longitude))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick={selected=index-1},enabled=index>0,modifier=Modifier.weight(1f)) { Text("Anterior") }
                        OutlinedButton(onClick={selected=index+1},enabled=index<points.lastIndex,modifier=Modifier.weight(1f)) { Text("Siguiente") }
                    }
                    val current = position?.takeIf {
                        it.hasAccuracy() && validPoint(it.latitude,it.longitude) &&
                            SystemClock.elapsedRealtimeNanos() - it.elapsedRealtimeNanos in 0L..30_000_000_000L
                    }
                    TrailAssist(points,index,current,onPrevious={ selected=index-1 })
                }
                TextButton(onClick = { confirmClear = true }) { Text("Borrar recorrido") }
            }
            if (!recording) ExpeditionHistory(model, points, onActiveChanged={selected=null;confirmClear=false})
            Text("Los puntos no demuestran que un tramo sea transitable. Verifica el terreno, mapa y referencias; no sigas una flecha hacia un peligro.")
        }
    }
    if (confirmClear && !recording) AlertDialog(
        onDismissRequest={confirmClear=false},title={Text("¿Borrar recorrido?")},
        text={Text("Se eliminarán todos los puntos de esta ruta del dispositivo.")},
        confirmButton={TextButton(onClick={model.clearTrail();selected=null;confirmClear=false}){Text("Borrar")}},
        dismissButton={TextButton(onClick={confirmClear=false}){Text("Cancelar")}})
}

