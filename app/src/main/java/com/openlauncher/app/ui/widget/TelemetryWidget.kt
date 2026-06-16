package com.openlauncher.app.ui.widget

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlauncher.app.ui.components.StripCompass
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
            StripCompass(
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

private fun formatLat(lat: Double) = "%.4f° %s".format(abs(lat), if (lat >= 0) "N" else "S")
private fun formatLon(lon: Double) = "%.4f° %s".format(abs(lon), if (lon >= 0) "E" else "W")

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

private fun Float.normalizeDegrees(): Float = ((this % 360f) + 360f) % 360f
private fun Int.floorMod(mod: Int): Int = ((this % mod) + mod) % mod
