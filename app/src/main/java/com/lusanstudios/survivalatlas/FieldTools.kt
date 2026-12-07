package com.lusanstudios.survivalatlas

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Looper
import android.os.SystemClock
import android.view.Surface
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.math.roundToInt

internal interface FieldHardware {
    fun heading(update: (Int?, Boolean) -> Unit): AutoCloseable?
    suspend fun position(): Location?
    fun flashAvailable(): Boolean
    fun setTorch(enabled: Boolean)
}

internal class AndroidFieldHardware(private val context: Context) : FieldHardware {
    override fun heading(update: (Int?, Boolean) -> Unit): AutoCloseable? {
        val manager = context.getSystemService(SensorManager::class.java)
        val sensor = manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) ?: return null
        val listener = object : SensorEventListener {
            private var reliable = true
            private val matrix = FloatArray(9)
            private val remapped = FloatArray(9)
            private val angles = FloatArray(3)

            @Suppress("DEPRECATION")
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(matrix, event.values)
                val screen = context.getSystemService(WindowManager::class.java).defaultDisplay.rotation
                val (x, y) = when (screen) {
                    Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                    Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                    Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                    else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                }
                SensorManager.remapCoordinateSystem(matrix, x, y, remapped)
                SensorManager.getOrientation(remapped, angles)
                val heading = Math.toDegrees(angles[0].toDouble()).roundToInt().mod(360)
                update(heading, reliable)
            }

            override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
                reliable = accuracy >= SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM
                if (!reliable) update(null, false)
            }
        }
        if (!manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)) return null
        return AutoCloseable { manager.unregisterListener(listener) }
    }

    @SuppressLint("MissingPermission")
    override suspend fun position(): Location? {
        val manager = context.getSystemService(LocationManager::class.java)
        val fine = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fine && !coarse) throw SecurityException()
        val provider = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER).firstOrNull {
            (fine || it != LocationManager.GPS_PROVIDER) && it in manager.allProviders && manager.isProviderEnabled(it)
        } ?: throw IllegalStateException("Ubicación desactivada o proveedor no disponible.")
        return withTimeoutOrNull(25_000) {
            suspendCancellableCoroutine { continuation ->
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        manager.removeUpdates(this)
                        if (continuation.isActive) continuation.resume(location)
                    }
                    override fun onProviderDisabled(provider: String) {
                        manager.removeUpdates(this)
                        if (continuation.isActive) continuation.resume(null)
                    }
                    override fun onProviderEnabled(provider: String) = Unit
                    @Deprecated("Compatibilidad con Android 8")
                    override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) = Unit
                }
                manager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
                continuation.invokeOnCancellation { manager.removeUpdates(listener) }
            }
        }
    }

    private val cameras = context.getSystemService(CameraManager::class.java)
    private fun flashId() = cameras.cameraIdList.firstOrNull {
        cameras.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
    }
    override fun flashAvailable() = flashId() != null
    override fun setTorch(enabled: Boolean) {
        val id = flashId() ?: error("El dispositivo no tiene flash disponible.")
        cameras.setTorchMode(id, enabled)
    }
}

@Composable
private fun hardware(): FieldHardware {
    val context = LocalContext.current
    return remember(context) { AndroidFieldHardware(context) }
}

@Composable
internal fun ToolIndex(open: (String) -> Unit) {
    FieldList {
        item { Heading("Instrumentos") }
        listOf("Brújula" to "Rumbo magnético", "Posición" to "Coordenadas y precisión",
            "Linterna" to "Flash del dispositivo", "Lista de equipo" to "Comprobaciones antes de salir").forEach { (name, description) ->
            item {
                ElevatedCard(onClick = { open(name) }, modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp)) {
                    Column(Modifier.padding(16.dp)) { Heading(name); Text(description) }
                }
            }
        }
        item { EmergencyButton { open("Emergencias") } }
    }
}

@Composable
internal fun EmergencyButton(open: () -> Unit) {
    OutlinedButton(onClick = open, colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        modifier = Modifier.heightIn(min = 48.dp)) { Text("Emergencias") }
}

@Composable
internal fun CompassScreen() {
    val hardware = hardware()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var bearing by remember { mutableStateOf<Int?>(null) }
    var message by remember { mutableStateOf("Esperando lectura del sensor…") }
    DisposableEffect(hardware, lifecycle) {
        var subscription: AutoCloseable? = null
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    subscription = runCatching {
                        hardware.heading { value, reliable ->
                            bearing = value
                            message = if (reliable) "Norte magnético" else "Precisión baja. Aléjate de metal o imanes."
                        }
                    }.onFailure { message = "Error al iniciar el sensor." }
                        .onSuccess { if (it == null) message = "Sensor de orientación no disponible." }
                        .getOrNull()
                }
                Lifecycle.Event.ON_STOP -> {
                    subscription?.close()
                    subscription = null
                    bearing = null
                }
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer); subscription?.close() }
    }
    FieldList {
        item { Heading("Rumbo magnético") }
        bearing?.let { item { Text("$it°", style = MaterialTheme.typography.displayLarge) } }
        item { Text(message) }
        item { Text("Sostén el dispositivo en horizontal. Los objetos metálicos y los campos magnéticos afectan a la lectura.") }
    }
}

