package com.example.pw20.data

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.sqrt

data class DualSensorSnapshot(
    val accelX: Float = 0f,
    val accelY: Float = 0f,
    val accelZ: Float = 9.81f,
    val totalAccel: Float = 9.81f,
    val gyroX: Float = 0f,
    val gyroY: Float = 0f,
    val gyroZ: Float = 0f,
    val angularSpeed: Float = 0f
)

/**
 * Джерело реальних сенсорів (акселерометр + гіроскоп) для моніторингу
 * механічної стійкості та кутових коливань обладнання підстанції.
 */
class DualSensorSource(context: Context) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyro = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private val _snapshot = MutableStateFlow(DualSensorSnapshot())
    val snapshot: StateFlow<DualSensorSnapshot> = _snapshot.asStateFlow()

    fun start() {
        accel?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
        gyro?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        val cur = _snapshot.value
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                val x = event.values[0]; val y = event.values[1]; val z = event.values[2]
                val total = sqrt(x * x + y * y + z * z)
                if (!total.isFinite()) return
                _snapshot.value = cur.copy(accelX = x, accelY = y, accelZ = z, totalAccel = total)
            }
            Sensor.TYPE_GYROSCOPE -> {
                val gx = event.values[0]; val gy = event.values[1]; val gz = event.values[2]
                val speed = sqrt(gx * gx + gy * gy + gz * gz)
                if (!speed.isFinite()) return
                _snapshot.value = cur.copy(gyroX = gx, gyroY = gy, gyroZ = gz, angularSpeed = speed)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    fun applyEmulatorTilt(ax: Float, ay: Float, gz: Float) {
        val total = sqrt(ax * ax + ay * ay + 9.81f * 9.81f)
        _snapshot.value = _snapshot.value.copy(
            accelX = ax,
            accelY = ay,
            totalAccel = total,
            gyroZ = gz,
            angularSpeed = kotlin.math.abs(gz)
        )
    }
}