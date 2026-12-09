package com.lusanstudios.survivalatlas.feature

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.lusanstudios.survivalatlas.core.FieldIcon
import com.lusanstudios.survivalatlas.core.InstrumentText
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.lusanstudios.survivalatlas.core.Compass
import com.lusanstudios.survivalatlas.core.Coordinates
import com.lusanstudios.survivalatlas.core.Position
import com.lusanstudios.survivalatlas.core.Torch
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import com.lusanstudios.survivalatlas.core.headingDegrees
import com.lusanstudios.survivalatlas.core.headingSector
import kotlinx.coroutines.launch

internal fun openSystemIntent(context: Context, intent: Intent): Boolean = try {
    context.startActivity(intent)
    true
} catch (_: ActivityNotFoundException) {
    false
} catch (_: SecurityException) {
    false
}

@Composable
internal fun EmergencyLink(open: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(onClick = open, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = FieldShape,
        color = scheme.errorContainer, contentColor = scheme.onErrorContainer) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            FieldIcon("shield", scheme.error, 26)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Emergencias", style = MaterialTheme.typography.titleMedium)
                Text("Ayuda y acceso por situación", style = MaterialTheme.typography.bodyMedium)
            }
            Text("112")
            FieldIcon("chevron", scheme.onErrorContainer, 20)
        }
    }
}

@Composable
internal fun EmergencyPage(entries: List<com.lusanstudios.survivalatlas.data.Entry>, openSignals: () -> Unit, openTopic: (String) -> Unit) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    var error by remember { mutableStateOf(false) }
    Page {
        FieldTitle("Emergencias", "shield")
        Surface(shape = FieldShape, color = scheme.errorContainer, contentColor = scheme.onErrorContainer) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FieldIcon("phone", scheme.onErrorContainer, 30)
                    Text("112", style = InstrumentText.copy(fontSize = 42.sp, lineHeight = 48.sp))
                }
                Text("Número de emergencias en España y la Unión Europea. En otros lugares, consulta el número local.")
                Button(onClick = {
                    error = !openSystemIntent(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:112")))
                }, colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = scheme.error, contentColor = scheme.onError)
                ) { Text("Abrir marcador con 112") }
                if (error) Text("Este dispositivo no dispone de un marcador accesible.")
            }
        }
        Text("La llamada se inicia desde el marcador. Puedes leer tus coordenadas al operador. La app no realiza envíos ni confirma el rescate.")
        FieldQuickAction("rescue", "Señalización", "SOS fijo y aviso sonoro manual · no solicita rescate", onClick = openSignals)
        FieldSection("Tu posición")
        LocationPanel()
        EmergencySituationSection(entries, openTopic)
    }
}

