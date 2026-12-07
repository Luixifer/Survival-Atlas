package com.lusanstudios.survivalatlas.feature

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.lusanstudios.survivalatlas.core.FieldIcon
import com.lusanstudios.survivalatlas.core.InstrumentText
import kotlin.math.cos
import kotlin.math.sin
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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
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
import com.lusanstudios.survivalatlas.data.Library
import com.lusanstudios.survivalatlas.data.Settings
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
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
            FieldIcon("phone", scheme.onErrorContainer)
            Text("Emergencias", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Text("112")
            FieldIcon("next", scheme.onErrorContainer)
        }
    }
}

@Composable
internal fun EmergencyPage() {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    var error by remember { mutableStateOf(false) }
    Page {
        Heading("Emergencias")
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
        LocationPanel()
    }
}

private data class InstrumentTile(val route: String, val icon: String, val title: String, val detail: String)

@Composable
internal fun ToolsPage(open: (String) -> Unit, emergency: () -> Unit) {
    Page {
        Heading("Herramientas")
        val tiles = listOf(
            InstrumentTile("compass", "tools", "Brújula", "Rumbo magnético"),
            InstrumentTile("location", "pin", "Coordenadas", "Ubicación y precisión"),
            InstrumentTile("torch", "torch", "Linterna", "Flash del dispositivo"),
            InstrumentTile("checklist", "equipment", "Lista de equipo", "Material de expedición"),
        )
        val columns = if (LocalDensity.current.fontScale > 1.35f) 1 else 2
        tiles.chunked(columns).forEach { group ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                group.forEach { tile ->
                    ActionTile(tile.icon, tile.title, tile.detail, Modifier.weight(1f)) { open(tile.route) }
                }
            }
        }
        EmergencyLink(emergency)
    }
}

@Composable
internal fun InstrumentPage(id: String?, settings: Settings, check: (String, Boolean) -> Unit) {
    Page {
        when (id) {
            "compass" -> CompassPanel()
            "location" -> LocationPanel()
            "torch" -> TorchPanel()
            "checklist" -> Checklist(settings, check)
            else -> Text("Instrumento no disponible.")
        }
    }
}

