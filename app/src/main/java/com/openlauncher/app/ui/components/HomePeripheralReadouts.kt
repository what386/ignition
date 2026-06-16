package com.openlauncher.app.ui.components

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlauncher.app.model.WeatherState
import com.openlauncher.app.util.LocationData
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun HomePeripheralReadouts(
    weather: WeatherState?,
    location: LocationData?,
    metric: Boolean,
    textColor: Color,
    dimColor: Color,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val time = SimpleDateFormat("h:mm", Locale.getDefault()).format(Date()).uppercase(Locale.getDefault())
    val date = SimpleDateFormat("EEE  MMM d", Locale.getDefault()).format(Date()).uppercase(Locale.getDefault())

    var systemTelemetry by remember { mutableStateOf(SystemTelemetrySnapshot()) }
    var previousCpuTimes by remember { mutableStateOf<CpuTimes?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            val result = withContext(Dispatchers.IO) {
                readSystemTelemetry(context.applicationContext, previousCpuTimes)
            }
            previousCpuTimes = result.cpuTimes
            systemTelemetry = result.snapshot
            delay(2500)
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            ReadoutText(
                label = "WEATHER",
                value = weather?.let { "${it.temperatureDisplay(metric)}  ${it.conditionLabel.uppercase()}" } ?: "--",
                textColor = textColor,
                dimColor = dimColor,
                horizontalAlignment = Alignment.End,
                textAlign = TextAlign.End
            )
            ReadoutText(
                label = "GPS ACC",
                value = formatAccuracy(location, metric),
                textColor = textColor,
                dimColor = dimColor,
                horizontalAlignment = Alignment.End,
                textAlign = TextAlign.End
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            StatusPair(
                label = "CPU",
                value = systemTelemetry.cpuPercent?.let { "%.0f%%".format(it) } ?: "--",
                textColor = textColor,
                dimColor = dimColor
            )
            StatusPair(
                label = "TEMP",
                value = formatTemperature(systemTelemetry.cpuTempCelsius, metric),
                textColor = textColor,
                dimColor = dimColor
            )
            StatusPair(
                label = "RAM",
                value = systemTelemetry.ramUsedGb?.let { used ->
                    systemTelemetry.ramTotalGb?.let { total -> "%.1f/%.1fG".format(used, total) } ?: "%.1fG".format(used)
                } ?: "--",
                textColor = textColor,
                dimColor = dimColor
            )
            StatusPair(
                label = "STORAGE",
                value = systemTelemetry.storageUsedPercent?.let { "%.0f%%".format(it) } ?: "--",
                textColor = textColor,
                dimColor = dimColor
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(date, color = dimColor, fontSize = 7.sp, letterSpacing = 1.6.sp, textAlign = TextAlign.End)
            Text(time, color = textColor, fontSize = 18.sp, letterSpacing = 1.sp, textAlign = TextAlign.End)
        }
    }
}

@Composable
private fun ReadoutText(
    label: String,
    value: String,
    textColor: Color,
    dimColor: Color,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    textAlign: TextAlign = TextAlign.Start
) {
    Column(
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(label, color = dimColor, fontSize = 7.sp, letterSpacing = 1.6.sp, textAlign = textAlign)
        Text(value, color = textColor, fontSize = 13.sp, letterSpacing = 0.8.sp, textAlign = textAlign)
    }
}

@Composable
private fun StatusPair(
    label: String,
    value: String,
    textColor: Color,
    dimColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(label, color = dimColor, fontSize = 7.sp, letterSpacing = 1.4.sp)
        Text(value, color = textColor, fontSize = 12.sp, letterSpacing = 0.7.sp, textAlign = TextAlign.End)
    }
}

private data class SystemTelemetrySnapshot(
    val cpuPercent: Float? = null,
    val cpuTempCelsius: Float? = null,
    val ramUsedGb: Double? = null,
    val ramTotalGb: Double? = null,
    val storageUsedPercent: Float? = null
)

private data class CpuTimes(
    val idle: Long,
    val total: Long
)

private data class SystemTelemetryResult(
    val snapshot: SystemTelemetrySnapshot,
    val cpuTimes: CpuTimes?
)