@Composable
private fun rememberPosition(): Pair<String, () -> Unit> {
    val hardware = hardware()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var fetching by remember { mutableStateOf(false) }
    var reading by remember { mutableStateOf<Location?>(null) }
    var message by remember { mutableStateOf("Sin lectura de ubicación.") }
    var age by remember { mutableLongStateOf(0) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.any { it }) {
            reading = null
            fetching = true
        } else message = "Permiso denegado. Puedes concederlo desde los ajustes del dispositivo."
    }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && fetching) {
                fetching = false
                message = "Consulta de ubicación interrumpida."
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(fetching) {
        if (fetching) {
            message = "Buscando una lectura de ubicación…"
            try {
                reading = hardware.position()
                message = if (reading == null) "Sin señal o lectura disponible. Prueba en un espacio abierto." else ""
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: SecurityException) {
                message = "Permiso de ubicación denegado."
            } catch (unavailable: IllegalStateException) {
                message = unavailable.message ?: "Ubicación no disponible."
            } catch (_: Exception) {
                message = "Error al consultar la ubicación."
            }
            fetching = false
        }
    }
    LaunchedEffect(reading) {
        val fix = reading ?: return@LaunchedEffect
        while (true) {
            age = ((SystemClock.elapsedRealtimeNanos() - fix.elapsedRealtimeNanos) / 1_000_000_000L).coerceAtLeast(0)
            delay(1_000)
        }
    }
    val result = reading?.let {
        val coordinates = String.format(Locale.US, "%.5f, %.5f", it.latitude, it.longitude)
        val precision = if (it.hasAccuracy()) "Precisión ±${it.accuracy.roundToInt()} m" else "Precisión no disponible"
        "$coordinates\n$precision · Lectura de hace $age s"
    } ?: message
    return result to {
        if (!fetching) permission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }
}

@Composable
internal fun PositionScreen() {
    val (message, locate) = rememberPosition()
    FieldList {
        item { Heading("Coordenadas") }
        item { Text(message) }
        item { Button(onClick = locate) { Text("Consultar posición") } }
        item { Text("La lectura puede tardar sin red y resultar imprecisa en interiores. Las coordenadas solo se muestran en esta pantalla.") }
    }
}

@Composable
internal fun EmergencyScreen() {
    val (position, locate) = rememberPosition()
    val context = LocalContext.current
    var dialError by remember { mutableStateOf(false) }
    FieldList {
        item { Heading("Emergencias en España y la UE") }
        item { Text("Si necesitas asistencia inmediata, usa el número de emergencias correspondiente a tu ubicación.") }
        item {
            Button(onClick = {
                dialError = runCatching {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:112")))
                }.isFailure
            }) { Text("Abrir marcador · 112") }
        }
        if (dialError) item { Text("El marcador del sistema no está disponible en este dispositivo.") }
        item { Text("El marcador te permite iniciar la llamada. Las coordenadas se muestran para que puedas leerlas.") }
        item { Heading("Tu posición") }
        item { Text(position) }
        item { OutlinedButton(onClick = locate) { Text("Consultar coordenadas") } }
    }
}

@Composable
internal fun TorchScreen() {
    val hardware = hardware()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val available = remember(hardware) { runCatching { hardware.flashAvailable() } }
    var enabled by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    DisposableEffect(hardware, lifecycle) {
        fun turnOff() {
            if (enabled) runCatching { hardware.setTorch(false) }.onSuccess { enabled = false }.onFailure { error = true }
        }
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_STOP) turnOff() }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer); turnOff() }
    }
    FieldList {
        item { Heading("Flash del dispositivo") }
        item {
            if (available.getOrDefault(false)) {
                Button(onClick = {
                    error = runCatching { hardware.setTorch(!enabled) }.onSuccess { enabled = !enabled }.isFailure
                }) { Text(if (enabled) "Apagar linterna" else "Encender linterna") }
            } else Text(if (available.isFailure) "Error al consultar el flash." else "Flash no disponible.")
        }
        if (error) item { Text("No se pudo cambiar el estado del flash. Comprueba si otra aplicación lo está usando.") }
        item { Text("El flash consume batería y puede dejar de estar disponible si otra aplicación usa la cámara.") }
    }
}

@Composable
internal fun KitScreen(model: AtlasModel) {
    val kit by model.kit.collectAsStateWithLifecycle()
    val points = linkedMapOf("water" to "Agua potable", "map" to "Itinerario disponible sin conexión",
        "light" to "Luz de repuesto", "layer" to "Capa de abrigo", "phone" to "Teléfono cargado")
    FieldList {
        item { Heading("Antes de salir") }
        points.forEach { (id, label) ->
            item { ToggleRow(label, id in kit) { model.setKit(id, it) } }
        }
    }
}
