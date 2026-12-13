
package com.example.smartsubstation.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.sqrt

data class SubstationSensorData(
    val vibration: Float? = null,
    val light: Float? = null
)

class SubstationSensorManager(context: Context) : SensorEventListener {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val accelerometer =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val lightSensor =
        sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

    private val _sensorData = MutableStateFlow(SubstationSensorData())
    val sensorData: StateFlow<SubstationSensorData> =
        _sensorData.asStateFlow()

    fun startListening() {
        accelerometer?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }

        lightSensor?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }
    }

    fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val vibration = sqrt(x * x + y * y)

                _sensorData.value = _sensorData.value.copy(
                    vibration = vibration
                )
            }

            Sensor.TYPE_LIGHT -> {
                _sensorData.value = _sensorData.value.copy(
                    light = event.values[0]
                )
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Зміна точності датчика.
    }

    fun isAccelerometerAvailable(): Boolean = accelerometer != null

    fun isLightSensorAvailable(): Boolean = lightSensor != null
}