@Composable
internal fun ToolsPage(open: (String) -> Unit, emergency: () -> Unit, waypoints: () -> Unit) {
    Page {
        FieldTitle("Herramientas", "tools")
        Text("Instrumentos de campo · consulta sin conexión",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        EmergencyLink(emergency)
        FieldSection("Orientación y regreso")
        FieldQuickAction("route", "Ruta de regreso y lugares", "Recorrido GPS y puntos de referencia",
            onClick = waypoints)
        FieldQuickAction("tools", "Brújula", "Rumbo magnético") { open("compass") }
        FieldQuickAction("pin", "Coordenadas", "Ubicación y precisión") { open("location") }
        FieldSection("Señales y visibilidad")
        FieldQuickAction("rescue", "Señalización", "SOS visual y aviso sonoro · no solicita rescate") { open("signals") }
        FieldQuickAction("torch", "Linterna", "Flash del dispositivo") { open("torch") }
        FieldSection("Preparación y medición")
        FieldQuickAction("equipment", "Lista de equipo", "Material de expedición") { open("checklist") }
        FieldQuickAction("weather", "Barómetro y altímetro", "Presión y desnivel estimado") { open("pressure") }
        FieldQuickAction("clock", "Tiempo de campo", "Cronómetro y temporizador") { open("time") }
        FieldQuickAction("equipment", "Calculadoras de expedición", "Ruta, velocidad y provisiones") { open("calculators") }
    }
}

@Composable
internal fun InstrumentPage(id: String?) {
    Page {
        when (id) {
            "compass" -> CompassPanel()
            "location" -> LocationPanel()
            "torch" -> TorchPanel()
            "pressure" -> PressurePanel()
            "signals" -> SignalPanel()
            "time" -> FieldTimePanel()
            "calculators" -> ExpeditionCalculatorPanel()
            else -> Text("Instrumento no disponible.")
        }
    }
}

@Composable
private fun CompassPanel() {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val compass = remember(context) { Compass(context) }
    var reading by remember { mutableStateOf<Compass.Reading?>(null) }
    var active by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme
    val value = reading?.takeIf { it.reliable }
    FieldTitle("Brújula", "navigation")
    Surface(
        modifier = Modifier.fillMaxWidth(), shape = FieldShape,
        color = scheme.surfaceContainerLow,
        border = androidx.compose.foundation.BorderStroke(1.dp, scheme.outlineVariant),
    ) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("RUMBO MAGNÉTICO", color = scheme.primary, style = MaterialTheme.typography.labelLarge)
            Text(value?.let { "${headingDegrees(it.degrees)}°" } ?: "—°",
                Modifier.fillMaxWidth(), style = InstrumentText.copy(fontSize = 42.sp, lineHeight = 48.sp),
                textAlign = TextAlign.Center)
            Text(value?.let { headingSector(it.degrees) } ?: "Sin rumbo disponible",
                style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            PrecisionCompassDial(value?.degrees, Modifier.align(Alignment.CenterHorizontally))
            val warning = !compass.available || failed || reading?.reliable == false
            Surface(shape = FieldShape,
                color = if (warning) scheme.tertiaryContainer else scheme.surfaceContainerHigh,
                contentColor = if (warning) scheme.onTertiaryContainer else scheme.onSurface) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    FieldIcon(if (warning) "warning" else "tools",
                        if (warning) scheme.onTertiaryContainer else scheme.primary)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("ESTADO DEL SENSOR", style = MaterialTheme.typography.labelLarge)
                        Text(when {
                            !compass.available -> "Sensor no disponible"
                            failed -> "No se pudo iniciar el sensor"
                            reading != null -> reading?.accuracy.orEmpty()
                            active -> "Esperando lectura del sensor"
                            else -> "Sensor en pausa"
                        }, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
    if (compass.available) {
        LaunchedEffect(owner, active) {
            if (active) owner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                reading = null
                try {
                    compass.headings().catch { failed = true; active = false }
                        .collectLatest { next ->
                            reading = next
                            kotlinx.coroutines.delay(3000)
                            reading = null
                        }
                } finally {
                    reading = null
                }
            }
        }
        Button(onClick = {
            reading = null
            failed = false
            active = !active
        }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text(if (active) "Detener brújula" else if (failed) "Reintentar brújula" else "Activar brújula")
        }
    }
    Plate {
        Text("Cómo interpretar la lectura", style = MaterialTheme.typography.titleMedium)
        Text("El indicador superior señala el rumbo del borde superior de la pantalla. La flecha apunta hacia el norte magnético.")
        Text("Mantén el teléfono horizontal. El metal y los equipos electrónicos pueden alterar la lectura. La precisión indicada es la del sensor, no una certificación. Contrasta el rumbo con referencias independientes.")
    }
}

@Composable
private fun LocationPanel() {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val coordinates = remember(context) { Coordinates(context) }
    val scope = rememberCoroutineScope()
    var result by remember { mutableStateOf<Position?>(null) }
    var pending by remember { mutableStateOf(false) }
    var request by remember { mutableStateOf<Job?>(null) }
    val fine = Manifest.permission.ACCESS_FINE_LOCATION
    val coarse = Manifest.permission.ACCESS_COARSE_LOCATION
    fun locate(precise: Boolean) {
        request?.cancel()
        result = null
        pending = true
        request = scope.launch {
            result = coordinates.read(precise)
            pending = false
        }
    }
    fun clear() {
        request?.cancel()
        pending = false
        result = null
    }
    LaunchedEffect(owner) {
        owner.lifecycle.currentStateFlow.collect {
            if (!it.isAtLeast(Lifecycle.State.STARTED)) clear()
        }
    }
    val permissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        when {
            grants[fine] == true -> locate(true)
            grants[coarse] == true -> locate(false)
            else -> result = Position.Denied
        }
    }
    FieldTitle("Coordenadas", "pin")
    Text("Consulta puntual del dispositivo. Puede tardar o fallar sin señal. No se guarda ni envía tu posición.")
    Button(enabled = !pending, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), onClick = {
        when {
            context.checkSelfPermission(fine) == PackageManager.PERMISSION_GRANTED -> locate(true)
            context.checkSelfPermission(coarse) == PackageManager.PERMISSION_GRANTED -> locate(false)
            else -> permissions.launch(arrayOf(fine, coarse))
        }
    }) { Text(if (pending) "Buscando posición…" else if (result is Position.Fixed) "Actualizar posición" else "Consultar posición") }
    if (pending) {
        androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
        OutlinedButton(onClick = { clear() }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text("Cancelar consulta")
        }
    }
    when (val value = result) {
        is Position.Fixed -> {
            FieldPositionCard(value, clear = { clear() })
        }
        Position.Denied -> Text("Permiso denegado. Puedes concederlo desde los ajustes de Android.")
        Position.Disabled -> Text("Activa la ubicación en los ajustes de Android.")
        Position.Missing -> Text("No hay un proveedor de ubicación compatible con el permiso concedido.")
        Position.Timeout -> Text("Sin lectura tras 20 segundos. Puedes volver a intentarlo.")
        Position.Error -> Text("No se pudo consultar la ubicación.")
        null -> NavigationPanel(if (pending) "Adquiriendo señal" else "Sin lectura", "pin", pending) {
            Text(if (pending) "Esperando una lectura del sistema…" else "Todavía no hay una lectura de ubicación.")
        }
    }
}

