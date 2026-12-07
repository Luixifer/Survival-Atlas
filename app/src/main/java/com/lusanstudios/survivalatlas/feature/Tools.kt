package com.lusanstudios.survivalatlas.feature

import android.Manifest
import android.content.ActivityNotFoundException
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
import androidx.compose.ui.semantics.Role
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
internal fun EmergencyPage() {
    val context = LocalContext.current
    var error by remember { mutableStateOf(false) }
    Page {
        Heading("Emergencias")
        Text("En España y la Unión Europea, usa el 112. En otros lugares, consulta el número de emergencias local.")
        Button(onClick = {
            error = !openSystemIntent(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:112")))
        }) { Text("Abrir marcador con 112") }
        Text("El marcador te permite decidir si llamas. Puedes leer tus coordenadas al operador.")
        if (error) Text("Este dispositivo no dispone de un marcador accesible.")
        HorizontalDivider()
        LocationPanel()
    }
}

@Composable
internal fun ToolsPage(settings: Settings, check: (String, Boolean) -> Unit, emergency: () -> Unit) {
    Page {
        Heading("Herramientas")
        OutlinedButton(onClick = emergency) { Text("Emergencias") }
        CompassPanel()
        HorizontalDivider()
        LocationPanel()
        HorizontalDivider()
        TorchPanel()
        HorizontalDivider()
        Heading("Equipo para una salida de día")
        Library.checklistItems.forEach { item ->
            val checked = item in settings.checklist
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .toggleable(checked, role = Role.Checkbox, onValueChange = { check(item, it) }),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked, onCheckedChange = null)
                Text(item)
            }
        }
    }
}

@Composable
private fun CompassPanel() {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val compass = remember(context) { Compass(context) }
    var heading by remember { mutableStateOf<Double?>(null) }
    var active by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    Heading("Brújula")
    Text("Norte magnético. El metal y los equipos electrónicos pueden alterar la lectura.")
    if (!compass.available) {
        Text("No hay un sensor de orientación compatible.")
        return
    }
    LaunchedEffect(owner, active) {
        if (active) owner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            heading = null
            compass.headings().catch { failed = true }.collect { heading = it }
        }
    }
    OutlinedButton(onClick = {
        heading = null
        failed = false
        active = !active
    }) { Text(if (active) "Detener brújula" else "Activar brújula") }
    if (active) {
        val value = heading
        Text(when {
            failed -> "No se pudo iniciar el sensor."
            value != null -> "${value.roundToInt() % 360}° magnéticos"
            else -> "Esperando lectura del sensor…"
        })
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
            Text(String.format(Locale.ROOT, "%.5f, %.5f", location.latitude, location.longitude))
            if (location.hasAccuracy()) Text("Precisión estimada ±${location.accuracy.roundToInt()} m")
            var age by remember(location) { mutableLongStateOf(0L) }
            LaunchedEffect(location) {
                while (true) {
                    age = ((SystemClock.elapsedRealtimeNanos() - location.elapsedRealtimeNanos) / 1_000_000_000).coerceAtLeast(0)
                    kotlinx.coroutines.delay(1000)
                }
            }
            Text("Antigüedad de lectura ${age} s")
        }
        Position.Denied -> Text("Permiso denegado. Puedes concederlo desde los ajustes de Android.")
        Position.Disabled -> Text("Activa la ubicación en los ajustes de Android.")
        Position.Missing -> Text("No hay un proveedor de ubicación compatible con el permiso concedido.")
        Position.Timeout -> Text("Sin lectura tras 20 segundos. Puedes volver a intentarlo.")
        Position.Error -> Text("No se pudo consultar la ubicación.")
        null -> Unit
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
    when {
        hardware.isFailure -> Text("No se pudo consultar el flash.")
        id == null -> Text("Este dispositivo no tiene flash disponible.")
        else -> {
            if (enabled == null) Text("El flash no está disponible en este momento.")
            OutlinedButton(enabled = enabled != null, onClick = {
                try {
                    val next = enabled != true
                    torch.set(id, next)
                    owned = next
                    error = false
                } catch (_: Exception) {
                    error = true
                }
            }) { Text(if (enabled == true) "Apagar linterna" else "Encender linterna") }
            if (error) Text("No se pudo cambiar el estado del flash.")
        }
    }
}
