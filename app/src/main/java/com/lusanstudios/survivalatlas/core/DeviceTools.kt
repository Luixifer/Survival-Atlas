package com.lusanstudios.survivalatlas.core

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withTimeoutOrNull

class Compass(context: Context) {
    data class Reading(val degrees: Double, val accuracy: String, val reliable: Boolean,
        val mediumOrHigh: Boolean = false, val faceUpCosine: Double = 0.0, val timestampNanos: Long = 0L)
    private val manager = context.getSystemService(SensorManager::class.java)
    private val sensor = manager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val windows = context.getSystemService(android.view.WindowManager::class.java)

    @Suppress("DEPRECATION")
    private fun screenRotation(): Int = windows?.defaultDisplay?.rotation ?: android.view.Surface.ROTATION_0
    val available get() = sensor != null

    fun headings() = callbackFlow {
        val hardware = checkNotNull(sensor)
        val service = checkNotNull(manager)
        val rotation = FloatArray(9)
        val orientation = FloatArray(3)
        val screenMatrix = FloatArray(9)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(rotation, event.values)
                val (x, y) = when (screenRotation()) {
                    android.view.Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                    android.view.Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                    android.view.Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                    else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                }
                if (!SensorManager.remapCoordinateSystem(rotation, x, y, screenMatrix)) return
                SensorManager.getOrientation(screenMatrix, orientation)
                val azimuth = Math.toDegrees(orientation[0].toDouble())
                val accuracy = when (event.accuracy) {
                    SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "Precisión alta según el sensor"
                    SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "Precisión media según el sensor"
                    SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "Precisión baja según el sensor"
                    SensorManager.SENSOR_STATUS_UNRELIABLE -> "Lectura poco fiable"
                    else -> "Precisión no informada"
                }
                if (azimuth.isFinite()) trySend(Reading(normalizeHeading(azimuth), accuracy,
                    event.accuracy != SensorManager.SENSOR_STATUS_UNRELIABLE,
                    event.accuracy == SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM || event.accuracy == SensorManager.SENSOR_STATUS_ACCURACY_HIGH,
                    screenMatrix[8].toDouble(), event.timestamp))
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        check(service.registerListener(listener, hardware, SensorManager.SENSOR_DELAY_UI))
        awaitClose { service.unregisterListener(listener) }
    }
}

sealed interface Position {
    data class Fixed(val location: Location, val precisePermission: Boolean) : Position
    data object Disabled : Position
    data object Missing : Position
    data object Timeout : Position
    data object Denied : Position
    data object Error : Position
}

class Coordinates(context: Context) {
    private val manager = context.getSystemService(LocationManager::class.java)

    @SuppressLint("MissingPermission")
    suspend fun read(precise: Boolean): Position {
        val service = manager ?: return Position.Missing
        val providers = if (precise) listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            else listOf(LocationManager.NETWORK_PROVIDER)
        val supported = providers.filter { it in service.allProviders }
        if (supported.isEmpty()) return Position.Missing
        val provider = supported.firstOrNull(service::isProviderEnabled) ?: return Position.Disabled
        return try {
            withTimeoutOrNull(20_000) {
                kotlinx.coroutines.suspendCancellableCoroutine { result ->
                    val listener = object : LocationListener {
                        override fun onLocationChanged(location: Location) {
                            if (result.isActive) result.resumeWith(Result.success(Position.Fixed(location, precise)))
                            service.removeUpdates(this)
                        }
                        override fun onProviderDisabled(provider: String) {
                            if (result.isActive) result.resumeWith(Result.success(Position.Disabled))
                            service.removeUpdates(this)
                        }
                        override fun onProviderEnabled(provider: String) = Unit
                        @Deprecated("Legacy listener callback")
                        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                    }
                    service.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
                    result.invokeOnCancellation { service.removeUpdates(listener) }
                }
            } ?: Position.Timeout
        } catch (_: SecurityException) {
            Position.Denied
        } catch (_: IllegalArgumentException) {
            Position.Error
        } catch (_: IllegalStateException) {
            Position.Error
        }
    }
}

class Torch(context: Context) {
    private val manager = context.getSystemService(CameraManager::class.java)
    fun findFlash(): String? {
        val service = manager ?: return null
        return service.cameraIdList.firstOrNull { id ->
            service.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
    }
    fun set(id: String, on: Boolean) { checkNotNull(manager).setTorchMode(id, on) }

    fun states(id: String) = callbackFlow {
        val service = checkNotNull(manager)
        val callback = object : CameraManager.TorchCallback() {
            override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                if (cameraId == id) trySend(enabled)
            }
            override fun onTorchModeUnavailable(cameraId: String) {
                if (cameraId == id) trySend(null)
            }
        }
        service.registerTorchCallback(callback, android.os.Handler(Looper.getMainLooper()))
        awaitClose { service.unregisterTorchCallback(callback) }
    }
}
