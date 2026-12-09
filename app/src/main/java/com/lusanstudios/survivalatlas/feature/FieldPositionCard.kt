package com.lusanstudios.survivalatlas.feature

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Build
import android.os.PersistableBundle
import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.lusanstudios.survivalatlas.core.*
import kotlinx.coroutines.delay

@Composable
internal fun FieldPositionCard(fix: Position.Fixed, clear: () -> Unit) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val location = fix.location
    val latitude = coordinateText(location.latitude, fix.precisePermission)
    val longitude = coordinateText(location.longitude, fix.precisePermission)
    val accuracy = accuracyText(location.accuracy.takeIf { location.hasAccuracy() })
    var age by remember(location) { mutableLongStateOf(locationAgeSeconds(SystemClock.elapsedRealtimeNanos(), location.elapsedRealtimeNanos)) }
    var copied by remember(location) { mutableStateOf(false) }
    LaunchedEffect(location) {
        while (true) {
            age = locationAgeSeconds(SystemClock.elapsedRealtimeNanos(), location.elapsedRealtimeNanos)
            delay(1000)
        }
    }
    val stale = age >= LOCATION_STALE_SECONDS
    val meanSeaLevel = Build.VERSION.SDK_INT >= 34 && location.hasMslAltitude()
    val altitude = when {
        !fix.precisePermission -> null
        meanSeaLevel && Build.VERSION.SDK_INT >= 34 -> location.mslAltitudeMeters
        location.hasAltitude() -> location.altitude
        else -> null
    }
    val vertical = when {
        altitude == null -> null
        meanSeaLevel && Build.VERSION.SDK_INT >= 34 -> location.mslAltitudeAccuracyMeters.takeIf { location.hasMslAltitudeAccuracy() }
        location.hasVerticalAccuracy() -> location.verticalAccuracyMeters
        else -> null
    }
    Surface(shape = FieldShape, color = scheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(), border = androidx.compose.foundation.BorderStroke(1.dp, scheme.outlineVariant)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FieldIcon("pin")
                Text("POSICIÓN CONSULTADA", style = MaterialTheme.typography.labelLarge, color = scheme.primary)
            }
            Surface(shape = FieldShape,
                color = if (stale) scheme.tertiaryContainer else scheme.surfaceContainerHigh,
                contentColor = if (stale) scheme.onTertiaryContainer else scheme.onSurface) {
                Row(Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    FieldIcon(if (stale) "warning" else "clock",
                        if (stale) scheme.onTertiaryContainer else scheme.primary)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(if (stale) "Lectura anterior · actualiza antes de usarla" else "Última lectura recibida",
                            style = MaterialTheme.typography.titleMedium)
                        Text("Antigüedad de lectura: $age s", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            if (!fix.precisePermission) Text("Permiso aproximado: la posición puede estar desplazada considerablemente.")
            NavigationPanel("Coordenadas y precisión", "pin", !stale) {
                PositionMetric("Latitud · grados decimales", latitude)
                PositionMetric("Longitud · grados decimales", longitude)
                PositionMetric("Precisión horizontal estimada", accuracy)
            }
            Text("Origen: " + when (location.provider) {
                "gps" -> "GPS"
                "network" -> "Red"
                else -> "Proveedor del sistema"
            }, style = MaterialTheme.typography.bodyMedium)
            HorizontalDivider()
            PositionMetric("Altitud", altitudeText(altitude))
            if (altitude != null) {
                Text(if (meanSeaLevel) "Referencia: nivel medio del mar" else "Referencia: elipsoide WGS84; no equivale al nivel del mar.",
                    style = MaterialTheme.typography.bodyMedium)
                Text("Precisión vertical estimada: ${accuracyText(vertical)}", style = MaterialTheme.typography.bodyMedium)
            } else {
                Text("No hay una altitud utilizable en esta lectura.", style = MaterialTheme.typography.bodyMedium)
            }
            Text("Las precisiones indicadas son estimaciones del sistema, no garantías. No sustituyen referencias independientes.",
                style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = {
                context.getSystemService(ClipboardManager::class.java)?.let { clipboard ->
                    val clip = ClipData.newPlainText("Coordenadas", "$latitude, $longitude")
                    clip.description.extras = PersistableBundle().apply { putBoolean("android.content.extra.IS_SENSITIVE", true) }
                    clipboard.setPrimaryClip(clip)
                    copied = true
                }
            }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(if (copied) "Coordenadas copiadas" else "Copiar coordenadas")
            }
            OutlinedButton(onClick = {
                context.getSystemService(ClipboardManager::class.java)?.let { clipboard ->
                    val clip = ClipData.newPlainText("Lectura de posición", positionClipboard(latitude, longitude, accuracy, age, !fix.precisePermission))
                    clip.description.extras = PersistableBundle().apply { putBoolean("android.content.extra.IS_SENSITIVE", true) }
                    clipboard.setPrimaryClip(clip)
                    copied = true
                }
            }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Copiar con precisión y antigüedad") }
            TextButton(onClick = clear, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Ocultar y borrar lectura") }
        }
    }
}

@Composable
private fun PositionMetric(label: String, value: String) {
    InstrumentReadout(label, value)
}
