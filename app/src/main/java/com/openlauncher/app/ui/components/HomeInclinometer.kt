package com.openlauncher.app.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlauncher.app.util.LocationData
import kotlin.math.atan2
import kotlin.math.pow
import kotlin.math.sqrt

@Composable
fun HomeInclinometer(
    location: LocationData?,
    metric: Boolean,
    accent: Color,
    isDayMode: Boolean,
    modifier: Modifier = Modifier
) {
    val iconTint = if (isDayMode) Color(0xFF333333) else accent.copy(alpha = 0.72f)
    val textColor = if (isDayMode) Color(0xFF555555) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.52f)
    val context = LocalContext.current

    var rollDeg by remember { mutableFloatStateOf(0f) }
    var pitchDeg by remember { mutableFloatStateOf(0f) }
    val gravBuf = remember { FloatArray(3) { 0f } }
    var hasSensor by remember { mutableStateOf(false) }

    var lastLoc by remember { mutableStateOf<LocationData?>(null) }
    var gpsPitch by remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                hasSensor = true
                val alpha = 0.12f
                gravBuf[0] = alpha * event.values[0] + (1f - alpha) * gravBuf[0]
                gravBuf[1] = alpha * event.values[1] + (1f - alpha) * gravBuf[1]
                gravBuf[2] = alpha * event.values[2] + (1f - alpha) * gravBuf[2]
                rollDeg = Math.toDegrees(atan2(gravBuf[1].toDouble(), gravBuf[2].toDouble())).toFloat()
                pitchDeg = Math.toDegrees(
                    atan2(
                        -gravBuf[0].toDouble(),
                        sqrt(gravBuf[1].toDouble().pow(2) + gravBuf[2].toDouble().pow(2))
                    )
                ).toFloat()
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose { sensorManager.unregisterListener(listener) }
    }

    LaunchedEffect(location) {
        val newLoc = location ?: return@LaunchedEffect
        val oldLoc = lastLoc
        if (oldLoc != null && (oldLoc.latitude != newLoc.latitude || oldLoc.longitude != newLoc.longitude)) {
            val dist = FloatArray(1)
            runCatching {
                android.location.Location.distanceBetween(
                    oldLoc.latitude,
                    oldLoc.longitude,
                    newLoc.latitude,
                    newLoc.longitude,
                    dist
                )
                val distance = dist[0]
                val heightDiff = newLoc.altitude - oldLoc.altitude
                if (distance > 3f) {
                    val newPitchDeg = Math.toDegrees(atan2(heightDiff, distance.toDouble())).toFloat().coerceIn(-45f, 45f)
                    val alpha = 0.15f
                    gpsPitch = alpha * newPitchDeg + (1f - alpha) * gpsPitch
                    lastLoc = newLoc
                }
            }
        } else {
            lastLoc = newLoc
        }
    }

    val displayRoll = if (hasSensor) rollDeg else 0f
    val displayPitch = if (hasSensor) pitchDeg else gpsPitch

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.DirectionsCar,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer { rotationZ = displayRoll }
        )

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            InclinometerValue("ROLL:", "%.1f°".format(displayRoll), textColor)
            InclinometerValue("PITCH:", "%.1f°".format(displayPitch), textColor)
            InclinometerValue("ACC:", location?.let { formatAccuracy(it.accuracy, metric) } ?: "--", textColor)
        }
    }
}

@Composable
private fun InclinometerValue(
    label: String,
    value: String,
    color: Color
) {
    Text(
        text = "$label $value",
        color = color,
        fontSize = 7.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        maxLines = 1,
        textAlign = TextAlign.End
    )
}

private fun formatAccuracy(accuracy: Float, metric: Boolean): String =
    if (metric) "±%.0f M".format(accuracy) else "±%.0f FT".format(accuracy * METERS_TO_FEET)

private const val METERS_TO_FEET = 3.28084
