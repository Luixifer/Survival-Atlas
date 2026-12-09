package com.lusanstudios.survivalatlas.feature

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.lusanstudios.survivalatlas.core.Coordinates
import com.lusanstudios.survivalatlas.core.Position
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
    val source = remember(context) { Coordinates(context) }
    var recording by remember { mutableStateOf(false) }
    var recordingStatus by remember { mutableStateOf("") }
    val fine = Manifest.permission.ACCESS_FINE_LOCATION
    val coarse = Manifest.permission.ACCESS_COARSE_LOCATION
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants[fine] == true && owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            recording = true
        } else recordingStatus = "Registro detenido. Se necesita ubicación precisa; pulsa iniciar cuando esté disponible."
    }
    LaunchedEffect(recording,owner,source) {
        if (!recording) return@LaunchedEffect
        owner.lifecycle.currentStateFlow.collectLatest { state ->
            if (!state.isAtLeast(Lifecycle.State.RESUMED)) {
                recording = false
                recordingStatus = "Registro detenido al dejar la pantalla activa. Los puntos guardados se conservan."
                return@collectLatest
            }
            while (recording) {
                if (context.checkSelfPermission(fine) != PackageManager.PERMISSION_GRANTED) {
                    recordingStatus = "Registro detenido: permiso de ubicación precisa no disponible."
                    recording = false
                    break
                }
                val savedPoints = model.trail.value
                if (savedPoints == null || savedPoints.size >= maxTrailPoints) {
                    recordingStatus = "Registro detenido: recorrido no disponible o límite alcanzado."
                    recording = false
                    break
                }
                recordingStatus = "Buscando una posición GPS reciente…"
                val result = source.read(true)
                if (result is Position.Disabled || result is Position.Missing || result is Position.Denied || result is Position.Error) {
                    recordingStatus = "Registro detenido: GPS o permiso no disponible. Revisa los ajustes."
                    recording = false
                    break
                }
                val sample = (result as? Position.Fixed)?.takeIf { it.precisePermission }?.location?.toTrailSample()
                if (sample != null) {
                    try {
                        recordingStatus = if (model.recordTrailSample(sample)) "Punto guardado en el dispositivo."
                            else "Punto omitido: precisión, separación, antigüedad o límite."
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        recordingStatus = "Registro detenido: no se pudo guardar el punto."
                        recording = false
                        break
                    }
                } else recordingStatus = "Sin posición GPS reciente y válida; se reintentará."
                delay(trailSampleIntervalMillis)
            }
        }
    }
    Plate {
        FieldSection("Ruta de regreso")
        Text("Registro local · sin conexión")
        Text("Guarda puntos manualmente o de forma automática mientras esta pantalla esté activa. Al salir, bloquear o cambiar de app, el registro se detiene.")
        if (points == null) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        } else {
            Text("${points.size} de $maxTrailPoints puntos", style = MaterialTheme.typography.headlineSmall)
            Text(String.format(Locale.getDefault(), "%.0f m entre puntos registrados", trailSegmentMeters(points)))
            Text("La suma de tramos rectos no equivale a la distancia real caminada.")
            if (recording) {
                Button(onClick = { recording = false; recordingStatus = "Registro detenido. Puntos guardados."; }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Detener registro automático") }
            } else {
                OutlinedButton(onClick = {
                    selected = null
                    if (context.checkSelfPermission(fine) == PackageManager.PERMISSION_GRANTED) recording = true
                    else permission.launch(arrayOf(fine,coarse))
                }, enabled = points.size < maxTrailPoints, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Iniciar registro automático") }
            }
            if (recordingStatus.isNotBlank()) Text(recordingStatus)
            Text("Una consulta cada 15 s como mínimo, más el tiempo de obtención de GPS. Pueden faltar tramos; no es seguimiento continuo.")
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
                    Button(onClick = { selected = points.lastIndex }, modifier = Modifier.fillMaxWidth()) { Text("Ver último punto") }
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
                    ReturnBearingCard(Waypoint("trail-$index","Punto ${index+1}","Referencia",p.latitude,p.longitude,p.accuracy,p.recordedAt),current)
                }
                TextButton(onClick = { confirmClear = true }) { Text("Borrar recorrido") }
            }
            Text("Los puntos no demuestran que un tramo sea transitable. Verifica el terreno, mapa y referencias; no sigas una flecha hacia un peligro.")
        }
    }
    if (confirmClear && !recording) AlertDialog(
        onDismissRequest={confirmClear=false},title={Text("¿Borrar recorrido?")},
        text={Text("Se eliminarán todos los puntos de esta ruta del dispositivo.")},
        confirmButton={TextButton(onClick={model.clearTrail();selected=null;confirmClear=false}){Text("Borrar")}},
        dismissButton={TextButton(onClick={confirmClear=false}){Text("Cancelar")}})
}

private fun Location.toTrailSample(): TrailPoint? {
    if (!hasAccuracy() || !trailSampleFresh(SystemClock.elapsedRealtimeNanos() - elapsedRealtimeNanos)) return null
    return TrailPoint(latitude,longitude,accuracy.toDouble(),time).takeIf(::validTrailPoint)
}