@Composable
private fun TorchPanel() {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val torch = remember(context) { Torch(context) }
    val hardware = remember(torch) { runCatching { torch.findFlash() } }
    val id = hardware.getOrNull()
    var owned by remember { mutableStateOf(false) }
    var enabled by remember { mutableStateOf<Boolean?>(null) }
    var error by remember { mutableStateOf(false) }
    fun turnOff() {
        if (owned && id != null) {
            try {
                torch.set(id, false)
                owned = false
            } catch (_: Exception) {
                error = true
            }
        }
    }
    LaunchedEffect(id, owner) {
        if (id != null) owner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            try {
                torch.states(id).collect { enabled = it }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = true
            } finally {
                turnOff()
                enabled = null
            }
        }
    }
    DisposableEffect(id) { onDispose { turnOff() } }
    FieldTitle("Linterna", "torch")
    val scheme = MaterialTheme.colorScheme
    Plate {
        Box(Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
            Surface(shape = androidx.compose.foundation.shape.CircleShape,
                color = if (enabled == true) scheme.tertiaryContainer else scheme.surfaceContainerHigh) {
                Box(Modifier.size(76.dp), contentAlignment = Alignment.Center) {
                    FieldIcon("torch", if (enabled == true) scheme.onTertiaryContainer else scheme.primary, 38)
                }
            }
        }
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(when {
                hardware.isFailure -> "No se pudo consultar el flash"
                id == null -> "Dispositivo sin flash"
                enabled == null -> "Flash no disponible"
                enabled == true -> "Encendida"
                else -> "Apagada"
            }, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Switch(checked = enabled == true, enabled = id != null && enabled != null, onCheckedChange = { next ->
                try {
                    torch.set(checkNotNull(id), next)
                    owned = next
                    error = false
                } catch (_: Exception) {
                    error = true
                }
            }, modifier = Modifier.semantics { contentDescription = "Linterna" })
        }
        if (error) Text("No se pudo cambiar el estado del flash.")
    }
    Text("La linterna se apaga al salir si Survival Atlas la encendió.")
}
