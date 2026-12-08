package com.lusanstudios.survivalatlas.core

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

internal data class PressureReading(val hpa: Double, val timestampNanos: Long)

internal class PressureSensor(context: Context) {
    private val manager = context.getSystemService(SensorManager::class.java)
    private val sensor = manager?.getDefaultSensor(Sensor.TYPE_PRESSURE)
    val available: Boolean get() = sensor != null

    fun readings() = callbackFlow {
        val service = checkNotNull(manager)
        val hardware = checkNotNull(sensor)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val hpa = event.values.firstOrNull()?.toDouble()
                trySend(hpa?.takeIf(::validPressure)?.let { PressureReading(it, event.timestamp) })
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        check(service.registerListener(listener, hardware, SensorManager.SENSOR_DELAY_NORMAL))
        awaitClose { service.unregisterListener(listener) }
    }
}
