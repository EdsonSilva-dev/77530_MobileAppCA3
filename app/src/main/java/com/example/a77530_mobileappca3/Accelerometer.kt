package com.example.a77530_mobileappca3

import android.hardware.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.sqrt

data class Reading(val x: Double, val y: Double, val z: Double) {
    val magnitude = sqrt(x*x + y*y + z*z)
}

@Composable
fun SensorScreen(values: MutableList<Double>? = null) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var reading by remember { mutableStateOf<Reading?>(null) }
    var status by remember { mutableStateOf("Paused") }
    DisposableEffect(lifecycle, context) {
        val manager = context.getSystemService(SensorManager::class.java)
        val sensor = manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        var active = false
        val listener = object : SensorEventListener {
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            override fun onSensorChanged(event: SensorEvent) {
                if (!active) return
                val v = event.values
                val sample = Reading(v[0].toDouble(), v[1].toDouble(), v[2].toDouble())
                if (sample.magnitude.isFinite()) reading = sample
            }
        }
        fun stop() {
            active = false
            manager?.unregisterListener(listener)
            reading = null
            status = "Paused"
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    active = sensor != null && manager?.registerListener(
                        listener, sensor, SensorManager.SENSOR_DELAY_UI
                    ) == true
                    status = if (active) "Waiting for a reading…" else "Accelerometer unavailable."
                }
                Lifecycle.Event.ON_PAUSE -> stop()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            stop()
        }
    }
    val current = reading
    if (current == null) Text(status)
    else {
        Text("Magnitude: ${current.magnitude.formatted()} m/s²")
        if (values == null) Text("X: ${current.x.formatted()} m/s²\nY: ${current.y.formatted()} m/s²\nZ: ${current.z.formatted()} m/s²")
    }
    if (values != null) {
        var average by remember { mutableStateOf(values.takeIf { it.isNotEmpty() }?.average()) }
        Action("Capture Value", current != null) {
            current?.let {
                values.add(it.magnitude)
                average = values.average()
            }
        }
        Action("Calculate Average", values.isNotEmpty()) { average = values.average() }
        Action("Clear Values") {
            values.clear()
            average = null
        }
        Text("Captured: ${values.size}")
        Text("Average: " + (average?.let { "${it.formatted()} m/s²" } ?: "—"))
        LazyColumn {
            itemsIndexed(values) { index, value ->
                Text("${index + 1}. ${value.formatted()} m/s²")
            }
        }
    } else Text("The accelerometer includes gravity. At rest, the magnitude can be close to 9.81 m/s².")
}
