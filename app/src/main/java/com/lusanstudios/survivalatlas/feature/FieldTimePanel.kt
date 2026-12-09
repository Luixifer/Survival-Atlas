package com.lusanstudios.survivalatlas.feature

import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.lusanstudios.survivalatlas.core.InstrumentText
import com.lusanstudios.survivalatlas.core.fieldElapsed
import com.lusanstudios.survivalatlas.core.fieldRemaining
import com.lusanstudios.survivalatlas.core.fieldTimeLabel
import com.lusanstudios.survivalatlas.core.maxFieldTimeMs
import kotlinx.coroutines.delay

@Composable
internal fun FieldTimePanel() {
    val owner = LocalLifecycleOwner.current
    var timer by remember { mutableStateOf(false) }
    var minutes by remember { mutableIntStateOf(5) }
    var accumulated by remember { mutableLongStateOf(0L) }
    var started by remember { mutableStateOf<Long?>(null) }
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    val duration = minutes * 60_000L
    val elapsed = fieldElapsed(accumulated, started, now)
    val remaining = fieldRemaining(duration, elapsed)
    val finished = if (timer) remaining == 0L else elapsed == maxFieldTimeMs
    val running = started != null && !finished
    fun reset() {
        started = null
        accumulated = 0L
        now = SystemClock.elapsedRealtime()
    }
    LaunchedEffect(owner, started, timer, duration) {
        if (started != null) owner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                now = SystemClock.elapsedRealtime()
                val current = fieldElapsed(accumulated, started, now)
                if (current >= if (timer) duration else maxFieldTimeMs) {
                    accumulated = if (timer) duration else maxFieldTimeMs
                    started = null
                    break
                }
                delay(200)
            }
        }
    }

    Heading("Tiempo de campo")
    Text("Cronómetro y cuenta atrás sin conexión.")
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = !timer, enabled = !running, onClick = {
            if (timer) { reset(); timer = false }
        }, label = { Text("Cronómetro") }, modifier = Modifier.weight(1f))
        FilterChip(selected = timer, enabled = !running, onClick = {
            if (!timer) { reset(); timer = true }
        }, label = { Text("Temporizador") }, modifier = Modifier.weight(1f))
    }
    if (timer) {
        Plate {
            Text("Duración: $minutes min", style = MaterialTheme.typography.titleMedium)
            if (LocalDensity.current.fontScale > 1.35f) {
                listOf(1, 5, 10, 15, 30, 60).forEach { value ->
                    FilterChip(selected = minutes == value, enabled = !running, onClick = {
                        if (minutes != value) { reset(); minutes = value }
                    }, label = { Text("$value min") }, modifier = Modifier.fillMaxWidth())
                }
            } else {
                listOf(1, 5, 10, 15, 30, 60).chunked(3).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { value ->
                            FilterChip(selected = minutes == value, enabled = !running, onClick = {
                                if (minutes != value) { reset(); minutes = value }
                            }, label = { Text("$value min") }, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
    Plate {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (timer) "TIEMPO RESTANTE" else "TIEMPO TRANSCURRIDO",
                color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
            Text(fieldTimeLabel(if (timer) remaining else elapsed, roundUp = timer),
                Modifier.fillMaxWidth(), style = InstrumentText.copy(fontSize = 34.sp, lineHeight = 42.sp),
                textAlign = TextAlign.Center)
            if (timer) LinearProgressIndicator(
                progress = { remaining.toFloat() / duration },
                modifier = Modifier.fillMaxWidth())
            Text(when {
                finished -> if (timer) "Tiempo cumplido" else "Límite de 24 horas"
                running -> "En marcha"
                elapsed > 0L -> "En pausa"
                else -> "Preparado"
            }, style = MaterialTheme.typography.titleMedium)
        }
    }
    Button(onClick = {
        val time = SystemClock.elapsedRealtime()
        if (running) {
            accumulated = fieldElapsed(accumulated, started, time)
            started = null
        } else {
            if (finished) accumulated = 0L
            started = time
        }
        now = time
    }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
        Text(if (running) "Pausar" else if (finished) "Repetir" else if (elapsed > 0L) "Continuar" else "Iniciar")
    }
    OutlinedButton(onClick = { reset() }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text("Reiniciar")
    }
    Text("Solo para consultas de tiempo no críticas. Al salir de esta pantalla o recrearla se reinicia la sesión. No emite alarmas ni avisos en segundo plano, aunque el tiempo transcurrido se actualiza al volver si la pantalla sigue abierta.",
        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
