package com.openlauncher.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.openlauncher.app.data.AppSettings
import com.openlauncher.app.data.UnitSystem
import com.openlauncher.app.model.NowPlayingState
import com.openlauncher.app.model.WeatherState
import com.openlauncher.app.ui.components.HomeMediaControls
import com.openlauncher.app.ui.components.HomePeripheralReadouts
import com.openlauncher.app.ui.components.StripCompass
import com.openlauncher.app.util.LocationData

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
    val compassTopMargin = 20.dp
    val compassHeight = 64.dp

    Column(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(compassTopMargin + compassHeight)
        ) {
            StripCompass(
                bearing = (bearing + settings.compassOffset + 360f) % 360f,
                location = location,
                metric = settings.unitSystem == UnitSystem.METRIC,
                accent = accent,
                isDayMode = isDayMode,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(compassHeight)
                    .padding(horizontal = 20.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
                .background(panelBg),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 42.dp, vertical = 36.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeMediaControls(
                    nowPlaying = nowPlaying,
                    accent = accent,
                    textColor = hudText,
                    dimColor = hudDim,
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    onPrev = onPrev,
                    onTapNowPlaying = onTapNowPlaying,
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 760.dp)
                )

                Spacer(Modifier.width(32.dp))

                HomePeripheralReadouts(
                    weather = weather,
                    location = location,
                    metric = settings.unitSystem == UnitSystem.METRIC,
                    textColor = hudText,
                    dimColor = hudDim,
                    modifier = Modifier.widthIn(min = 190.dp, max = 250.dp)
                )
            }
        }
    }
}
