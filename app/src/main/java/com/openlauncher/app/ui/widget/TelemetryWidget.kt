package com.openlauncher.app.ui.widget

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlauncher.app.util.LocationData
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun TelemetryWidget(
    location: LocationData?,
    bearing: Float,
    accent: Color,
    isDayMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val contentColor = if (isDayMode) Color(0xFF111111) else MaterialTheme.colorScheme.onBackground
    val subColor     = if (isDayMode) Color(0xFF888888) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
    Column(
        modifier = modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CompassStrip(
                bearing   = bearing,
                location  = location,
                accent    = accent,
                isDayMode = isDayMode,
                modifier  = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text          = bearingLabel(bearing),
                color         = contentColor,
                fontSize      = 28.sp,
                letterSpacing = 1.sp
            )
            Text(
                text          = "${bearing.normalizeDegrees().roundToInt().floorMod(360).toString().padStart(3, '0')}°",
                color         = subColor,
                fontSize      = 10.sp,
                letterSpacing = 2.sp
            )
        }

        Spacer(Modifier.height(10.dp))

        // ── Lat / Lon at the bottom ──────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text          = "LATITUDE",
                    style         = MaterialTheme.typography.labelSmall,
                    color         = subColor,
                    letterSpacing = 1.sp,
                    fontSize      = 7.sp
                )
                Text(
                    text     = if (location != null) formatLat(location.latitude) else "—",
                    color    = contentColor,
                    fontSize = 11.sp
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text          = "LONGITUDE",
                    style         = MaterialTheme.typography.labelSmall,
                    color         = subColor,
                    letterSpacing = 1.sp,
                    fontSize      = 7.sp,
                    textAlign     = TextAlign.End
                )
                Text(
                    text      = if (location != null) formatLon(location.longitude) else "—",
                    color     = contentColor,
                    fontSize  = 11.sp,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
fun CompassStrip(
    bearing: Float,
    location: LocationData? = null,
    accent: Color,
    isDayMode: Boolean,
    modifier: Modifier = Modifier
) {
    val lineColor    = if (isDayMode) Color(0xFFCCCCCC) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.16f)
    val tickColor    = if (isDayMode) Color(0xFF777777) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.62f)
    val majorColor   = if (isDayMode) Color(0xFF111111) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.86f)
    val centerColor  = if (isDayMode) Color(0xFF111111) else accent
    val coordColor   = if (isDayMode) Color(0xFF555555) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.52f)
    val normalized   = bearing.normalizeDegrees()
    val headingText = normalized.roundToInt().floorMod(360).toString().padStart(3, '0') + "°"

    Box(modifier = modifier) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val centerX = size.width / 2f
        val baselineY = size.height * 0.58f
        val labelY = size.height * 0.18f
        val visibleDegrees = 120f
        val pxPerDegree = size.width / visibleDegrees
        val edgeFadeWidth = size.width * 0.18f

        drawLine(
            color = lineColor,
            start = Offset(0f, baselineY),
            end = Offset(size.width, baselineY),
            strokeWidth = 1.dp.toPx()
        )

        val textPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD)
        }

        for (deg in -360..720 step 15) {
            val target = deg.toFloat()
            val delta = angularDelta(target, normalized)
            if (abs(delta) > visibleDegrees / 2f + 12f) continue

            val x = centerX + delta * pxPerDegree
            val edgeAlpha = edgeAlpha(x, size.width, edgeFadeWidth)
            if (edgeAlpha <= 0f) continue

            val normalizedDeg = target.normalizeDegrees().roundToInt().floorMod(360)
            val isCardinal = normalizedDeg % 90 == 0
            val isMajor = normalizedDeg % 30 == 0
            val tickHeight = when {
                isCardinal -> 22.dp.toPx()
                isMajor    -> 16.dp.toPx()
                else       -> 9.dp.toPx()
            }
            val halfTickHeight = tickHeight / 2f
            val tickAlpha = edgeAlpha * when {
                isCardinal -> 0.95f
                isMajor    -> 0.70f
                else       -> 0.42f
            }

            drawLine(
                color = (if (isCardinal || isMajor) majorColor else tickColor).copy(alpha = tickAlpha),
                start = Offset(x, baselineY - halfTickHeight),
                end = Offset(x, baselineY + halfTickHeight),
                strokeWidth = if (isCardinal) 2.dp.toPx() else 1.dp.toPx()
            )

            if (isMajor) {
                val label = compassMarkLabel(normalizedDeg)
                textPaint.textSize = if (isCardinal) 14.sp.toPx() else 9.sp.toPx()
                textPaint.color = (if (isCardinal) majorColor else tickColor)
                    .copy(alpha = edgeAlpha * if (isCardinal) 1f else 0.75f)
                    .toArgb()
                drawIntoCanvas {
                    it.nativeCanvas.drawText(label, x, labelY, textPaint)
                }
            }
        }

        drawLine(
            color = centerColor,
            start = Offset(centerX, baselineY - 24.dp.toPx()),
            end = Offset(centerX, baselineY + 6.dp.toPx()),
            strokeWidth = 2.dp.toPx()
        )
        drawCircle(
            color = centerColor,
            radius = 3.dp.toPx(),
            center = Offset(centerX, baselineY - 27.dp.toPx()),
            style = Stroke(width = 1.5.dp.toPx())
        )
    }

        Text(
            text = headingText,
            color = centerColor,
            fontSize = 9.sp,
            letterSpacing = 1.4.sp,
            modifier = Modifier.align(Alignment.Center).offset(y = 17.dp)
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = if (location != null) "LAT ${formatLat(location.latitude)}" else "LAT --",
                color = coordColor,
                fontSize = 7.sp,
                letterSpacing = 0.8.sp
            )
            Text(
                text = if (location != null) "LON ${formatLon(location.longitude)}" else "LON --",
                color = coordColor,
                fontSize = 7.sp,
                letterSpacing = 0.8.sp,
                textAlign = TextAlign.End
            )
        }
    }
}

private fun formatLat(lat: Double) = "%.4f° %s".format(abs(lat), if (lat >= 0) "N" else "S")
private fun formatLon(lon: Double) = "%.4f° %s".format(abs(lon), if (lon >= 0) "E" else "W")

private fun compassMarkLabel(degrees: Int): String = when (degrees) {
    0 -> "N"
    90 -> "E"
    180 -> "S"
    270 -> "W"
    else -> degrees.toString()
}

private fun bearingLabel(bearing: Float): String = when (bearing.normalizeDegrees().roundToInt().floorMod(360)) {
    in 338..359, in 0..22 -> "N"
    in 23..67 -> "NE"
    in 68..112 -> "E"
    in 113..157 -> "SE"
    in 158..202 -> "S"
    in 203..247 -> "SW"
    in 248..292 -> "W"
    else -> "NW"
}

private fun angularDelta(target: Float, current: Float): Float {
    var delta = target - current
    while (delta > 180f) delta -= 360f
    while (delta < -180f) delta += 360f
    return delta
}

private fun edgeAlpha(x: Float, width: Float, fadeWidth: Float): Float {
    val left = (x / fadeWidth).coerceIn(0f, 1f)
    val right = ((width - x) / fadeWidth).coerceIn(0f, 1f)
    return minOf(left, right)
}

private fun Float.normalizeDegrees(): Float = ((this % 360f) + 360f) % 360f
private fun Int.floorMod(mod: Int): Int = ((this % mod) + mod) % mod
