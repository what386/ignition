package com.openlauncher.app.ui.widget

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlauncher.app.util.LocationData
import kotlinx.coroutines.delay

@Composable
fun TripTrackerWidget(
    location: LocationData?,
    isMetric: Boolean,
    accent: Color,
    isDayMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    // Master design system colors aligned with Vitals, Compass, Clock, and Altimeter
    val displayColor = if (isDayMode) Color(0xFF111111) else androidx.compose.material3.MaterialTheme.colorScheme.onBackground
    val dimDisplayColor = if (isDayMode) Color(0xFF111111).copy(alpha = 0.08f) else androidx.compose.material3.MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f)

    val lcdBg = Color.Transparent

    val labelColor = if (isDayMode) Color(0xFF888888) else androidx.compose.material3.MaterialTheme.colorScheme.onBackground.copy(alpha = 0.30f)

    // Safety accents mapped elegantly to the dynamic accent color
    val activeAccent = accent
    val teRed = Color(0xFFFF2D55) // Still useful for Reset/Stopped indicator

    var isRunning by rememberSaveable { mutableStateOf(false) }
    var driveTimeSeconds by rememberSaveable { mutableLongStateOf(0L) }
    var idleTimeSeconds by rememberSaveable { mutableLongStateOf(0L) }
    var totalSpeedSum by rememberSaveable { mutableDoubleStateOf(0.0) }
    var movingSecondsCount by rememberSaveable { mutableLongStateOf(0L) }
    var tripDistanceMeters by rememberSaveable { mutableDoubleStateOf(0.0) }

    // The trip loop is keyed on isRunning only, so it must read location through
    // rememberUpdatedState — a plain parameter capture would freeze the GPS fix
    // at the moment tracking started and the trip would record nothing.
    val currentLocation by rememberUpdatedState(location)

    var activeMode by rememberSaveable { mutableStateOf("TRIP") } // "TRIP" or "0-100"

    // Accel Test state
    var accelState by rememberSaveable { mutableStateOf("READY") } // "READY", "RUNNING", "PAUSED", "COMPLETE"
    var accelStartTime by rememberSaveable { mutableLongStateOf(0L) }
    var accelEndTime by rememberSaveable { mutableLongStateOf(0L) }
    var accelPausedElapsedMs by rememberSaveable { mutableLongStateOf(0L) }
    var accelTimeDisplay by remember { mutableStateOf("0.00s") }
    var bestAccelTime by rememberSaveable { mutableStateOf<Float?>(null) }

    var simSpeed by remember { mutableFloatStateOf(0f) }
    var isSimulating by remember { mutableStateOf(false) }
    var accelPausedFromSimulation by rememberSaveable { mutableStateOf(false) }
    var resumeSimulation by remember { mutableStateOf(false) }

    val currentSpeedMps = location?.speedMps ?: 0f
    val useSimSpeed = isSimulating || (accelState == "PAUSED" && accelPausedFromSimulation)
    val speedDisplay = if (useSimSpeed) simSpeed else (if (isMetric) currentSpeedMps * 3.6f else currentSpeedMps * 2.23694f)
    val targetSpeed = if (isMetric) 100f else 60f
    val targetSpeedUnit = if (isMetric) "KM/H" else "MPH"

    // High precision stopwatch update loop
    LaunchedEffect(accelState, accelStartTime, accelPausedElapsedMs) {
        if (accelState == "RUNNING") {
            while (accelState == "RUNNING") {
                val elapsed = android.os.SystemClock.elapsedRealtime() - accelStartTime
                accelTimeDisplay = "%.2fs".format(elapsed / 1000f)
                delay(30)
            }
        } else if (accelState == "PAUSED") {
            accelTimeDisplay = "%.2fs".format(accelPausedElapsedMs / 1000f)
        } else if (accelState == "COMPLETE") {
            accelTimeDisplay = "%.2fs".format((accelEndTime - accelStartTime) / 1000f)
        } else {
            accelTimeDisplay = "0.00s"
        }
    }

    // GPS real-time speed run tracking
    LaunchedEffect(location, activeMode) {
        if (activeMode == "0-100" && !isSimulating) {
            val speed = location?.speedMps ?: 0f
            val speedDisplayVal = if (isMetric) speed * 3.6f else speed * 2.23694f

            if (accelState == "READY") {
                if (speedDisplayVal > 0.8f) { // start timer when vehicle moves above 0.8 km/h or mph
                    accelStartTime = android.os.SystemClock.elapsedRealtime()
                    accelPausedElapsedMs = 0L
                    accelPausedFromSimulation = false
                    accelState = "RUNNING"
                }
            } else if (accelState == "RUNNING") {
                if (speedDisplayVal >= targetSpeed) {
                    accelEndTime = android.os.SystemClock.elapsedRealtime()
                    accelState = "COMPLETE"
                    accelPausedElapsedMs = 0L
                    accelPausedFromSimulation = false
                    val finalTime = (accelEndTime - accelStartTime) / 1000f
                    bestAccelTime = if (bestAccelTime == null) finalTime else minOf(bestAccelTime!!, finalTime)
                }
            }
        }
    }

    // Playful local test simulation loop (triggers when tapping speed layout while READY)
    LaunchedEffect(isSimulating) {
        if (isSimulating) {
            val isResume = resumeSimulation
            resumeSimulation = false
            if (!isResume) {
                accelStartTime = android.os.SystemClock.elapsedRealtime()
                accelPausedElapsedMs = 0L
                simSpeed = 0f
            }
            accelState = "RUNNING"
            accelPausedFromSimulation = true
            val simTarget = if (isMetric) 100f else 60f
            while (simSpeed < simTarget + 5f && isSimulating && accelState == "RUNNING") {
                delay(30)
                val elapsed = (android.os.SystemClock.elapsedRealtime() - accelStartTime) / 1000f
                simSpeed = elapsed * elapsed * 2.8f + elapsed * 8f
                if (simSpeed >= simTarget) {
                    accelEndTime = android.os.SystemClock.elapsedRealtime()
                    accelState = "COMPLETE"
                    accelPausedElapsedMs = 0L
                    accelPausedFromSimulation = false
                    val finalTime = (accelEndTime - accelStartTime) / 1000f
                    bestAccelTime = if (bestAccelTime == null) finalTime else minOf(bestAccelTime!!, finalTime)
                    break
                }
            }
            isSimulating = false
        }
    }

    // Trip update loop
    LaunchedEffect(isRunning) {
        var lastTickMs = android.os.SystemClock.elapsedRealtime()
        while (isRunning) {
            delay(1000)
            val now = android.os.SystemClock.elapsedRealtime()
            // Measure the real interval instead of assuming exactly 1 s per tick
            val dtSeconds = ((now - lastTickMs) / 1000.0).coerceIn(0.0, 5.0)
            lastTickMs = now
            val currentSpeed = currentLocation?.speedMps ?: 0f
            if (currentSpeed > 0.5f) {
                driveTimeSeconds++
                totalSpeedSum += currentSpeed
                movingSecondsCount++
                tripDistanceMeters += currentSpeed * dtSeconds
            } else {
                idleTimeSeconds++
            }
        }
    }

    // Calculations
    val averageSpeedMps = if (movingSecondsCount > 0) totalSpeedSum / movingSecondsCount else 0.0
    val avgSpeedDisplay = if (isMetric) averageSpeedMps * 3.6 else averageSpeedMps * 2.23694
    val speedUnit = if (isMetric) "KM/H" else "MPH"

    val distanceDisplay = if (isMetric) tripDistanceMeters / 1000.0 else tripDistanceMeters / 1609.34
    val distUnit = if (isMetric) "KM" else "MI"

    fun formatTime(seconds: Long): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return "%02d:%02d:%02d".format(h, m, s)
    }

    // Flat, borderless Column that lets the launcher's card boundary frame the content
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.Top
    ) {
        // 1. DYNAMIC MONOCHROME FLAT LCD PANEL
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(108.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(lcdBg)
                .drawBehind {
                    val dotColor = displayColor.copy(alpha = 0.02f)
                    val dotSize = 1.dp.toPx()
                    val gap = 5.dp.toPx()
                    var x = 3.dp.toPx()
                    while (x < size.width) {
                        var y = 3.dp.toPx()
                        while (y < size.height) {
                            drawCircle(
                                color = dotColor,
                                radius = dotSize / 2,
                                center = Offset(x, y)
                            )
                            y += gap
                        }
                        x += gap
                    }
                }
                .padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (activeMode == "TRIP") {
                // Panel Column 1: Distance Readout
                Column(
                    modifier = Modifier.weight(0.36f),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "DIST",
                        color = labelColor,
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(contentAlignment = Alignment.BottomStart) {
                            Text(
                                text = "88.88",
                                color = dimDisplayColor,
                                fontSize = 26.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "%05.2f".format(distanceDisplay),
                                color = displayColor,
                                fontSize = 26.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = distUnit,
                            color = displayColor,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }

                    // Hired/Time-Off Indicators
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "[RUNNING]",
                            color = if (isRunning) Color(0xFF30D158) else dimDisplayColor,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "[STOPPED]",
                            color = if (!isRunning && (driveTimeSeconds > 0 || idleTimeSeconds > 0)) teRed else dimDisplayColor,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Panel Column 2: Drive & Idle Timers
                Column(
                    modifier = Modifier
                        .weight(0.28f),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("DRIVE [TIME]", color = labelColor, fontSize = 7.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        Box {
                            Text("88:88:88", color = dimDisplayColor, fontSize = 10.5.sp, fontFamily = FontFamily.Monospace)
                            Text(formatTime(driveTimeSeconds), color = displayColor, fontSize = 10.5.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("IDLE [TIME]", color = labelColor, fontSize = 7.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        Box {
                            Text("88:88:88", color = dimDisplayColor, fontSize = 10.5.sp, fontFamily = FontFamily.Monospace)
                            Text(formatTime(idleTimeSeconds), color = displayColor, fontSize = 10.5.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }

                // Panel Column 3: Average Speed
                Column(
                    modifier = Modifier.weight(0.32f),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "AVG SPD",
                            color = labelColor,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                Text(
                                    text = "888.8",
                                    color = dimDisplayColor,
                                    fontSize = 17.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "%05.1f".format(avgSpeedDisplay),
                                    color = displayColor,
                                    fontSize = 17.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = speedUnit,
                                color = displayColor,
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 1.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("SYS STAT", color = labelColor, fontSize = 7.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (isRunning) "A" else "I",
                            color = if (isRunning) activeAccent else displayColor,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                // ACCEL RUN DISPLAY (0-100 KM/H or 0-60 MPH Speed run)
                Column(
                    modifier = Modifier.weight(0.45f),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isMetric) "0-100" else "0-60",
                        color = labelColor,
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(contentAlignment = Alignment.BottomStart) {
                            Text(
                                text = "88.88",
                                color = dimDisplayColor,
                                fontSize = 26.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = accelTimeDisplay.removeSuffix("s"),
                                color = displayColor,
                                fontSize = 26.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "SEC",
                            color = displayColor,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }

                    // Acceleration Status indicators
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "RDY",
                            color = if (accelState == "READY") activeAccent else dimDisplayColor,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "RUN",
                            color = if (accelState == "RUNNING" || isSimulating) Color(0xFFE6A23C) else dimDisplayColor,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "DONE",
                            color = if (accelState == "COMPLETE") teRed else dimDisplayColor,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(0.52f)
                        .clickable(enabled = accelState == "READY") {
                            isSimulating = true
                        },
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "TARGET %d".format(targetSpeed.toInt()),
                            color = labelColor,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                Text(
                                    text = "888.8",
                                    color = dimDisplayColor,
                                    fontSize = 17.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "%05.1f".format(speedDisplay),
                                    color = displayColor,
                                    fontSize = 17.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = targetSpeedUnit,
                                color = displayColor,
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 1.dp)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (accelState == "READY" && !isSimulating) "TAP SPEED TO TEST" else "BEST RECORD",
                            color = if (accelState == "READY" && !isSimulating) activeAccent.copy(alpha = 0.7f) else labelColor,
                            fontSize = 6.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (bestAccelTime != null) "%.2fs".format(bestAccelTime) else "--.--s",
                            color = if (bestAccelTime != null) activeAccent else displayColor,
                            fontSize = 10.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // 2. COMPACT TACTILE BUTTONS
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val oprActive = if (activeMode == "0-100") (accelState == "RUNNING" || isSimulating) else isRunning
            TeTactileButton(
                label = if (oprActive) "PAUSE" else "START",
                keyColor = activeAccent,
                active = oprActive,
                onClick = {
                    if (activeMode == "0-100") {
                        val now = android.os.SystemClock.elapsedRealtime()
                        when {
                            accelState == "RUNNING" || isSimulating -> {
                                accelPausedElapsedMs = (now - accelStartTime).coerceAtLeast(0L)
                                accelTimeDisplay = "%.2fs".format(accelPausedElapsedMs / 1000f)
                                accelPausedFromSimulation = isSimulating || accelPausedFromSimulation
                                accelState = "PAUSED"
                                isSimulating = false
                            }
                            accelState == "PAUSED" -> {
                                accelStartTime = now - accelPausedElapsedMs
                                accelEndTime = 0L
                                accelState = "RUNNING"
                                if (accelPausedFromSimulation) {
                                    resumeSimulation = true
                                    isSimulating = true
                                }
                            }
                            else -> {
                                isSimulating = false
                                resumeSimulation = false
                                accelPausedFromSimulation = false
                                accelPausedElapsedMs = 0L
                                accelStartTime = 0L
                                accelEndTime = 0L
                                simSpeed = 0f
                                accelState = "READY"
                            }
                        }
                    } else {
                        isRunning = !isRunning
                    }
                },
                isDayMode = isDayMode
            )

            val canReset = if (activeMode == "0-100") {
                accelState == "COMPLETE" || accelState == "PAUSED" || bestAccelTime != null
            } else {
                !isRunning && (driveTimeSeconds > 0 || idleTimeSeconds > 0)
            }
            TeTactileButton(
                label = "RST",
                keyColor = teRed,
                active = false,
                enabled = canReset,
                onClick = {
                    if (activeMode == "0-100") {
                        isSimulating = false
                        resumeSimulation = false
                        accelPausedFromSimulation = false
                        accelState = "READY"
                        accelStartTime = 0L
                        accelEndTime = 0L
                        accelPausedElapsedMs = 0L
                        simSpeed = 0f
                        bestAccelTime = null
                    } else {
                        driveTimeSeconds = 0L
                        idleTimeSeconds = 0L
                        totalSpeedSum = 0.0
                        movingSecondsCount = 0L
                        tripDistanceMeters = 0.0
                    }
                },
                isDayMode = isDayMode
            )

            TeTactileButton(
                label = "MODE",
                keyColor = activeAccent,
                active = activeMode == "0-100",
                enabled = true,
                onClick = {
                    activeMode = if (activeMode == "TRIP") "0-100" else "TRIP"
                },
                isDayMode = isDayMode
            )
        }
    }
}

@Composable
private fun TeTactileButton(
    label: String,
    keyColor: Color,
    active: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
    isDayMode: Boolean
) {
    val baseTextColor = if (isDayMode) Color(0xFF666666) else androidx.compose.material3.MaterialTheme.colorScheme.onBackground
    val keyTextColor = when {
        active -> keyColor.copy(alpha = 0.84f)
        enabled -> baseTextColor.copy(alpha = 0.56f)
        else -> baseTextColor.copy(alpha = 0.20f)
    }

    val buttonBrush = if (!enabled) {
        Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                Color.Transparent
            )
        )
    } else if (active) {
        Brush.verticalGradient(
            colors = listOf(
                keyColor.copy(alpha = 0.54f),
                keyColor.copy(alpha = 0.24f)
            )
        )
    } else {
        val center = if (isDayMode) Color(0xFFE4E7EB) else Color(0xFF2B3037)
        val edge = if (isDayMode) Color(0xFFC9CED6) else Color(0xFF15191E)
        Brush.verticalGradient(colors = listOf(center, edge))
    }

    Box(
        modifier = Modifier
            .width(92.dp)
            .height(38.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(buttonBrush)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = keyTextColor,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.7.sp,
            maxLines = 1
        )
    }
}
