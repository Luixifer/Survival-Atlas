package com.lusanstudios.survivalatlas.feature

import android.Manifest
import android.content.pm.PackageManager
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.lusanstudios.survivalatlas.core.Coordinates
import com.lusanstudios.survivalatlas.core.Position
import com.lusanstudios.survivalatlas.data.*
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
internal fun WaypointsPage(points: List<Waypoint>?, model: AtlasViewModel) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val source = remember(context) { Coordinates(context) }
    val scope = rememberCoroutineScope()
    var fix by remember { mutableStateOf<Position.Fixed?>(null) }
    var status by remember { mutableStateOf("") }
    var pending by remember { mutableStateOf(false) }
    var request by remember { mutableStateOf<Job?>(null) }
    var name by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableStateOf(waypointKinds.first()) }
    var manual by rememberSaveable { mutableStateOf(false) }
    var latitude by rememberSaveable { mutableStateOf("") }
    var longitude by rememberSaveable { mutableStateOf("") }
    var remove by rememberSaveable { mutableStateOf<String?>(null) }
    var targetId by rememberSaveable { mutableStateOf<String?>(null) }
    val target = points?.find { it.id == targetId }
    BackHandler(enabled = targetId != null) { targetId = null }
    val fine = Manifest.permission.ACCESS_FINE_LOCATION
    val coarse = Manifest.permission.ACCESS_COARSE_LOCATION
    fun locate() {
        request?.cancel()
        fix = null
        pending = true
        status = ""
        request = scope.launch {
            val result = source.read(true)
            pending = false
            if (result is Position.Fixed && result.precisePermission &&
                result.location.hasAccuracy() && result.location.accuracy.isFinite() &&
                result.location.accuracy in 0f..100f &&
                validPoint(result.location.latitude,result.location.longitude) &&
                SystemClock.elapsedRealtimeNanos() - result.location.elapsedRealtimeNanos in 0L..30_000_000_000L) {
                fix = result
                status = "Posición disponible. Precisión estimada: ±" + result.location.accuracy.toInt() + " m"
            } else status = "Sin posición reciente suficientemente precisa. Actualiza o introduce coordenadas manuales."
        }
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants[fine] == true) locate()
        else status = "Se necesita permiso de ubicación precisa para consultar el GPS. Puedes usar coordenadas manuales."
    }
    LaunchedEffect(owner) {
        owner.lifecycle.currentStateFlow.collect {
            if (!it.isAtLeast(Lifecycle.State.STARTED)) {
                request?.cancel(); pending = false; fix = null; status = ""
            }
        }
    }
    val fresh = fix?.location?.takeIf {
        SystemClock.elapsedRealtimeNanos() - it.elapsedRealtimeNanos in 0L..30_000_000_000L
    }
    // El rumbo se calcula solo con una lectura reciente; nunca es una ruta navegable.
    LaunchedEffect(fix) {
        if (fix != null) {
            val age = SystemClock.elapsedRealtimeNanos() - (fix?.location?.elapsedRealtimeNanos ?: 0L)
            kotlinx.coroutines.delay(((30_000_000_000L - age) / 1_000_000L).coerceIn(0L,30_000L))
            fix = null
            status = "Lectura caducada. Actualiza la posición."
        }
    }
    fun currentFresh() = fix?.location?.takeIf {
        SystemClock.elapsedRealtimeNanos() - it.elapsedRealtimeNanos in 0L..30_000_000_000L
    }
    key(target?.id) { Page {
        FieldTitle(if (target != null) "Regreso al punto" else "Puntos de referencia", "pin")
        if (target != null) OutlinedButton(onClick = { targetId = null }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Volver a mis puntos") }
        Text("Guarda lugares y puntos del recorrido voluntariamente en este dispositivo. Sin seguimiento automático ni conexión obligatoria.")
        Plate {
            FieldSection("Tu posición")
            Button(onClick = {
                if (context.checkSelfPermission(fine) == PackageManager.PERMISSION_GRANTED) locate()
                else permission.launch(arrayOf(fine,coarse))
            }, enabled = !pending, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text(if (pending) "Buscando GPS…" else "Consultar posición GPS")
            }
            if (pending) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                OutlinedButton(onClick = { request?.cancel(); pending = false; status = "Consulta cancelada" }) { Text("Cancelar") }
            }
            if (status.isNotBlank()) Text(status)
            fresh?.let { Text(String.format(Locale.US,"%.5f, %.5f",it.latitude,it.longitude)) }
        }
        if (target != null) ReturnBearingCard(target, fresh)
        else if (points == null) LinearProgressIndicator(Modifier.fillMaxWidth())
        else {
            ReturnTrailCard(model, fresh)
            Plate {
                FieldSection("Guardar punto")
                OutlinedTextField(name,{name=it.take(80)},label={Text("Nombre del lugar")},singleLine=true,modifier=Modifier.fillMaxWidth())
                waypointKinds.forEach { option ->
                    if (kind == option) Button(onClick={},modifier=Modifier.fillMaxWidth()) { Text(option + " · Seleccionado") }
                    else OutlinedButton(onClick={kind=option},modifier=Modifier.fillMaxWidth()) { Text(option) }
                }
                OutlinedButton(onClick={manual=!manual},modifier=Modifier.fillMaxWidth()) { Text(if(manual) "Usar GPS" else "Introducir coordenadas") }
                if (manual) {
                    OutlinedTextField(latitude,{latitude=it.take(24)},label={Text("Latitud")},singleLine=true,modifier=Modifier.fillMaxWidth())
                    OutlinedTextField(longitude,{longitude=it.take(24)},label={Text("Longitud")},singleLine=true,modifier=Modifier.fillMaxWidth())
                }
                val lat = latitude.trim().replace(',','.').toDoubleOrNull()
                val lon = longitude.trim().replace(',','.').toDoubleOrNull()
                val validManual = lat != null && lon != null && validPoint(lat,lon)
                Button(enabled = points.size < maxWaypoints && name.isNotBlank() && (if(manual) validManual else fresh != null),
                    onClick = {
                        if (manual && lat != null && lon != null && validPoint(lat,lon)) {
                            model.saveWaypoint(name,kind,lat,lon,null) { name=""; latitude=""; longitude="" }
                        } else if (!manual) currentFresh()?.let {
                            model.saveWaypoint(name,kind,it.latitude,it.longitude,it.accuracy.toDouble()) { name="" }
                        }
                    },modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)) { Text("Guardar punto") }
                Text("${points.size} de $maxWaypoints puntos")
            }
            FieldSection("Lugares guardados")
            Text("Distancia en línea recta y rumbo respecto al norte verdadero. No indican un camino seguro. Usa mapa, terreno y referencias independientes.")
            if (points.isEmpty()) Text("Todavía no tienes lugares guardados.")
            points.forEach { point ->
                Plate {
                    Text(point.name,style=MaterialTheme.typography.titleLarge)
                    Text(point.kind)
                    Text(String.format(Locale.US,"%.5f, %.5f",point.latitude,point.longitude))
                    Text(point.accuracy?.let { "Precisión estimada al guardar: ±${it.toInt()} m" } ?: "Coordenadas manuales · precisión desconocida")
                    fresh?.let {
                        val direction = waypointDirection(it.latitude,it.longitude,point.latitude,point.longitude)
                        val estimate = returnEstimate(direction, it.accuracy.toDouble(), point.accuracy)
                        Text(if(direction.meters < 1000) String.format(Locale.getDefault(),"Distancia aproximada: %.0f m",direction.meters)
                        else String.format(Locale.getDefault(),"Distancia aproximada: %.2f km",direction.meters/1000))
                        if (estimate.bearing != null)
                            Text("Rumbo verdadero aproximado: " + bearingDisplayDegrees(estimate.bearing) + "°")
                        else Text("Rumbo no fiable cerca del punto o por la geometría.")
                    } ?: Text("Consulta tu posición para calcular distancia y rumbo.")
                    Button(onClick = { targetId = point.id }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Orientarme hacia este punto") }
                    TextButton(onClick={remove=point.id}) { Text("Eliminar punto") }
                }
            }
        }
    } }
    remove?.let { id ->
        AlertDialog(onDismissRequest={remove=null},title={Text("¿Eliminar punto?")},
            text={Text("Se borrará este lugar del dispositivo.")},
            confirmButton={TextButton(onClick={model.deleteWaypoint(id){remove=null}}){Text("Eliminar")}},
            dismissButton={TextButton(onClick={remove=null}){Text("Cancelar")}})
    }
}
