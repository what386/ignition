package com.openlauncher.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlauncher.app.data.AppSettings
import com.openlauncher.app.data.UnitSystem
import com.openlauncher.app.model.NowPlayingState
import com.openlauncher.app.model.WeatherState
import com.openlauncher.app.ui.widget.CompassStrip
import com.openlauncher.app.util.LocationData
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    settings: AppSettings,
    nowPlaying: NowPlayingState?,
    location: LocationData?,
    weather: WeatherState?,
    bearing: Float,
    isDayMode: Boolean = false,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onTapNowPlaying: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(settings.accentColor)
    val hudText = if (isDayMode) Color(0xFF111111) else MaterialTheme.colorScheme.onBackground
    val hudDim = if (isDayMode) Color(0xFF777777) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.42f)
    val panelBg = when {
        isDayMode -> Color(0xFFFFFFFF)
        settings.wallpaperUri.isNotEmpty() -> Color(0x66000000)
        else -> Color.Black.copy(alpha = 0.18f)
    }
    Column(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            CompassStrip(
                bearing = (bearing + settings.compassOffset + 360f) % 360f,
                location = location,
                accent = accent,
                isDayMode = isDayMode,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
                .background(panelBg),
            contentAlignment = Alignment.Center
        ) {
            HeadingHud(
                bearing = (bearing + settings.compassOffset + 360f) % 360f,
                location = location,
                textColor = hudText,
                dimColor = hudDim,
                accent = accent,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 34.dp)
            )

            PeripheralReadouts(
                weather = weather,
                metric = settings.unitSystem == UnitSystem.METRIC,
                textColor = hudText,
                dimColor = hudDim,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 42.dp, vertical = 108.dp)
            )

            MediaHudStrip(
                nowPlaying = nowPlaying,
                accent = accent,
                textColor = hudText,
                dimColor = hudDim,
                onPlayPause = onPlayPause,
                onNext = onNext,
                onPrev = onPrev,
                onTapNowPlaying = onTapNowPlaying,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(0.58f)
                    .widthIn(max = 520.dp)
                    .padding(bottom = 28.dp)
            )
        }
    }
}

@Composable
private fun HeadingHud(
    bearing: Float,
    location: LocationData?,
    textColor: Color,
    dimColor: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val normalized = bearing.normalizeDegrees().roundToInt().floorMod(360)
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = headingLabel(normalized),
            color = textColor,
            fontSize = 56.sp,
            fontWeight = FontWeight.Light,
            letterSpacing = 6.sp
        )
        Text(
            text = normalized.toString().padStart(3, '0') + "°",
            color = accent,
            fontSize = 19.sp,
            letterSpacing = 4.sp
        )
        Text(
            text = if (location != null) "GPS ±${location.accuracy.roundToInt()}M" else "GPS SEARCH",
            color = dimColor,
            fontSize = 9.sp,
            letterSpacing = 2.sp
        )
    }
}

@Composable
private fun PeripheralReadouts(
    weather: WeatherState?,
    metric: Boolean,
    textColor: Color,
    dimColor: Color,
    modifier: Modifier = Modifier
) {
    val time = SimpleDateFormat("h:mm", Locale.getDefault()).format(Date()).uppercase(Locale.getDefault())
    val date = SimpleDateFormat("EEE  MMM d", Locale.getDefault()).format(Date()).uppercase(Locale.getDefault())
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("WEATHER", color = dimColor, fontSize = 8.sp, letterSpacing = 2.sp)
            Text(
                text = weather?.let { "${it.temperatureDisplay(metric)}  ${it.conditionLabel.uppercase()}" } ?: "--",
                color = textColor,
                fontSize = 16.sp,
                letterSpacing = 1.sp
            )
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(date, color = dimColor, fontSize = 8.sp, letterSpacing = 2.sp)
            Text(time, color = textColor, fontSize = 16.sp, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun MediaHudStrip(
    nowPlaying: NowPlayingState?,
    accent: Color,
    textColor: Color,
    dimColor: Color,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onTapNowPlaying: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.clickable(enabled = nowPlaying != null, onClick = onTapNowPlaying),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = Icons.Default.MusicNote,
            contentDescription = null,
            tint = dimColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = nowPlaying?.title?.takeIf { it.isNotBlank() } ?: "NO MEDIA",
            color = textColor,
            fontSize = 13.sp,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = nowPlaying?.artist?.takeIf { it.isNotBlank() } ?: "CONNECT A PLAYER",
            color = dimColor,
            fontSize = 9.sp,
            letterSpacing = 1.4.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrev, enabled = nowPlaying != null, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.SkipPrevious, "Previous", tint = if (nowPlaying != null) textColor else dimColor.copy(alpha = 0.35f))
            }
            IconButton(onClick = onPlayPause, enabled = nowPlaying != null, modifier = Modifier.size(42.dp)) {
                Icon(
                    imageVector = if (nowPlaying?.isPlaying == true) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (nowPlaying?.isPlaying == true) "Pause" else "Play",
                    tint = if (nowPlaying != null) accent else dimColor.copy(alpha = 0.35f),
                    modifier = Modifier.size(28.dp)
                )
            }
            IconButton(onClick = onNext, enabled = nowPlaying != null, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.SkipNext, "Next", tint = if (nowPlaying != null) textColor else dimColor.copy(alpha = 0.35f))
            }
        }
    }
}

private fun headingLabel(degrees: Int): String = when (degrees) {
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
