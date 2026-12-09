package com.lusanstudios.survivalatlas.feature

import android.hardware.GeomagneticField
import android.location.Location
import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.lusanstudios.survivalatlas.core.Compass
import com.lusanstudios.survivalatlas.data.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import java.util.Locale
import kotlin.math.abs

@Composable
internal fun ReturnOrientationDial(bearing: Double?, position: Location?) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val compass = remember(context) { Compass(context) }
    var active by remember { mutableStateOf(false) }
    var reading by remember { mutableStateOf<Compass.Reading?>(null) }
    var failed by remember { mutableStateOf(false) }
    val declination = remember(position) {
        position?.let {
            val altitude = it.altitude.takeIf { a -> it.hasAltitude() && a.isFinite() && a in -1000.0..10000.0 } ?: 0.0
            runCatching {
                GeomagneticField(it.latitude.toFloat(), it.longitude.toFloat(), altitude.toFloat(),
                    System.currentTimeMillis()).declination.toDouble()
            }.getOrNull()?.takeIf { d -> d.isFinite() && d in -180.0..180.0 }
        }
    }
    val eligible = compass.available && bearing != null && declination != null
    LaunchedEffect(active, eligible, owner, compass) {
        if (active && eligible) owner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            reading = null
            try {
                compass.headings().collectLatest { next ->
                    reading = next
                    val age = SystemClock.elapsedRealtimeNanos() - next.timestampNanos
                    delay(((2_000_000_000L - age) / 1_000_000L).coerceIn(0L,2000L))
                    reading = null
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                failed = true
                active = false
            } finally { reading = null }
        }
    }
    LaunchedEffect(eligible) { if (!eligible) { active = false; reading = null } }
    val current = reading
    val heading = if (active && eligible && current != null &&
        returnSensorUsable(current.mediumOrHigh, current.faceUpCosine,
            SystemClock.elapsedRealtimeNanos() - current.timestampNanos)) {
        trueHeading(current.degrees, checkNotNull(declination))
    } else null
    val relative = if (heading != null && bearing != null) relativeBearing(bearing, heading) else null
    if (active && eligible) {
        Text("Orientación relativa al teléfono", style = MaterialTheme.typography.titleMedium)
        BearingDial(relative, relativeMode = true)
        Text(when {
            relative == null && current == null -> "Esperando una lectura reciente de la brújula."
            relative == null -> "Lectura insuficiente. Mantén el teléfono horizontal, pantalla hacia arriba, y aléjalo de objetos metálicos."
            abs(relative) <= 10.0 -> "Destino aproximadamente frente al borde superior"
            abs(relative) >= 170.0 -> "Destino aproximadamente detrás"
            relative > 0 -> "Destino a la derecha · ${bearingDisplayDegrees(abs(relative))}°"
            else -> "Destino a la izquierda · ${bearingDisplayDegrees(abs(relative))}°"
        })
        heading?.let { Text("Rumbo verdadero estimado del teléfono: ${bearingDisplayDegrees(it)}°") }
        declination?.let { Text(String.format(Locale.getDefault(),"Declinación estimada por Android: %+.1f°",it)) }
        current?.let { Text(it.accuracy, style = MaterialTheme.typography.bodySmall) }
    } else {
        Text("Norte verdadero arriba · vista geográfica fija")
        BearingDial(bearing)
    }
    if (!compass.available) Text("Brújula dinámica no disponible en este dispositivo.")
    else if (!eligible) Text("La brújula dinámica necesita posición reciente y rumbo geográfico disponible.")
    if (failed) Text("No se pudo iniciar el sensor. Puedes reintentarlo.", color = MaterialTheme.colorScheme.error)
    OutlinedButton(onClick = { reading = null; failed = false; active = !active },
        enabled = eligible, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text(if (active && eligible) "Detener orientación dinámica" else "Activar orientación dinámica")
    }
    Text("La corrección magnética utiliza el modelo local de Android, no una calibración garantizada. Contrasta siempre con referencias externas.",
        style = MaterialTheme.typography.bodySmall)
}