private fun readSystemTelemetry(context: Context, previousCpuTimes: CpuTimes?): SystemTelemetryResult {
    val cpuTimes = readCpuTimes()
    val cpuPercent = if (previousCpuTimes != null && cpuTimes != null) {
        val totalDelta = cpuTimes.total - previousCpuTimes.total
        val idleDelta = cpuTimes.idle - previousCpuTimes.idle
        if (totalDelta > 0) {
            (((totalDelta - idleDelta).toFloat() / totalDelta.toFloat()) * 100f).coerceIn(0f, 100f)
        } else {
            null
        }
    } else {
        null
    }
    val ram = readRamUsage(context)

    return SystemTelemetryResult(
        snapshot = SystemTelemetrySnapshot(
            cpuPercent = cpuPercent,
            cpuTempCelsius = readCpuTempCelsius(context),
            ramUsedGb = ram?.first,
            ramTotalGb = ram?.second,
            storageUsedPercent = readStorageUsedPercent()
        ),
        cpuTimes = cpuTimes ?: previousCpuTimes
    )
}

private fun readCpuTimes(): CpuTimes? {
    return try {
        val line = File("/proc/stat").useLines { lines -> lines.firstOrNull { it.startsWith("cpu ") } } ?: return null
        val values = line.trim().split("\\s+".toRegex()).drop(1).mapNotNull { it.toLongOrNull() }
        if (values.size < 4) return null
        val user = values.getOrElse(0) { 0L }
        val nice = values.getOrElse(1) { 0L }
        val system = values.getOrElse(2) { 0L }
        val idle = values.getOrElse(3) { 0L }
        val ioWait = values.getOrElse(4) { 0L }
        val irq = values.getOrElse(5) { 0L }
        val softIrq = values.getOrElse(6) { 0L }
        val steal = values.getOrElse(7) { 0L }
        val idleAll = idle + ioWait
        val active = user + nice + system + irq + softIrq + steal
        CpuTimes(idle = idleAll, total = active + idleAll)
    } catch (_: Exception) {
        null
    }
}

private fun readRamUsage(context: Context): Pair<Double, Double>? {
    return try {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memInfo)
        val totalGb = memInfo.totalMem.toDouble() / BYTES_PER_GB
        val usedGb = (memInfo.totalMem - memInfo.availMem).toDouble() / BYTES_PER_GB
        usedGb to totalGb
    } catch (_: Exception) {
        null
    }
}

private fun readStorageUsedPercent(): Float? {
    return try {
        val stats = StatFs(Environment.getDataDirectory().path)
        val total = stats.blockCountLong * stats.blockSizeLong
        val available = stats.availableBlocksLong * stats.blockSizeLong
        if (total <= 0L) null else (((total - available).toFloat() / total.toFloat()) * 100f).coerceIn(0f, 100f)
    } catch (_: Exception) {
        null
    }
}

private fun readCpuTempCelsius(context: Context): Float? {
    val paths = listOf(
        "/sys/class/thermal/thermal_zone0/temp",
        "/sys/class/thermal/thermal_zone1/temp",
        "/sys/devices/virtual/thermal/thermal_zone0/temp",
        "/sys/class/hwmon/hwmon0/device/temp1_input"
    )
    for (path in paths) {
        try {
            val file = File(path)
            if (file.exists() && file.canRead()) {
                var temp = file.readText().trim().toFloatOrNull() ?: continue
                if (temp > 1000f) temp /= 1000f
                if (temp in 10f..150f) return temp
            }
        } catch (_: Exception) {
        }
    }

    return try {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val rawTemp = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        if (rawTemp > 0) rawTemp / 10f else null
    } catch (_: Exception) {
        null
    }
}

private fun formatAccuracy(location: LocationData?, metric: Boolean): String {
    val accuracy = location?.accuracy ?: return "--"
    return if (metric) "±%.0f M".format(accuracy) else "±%.0f FT".format(accuracy * METERS_TO_FEET)
}

private fun formatTemperature(celsius: Float?, metric: Boolean): String {
    val value = celsius ?: return "--"
    return if (metric) "%.0f°C".format(value) else "%.0f°F".format(value * 9f / 5f + 32f)
}

private const val BYTES_PER_GB = 1024.0 * 1024.0 * 1024.0
private const val METERS_TO_FEET = 3.28084
