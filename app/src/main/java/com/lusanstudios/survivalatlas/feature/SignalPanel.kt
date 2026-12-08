package com.lusanstudios.survivalatlas.feature

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.lusanstudios.survivalatlas.core.FieldIcon
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

/** Manual local signalling. No automatic call, transmission, flash, or looping audio. */
@Composable
internal fun SignalPanel() {
    val owner = LocalLifecycleOwner.current
    var showVisual by remember { mutableStateOf(false) }
    var sounding by remember { mutableStateOf(false) }
    var audioStatus by remember { mutableStateOf("Sonido desactivado") }

    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                showVisual = false
                sounding = false
                audioStatus = "Sonido desactivado"
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(sounding, owner) {
        if (!sounding) return@LaunchedEffect
        if (!owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            sounding = false
            return@LaunchedEffect
        }
        var tone: ToneGenerator? = null
        try {
            // Respect the current media volume and routing. Never alter system settings.
            val generator = ToneGenerator(AudioManager.STREAM_MUSIC, 35)
            tone = generator
            if (generator.startTone(ToneGenerator.TONE_PROP_BEEP, 800)) {
                audioStatus = "Aviso sonoro iniciado"
                delay(800)
                audioStatus = "Aviso finalizado"
            } else {
                audioStatus = "No se pudo iniciar el aviso sonoro"
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            audioStatus = "Sonido no disponible"
        } finally {
            runCatching { tone?.stopTone() }
            runCatching { tone?.release() }
            sounding = false
        }
    }

    Heading("Señalización")
    Text("Recursos locales para intentar llamar la atención. No transmiten tu posición ni solicitan rescate.")
    Surface(shape = FieldShape, color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FieldIcon("rescue", MaterialTheme.colorScheme.onErrorContainer, 30)
                Text("Señal visual", style = MaterialTheme.typography.titleLarge)
            }
            Text("SOS", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            Text("Muestra una señal fija de alto contraste. No utiliza destellos ni cambia el brillo del sistema.")
            Button(onClick = {
                sounding = false
                audioStatus = "Sonido desactivado"
                showVisual = true
            }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text("Mostrar SOS en pantalla")
            }
        }
    }
    Plate {
        Text("Aviso sonoro", style = MaterialTheme.typography.titleLarge)
        Text("Un aviso breve de menos de un segundo. Respeta el volumen y la salida de audio del teléfono; puede sonar por auriculares. No lo acerques al oído.")
        Text(audioStatus, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = {
            if (sounding) {
                sounding = false
                audioStatus = "Sonido desactivado"
            } else {
                sounding = true
                audioStatus = "Preparando sonido"
            }
        }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text(if (sounding) "Detener aviso" else "Emitir aviso sonoro")
        }
    }
    Plate {
        Text("SOS en código Morse", style = MaterialTheme.typography.titleLarge)
        Text("···   ———   ···", style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Text("Tres señales cortas, tres largas y tres cortas. Referencia visual; no reproduce destellos automáticos.")
    }
    Text("Si hay una emergencia real, intenta contactar con los servicios de emergencia. La visibilidad y el alcance del sonido dependen del entorno y del dispositivo. Conserva batería.")
    if (showVisual) StaticSosDialog { showVisual = false }
}

@Composable
private fun StaticSosDialog(close: () -> Unit) {
    Dialog(onDismissRequest = close, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFFFFDF7), contentColor = Color(0xFF182820)) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                Text("SOS", fontSize = 84.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                Text("AYUDA", fontSize = 30.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(20.dp))
                Text("Señal visual fija", textAlign = TextAlign.Center)
                Text("La pantalla puede apagarse según los ajustes del dispositivo.", textAlign = TextAlign.Center)
                Spacer(Modifier.height(24.dp))
                Button(onClick = close, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF182820), contentColor = Color(0xFFFFFDF7))) {
                    Text("Cerrar señal visual")
                }
            }
        }
    }
}
