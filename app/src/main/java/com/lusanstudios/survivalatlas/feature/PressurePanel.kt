package com.lusanstudios.survivalatlas.feature

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.lusanstudios.survivalatlas.core.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.roundToInt

@Composable
internal fun PressurePanel() {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val sensor = remember(context) { PressureSensor(context) }
    var active by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var reading by remember { mutableStateOf<PressureReading?>(null) }
    var reference by remember { mutableStateOf<Double?>(null) }
    var age by remember { mutableLongStateOf(0L) }
    val scheme = MaterialTheme.colorScheme
    LaunchedEffect(owner, active) {
        if (active) owner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            reading = null
            reference = null
            try {
                sensor.readings().collect { reading = it }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                failed = true
                active = false
            } finally {
                reading = null
                reference = null
            }
        }
    }
    LaunchedEffect(reading?.timestampNanos) {
        val timestamp = reading?.timestampNanos ?: return@LaunchedEffect
        while (true) {
            age = locationAgeSeconds(SystemClock.elapsedRealtimeNanos(), timestamp)
            delay(1000)
        }
    }
    val sample = reading
    val current = sample?.hpa
    val fresh = sample != null && locationAgeSeconds(SystemClock.elapsedRealtimeNanos(), sample.timestampNanos) < 60L && age < 60L
    val delta = if (fresh && current != null) reference?.let { relativeBarometricHeight(it, current) } else null
    Heading("Barómetro y altímetro")
    Surface(shape = FieldShape, color = scheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth(),
        border = androidx.compose.foundation.BorderStroke(1.dp, scheme.outlineVariant)) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("PRESIÓN AMBIENTE", color = scheme.primary, style = MaterialTheme.typography.labelLarge)
            Text(current?.let { String.format(Locale.ROOT, "%.1f hPa", it) } ?: "— hPa",
                style = InstrumentText.copy(fontSize = 34.sp, lineHeight = 42.sp), textAlign = TextAlign.Center)
            PressureDial(current?.takeIf { fresh })
            Text(when {
                !sensor.available -> "Sensor de presión no disponible"
                failed -> "No se pudo iniciar el sensor"
                current != null && !fresh -> "Lectura anterior · $age s desde el último evento"
                current != null -> "Última lectura · $age s"
                active -> "Esperando lectura"
                else -> "Sensor en pausa"
            }, color = if (failed || current != null && !fresh) scheme.error else scheme.onSurface,
                textAlign = TextAlign.Center)
        }
    }
    if (sensor.available) {
        Button(onClick = { reading = null; reference = null; age = 0L; failed = false; active = !active },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text(if (active) "Detener medición" else "Activar barómetro")
        }
    }
    Plate {
        Text("Desnivel barométrico estimado", style = MaterialTheme.typography.titleLarge)
        Text(delta?.let { String.format(Locale.ROOT, "%+d m", it.roundToInt()) } ?: "— m", style = InstrumentText)
        Text(reference?.let { String.format(Locale.ROOT, "Referencia: %.1f hPa", it) } ?: "Sin referencia establecida")
        Button(onClick = { reference = current }, enabled = fresh,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Fijar aquí la referencia") }
        if (reference != null) TextButton(onClick = { reference = null }) { Text("Borrar referencia") }
        Text("Estima el cambio de altura respecto a tu referencia usando la atmósfera estándar. No es una altitud sobre el mar. Los cambios meteorológicos pueden alterar la estimación incluso sin desplazarte.")
    }
    Plate {
        Text("Límites de la medición", style = MaterialTheme.typography.titleMedium)
        Text("La presión es la medida local, sin reducir al nivel del mar. No predice tormentas ni acredita condiciones seguras. El sensor y la referencia se reinician al detener la medición o salir de la pantalla.")
    }
}

/** Instrument face with a fixed 300–1100 hPa scale. Out-of-scale data remains numeric. */
@Composable
private fun PressureDial(hpa: Double?) {
    val scheme = MaterialTheme.colorScheme
    Canvas(Modifier.widthIn(max = 260.dp).fillMaxWidth().aspectRatio(1.65f)) {
        val r = minOf(size.width * 0.43f, size.height * 0.85f)
        val c = Offset(size.width / 2f, size.height * 0.88f)
        fun direction(degrees: Double): Offset {
            val a = Math.toRadians(degrees)
            return Offset(sin(a).toFloat(), -cos(a).toFloat())
        }
        drawArc(scheme.outlineVariant, 180f, 180f, false,
            topLeft = c - Offset(r,r), size = androidx.compose.ui.geometry.Size(r*2,r*2), style = Stroke(1.dp.toPx()))
        for (i in 0..40) {
            val v = direction(-90.0 + i * 4.5)
            val major = i % 5 == 0
            drawLine(if (major) scheme.onSurface else scheme.outline, c + v * r * (if (major) 0.81f else 0.9f), c + v * r,
                strokeWidth = (if (major) 2.dp else 1.dp).toPx())
        }
        if (hpa != null && hpa in 300.0..1100.0) {
            val v = direction(-90.0 + (hpa - 300.0) / 800.0 * 180.0)
            drawLine(scheme.primary, c, c + v * r * 0.75f, strokeWidth = 3.dp.toPx())
            drawCircle(scheme.primary, 5.dp.toPx(), c)
        }
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("300", style = MaterialTheme.typography.labelMedium)
        Text("hPa", style = MaterialTheme.typography.labelMedium)
        Text("1100", style = MaterialTheme.typography.labelMedium)
    }
}