@Composable
private fun Checklist(settings: Settings, check: (String, Boolean) -> Unit) {
    val items = Library.checklistItems
    val completed = items.count { it in settings.checklist }
    Heading("Lista de equipo")
    Plate {
        Text("Salida de día", style = MaterialTheme.typography.titleLarge)
        LinearProgressIndicator(progress = { completed.toFloat() / items.size }, modifier = Modifier.fillMaxWidth())
        Text("$completed de ${items.size} preparados", style = MaterialTheme.typography.labelLarge)
    }
    listOf("Ruta y condiciones" to listOf(items[1], items[2]), "Agua y cuidado personal" to listOf(items[0], items[3])).forEach { (label, group) ->
        Plate {
            Text(label, style = MaterialTheme.typography.titleMedium)
            group.forEach { item ->
                val checked = item in settings.checklist
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .toggleable(checked, role = Role.Checkbox, onValueChange = { check(item, it) }),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Checkbox(checked, onCheckedChange = null)
                    Text(item)
                }
            }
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
    Heading("Brújula")
    val value = reading
    Plate {
        CompassDial(value?.degrees, Modifier.align(Alignment.CenterHorizontally))
        Text(value?.let { "${it.degrees.roundToInt() % 360}°" } ?: "—°",
            Modifier.fillMaxWidth(), style = InstrumentText, textAlign = TextAlign.Center)
        Text(when {
            !compass.available -> "Sensor no disponible"
            failed -> "No se pudo iniciar el sensor"
            value != null -> value.accuracy
            active -> "Esperando lectura del sensor"
            else -> "Sensor en pausa"
        }, Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
    if (compass.available) {
        LaunchedEffect(owner, active) {
            if (active) owner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                reading = null
                compass.headings().catch { failed = true }.collect { reading = it }
            }
        }
        Button(onClick = {
            reading = null
            failed = false
            active = !active
        }) { Text(if (active) "Detener brújula" else "Activar brújula") }
    }
    Text("Norte magnético. Mantén el teléfono horizontal. El metal y los equipos electrónicos pueden alterar la lectura.")
}

@Composable
private fun CompassDial(degrees: Double?, modifier: Modifier) {
    val textMeasurer = rememberTextMeasurer()
    val scheme = MaterialTheme.colorScheme
    val labels = listOf("N", "E", "S", "O").map {
        textMeasurer.measure(it, style = InstrumentText.copy(fontSize = 15.sp, lineHeight = 18.sp,
            color = if (it == "N") scheme.primary else scheme.onSurface))
    }
    Canvas(modifier.widthIn(max = 252.dp).fillMaxWidth().aspectRatio(1f)) {
        val radius = size.minDimension * 0.46f
        drawCircle(scheme.surfaceContainer, radius)
        drawCircle(scheme.outlineVariant, radius, style = Stroke(1.dp.toPx()))
        drawCircle(scheme.outlineVariant, radius * 0.57f, style = Stroke(1.dp.toPx()))
        for (i in 0 until 72) {
            val angle = i * Math.PI / 36
            val v = Offset(sin(angle).toFloat(), -cos(angle).toFloat())
            val major = i % 6 == 0
            drawLine(if (major) scheme.primary else scheme.outlineVariant,
                center + v * radius * (if (major) 0.85f else 0.90f), center + v * radius * 0.96f,
                strokeWidth = (if (major) 2.dp else 1.dp).toPx())
        }
        labels.forEachIndexed { index, layout ->
            val angle = index * Math.PI / 2
            val anchor = center + Offset(sin(angle).toFloat(), -cos(angle).toFloat()) * radius * 0.72f
            drawText(layout, topLeft = anchor - Offset(layout.size.width / 2f, layout.size.height / 2f))
        }
        if (degrees != null) rotate(-degrees.toFloat()) {
            val tip = radius * 0.49f
            val wing = radius * 0.12f
            val upper = Path().apply {
                moveTo(center.x, center.y - tip)
                lineTo(center.x - wing, center.y)
                lineTo(center.x + wing, center.y)
                close()
            }
            val lower = Path().apply {
                moveTo(center.x, center.y + tip)
                lineTo(center.x - wing, center.y)
                lineTo(center.x + wing, center.y)
                close()
            }
            drawPath(lower, scheme.outline)
            drawPath(upper, scheme.primary)
        }
        drawCircle(scheme.outline, 3.dp.toPx())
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
    LaunchedEffect(owner) {
        owner.lifecycle.currentStateFlow.collect {
            if (!it.isAtLeast(Lifecycle.State.STARTED)) {
                request?.cancel()
                pending = false
                result = null
            }
        }
    }
    val permissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        when {
            grants[fine] == true -> locate(true)
            grants[coarse] == true -> locate(false)
            else -> result = Position.Denied
        }
    }
    Heading("Coordenadas")
    Text("El GPS puede tardar y perder señal en interiores. La consulta no guarda ni envía tu posición.")
    OutlinedButton(enabled = !pending, onClick = {
        when {
            context.checkSelfPermission(fine) == PackageManager.PERMISSION_GRANTED -> locate(true)
            context.checkSelfPermission(coarse) == PackageManager.PERMISSION_GRANTED -> locate(false)
            else -> permissions.launch(arrayOf(fine, coarse))
        }
    }) { Text(if (pending) "Buscando posición…" else "Consultar posición") }
    when (val value = result) {
        is Position.Fixed -> {
            val location = value.location
            val latitude = String.format(Locale.ROOT, "%.5f", location.latitude)
            val longitude = String.format(Locale.ROOT, "%.5f", location.longitude)
            var copied by remember(location) { mutableStateOf(false) }
            var age by remember(location) { mutableLongStateOf(0L) }
            LaunchedEffect(location) {
                while (true) {
                    age = ((SystemClock.elapsedRealtimeNanos() - location.elapsedRealtimeNanos) / 1_000_000_000).coerceAtLeast(0)
                    kotlinx.coroutines.delay(1000)
                }
            }
            Plate {
                Text("Latitud", style = MaterialTheme.typography.labelLarge)
                Text(latitude, style = InstrumentText)
                HorizontalDivider()
                Text("Longitud", style = MaterialTheme.typography.labelLarge)
                Text(longitude, style = InstrumentText)
                Text(if (location.hasAccuracy()) "Precisión estimada ±${location.accuracy.roundToInt()} m"
                    else "Precisión no informada")
                Text("Antigüedad de lectura ${age} s")
                OutlinedButton(onClick = {
                    context.getSystemService(ClipboardManager::class.java)?.let { clipboard ->
                        val clip = ClipData.newPlainText("Coordenadas", "$latitude, $longitude")
                        clip.description.extras = android.os.PersistableBundle().apply {
                            putBoolean("android.content.extra.IS_SENSITIVE", true)
                        }
                        clipboard.setPrimaryClip(clip)
                        copied = true
                    }
                }) { Text(if (copied) "Coordenadas copiadas" else "Copiar coordenadas") }
            }
        }
        Position.Denied -> Text("Permiso denegado. Puedes concederlo desde los ajustes de Android.")
        Position.Disabled -> Text("Activa la ubicación en los ajustes de Android.")
        Position.Missing -> Text("No hay un proveedor de ubicación compatible con el permiso concedido.")
        Position.Timeout -> Text("Sin lectura tras 20 segundos. Puedes volver a intentarlo.")
        Position.Error -> Text("No se pudo consultar la ubicación.")
        null -> Plate {
            FieldIcon("pin")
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
    Heading("Linterna")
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
