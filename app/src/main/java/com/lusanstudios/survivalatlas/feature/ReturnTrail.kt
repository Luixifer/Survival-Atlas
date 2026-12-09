package com.lusanstudios.survivalatlas.feature

import android.location.Location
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
    Plate {
        FieldSection("Ruta de regreso")
        Text("Registro manual · sin conexión")
        Text("Guarda puntos GPS a lo largo del camino. No registra automáticamente ni en segundo plano.")
        if (points == null) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        } else {
            Text("${points.size} de $maxTrailPoints puntos", style = MaterialTheme.typography.headlineSmall)
            Text(String.format(Locale.getDefault(), "%.0f m entre puntos registrados", trailSegmentMeters(points)))
            Text("La suma de tramos rectos no equivale a la distancia real caminada.")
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
            }, enabled = candidate != null && canAppendTrail(points,candidate),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text(if (points.isEmpty()) "Guardar inicio" else "Añadir punto del recorrido")
            }
            Text(if (points.size >= maxTrailPoints) "Límite alcanzado. Conserva los puntos existentes."
                else "Consulta el GPS antes de guardar. Se requiere precisión estimada de 30 m o mejor y separación superior a la incertidumbre de ambos puntos.")
            if (points.isNotEmpty()) {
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
    if (confirmClear) AlertDialog(
        onDismissRequest={confirmClear=false},title={Text("¿Borrar recorrido?")},
        text={Text("Se eliminarán todos los puntos de esta ruta del dispositivo.")},
        confirmButton={TextButton(onClick={model.clearTrail();selected=null;confirmClear=false}){Text("Borrar")}},
        dismissButton={TextButton(onClick={confirmClear=false}){Text("Cancelar")}})
}
