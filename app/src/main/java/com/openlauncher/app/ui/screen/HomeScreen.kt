package com.openlauncher.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlauncher.app.data.AppSettings
import com.openlauncher.app.data.UnitSystem
import com.openlauncher.app.model.NowPlayingState
import com.openlauncher.app.ui.components.HomeMediaControls
import com.openlauncher.app.ui.components.HomePeripheralReadouts
import com.openlauncher.app.ui.components.StripCompass
import com.openlauncher.app.ui.widget.TripTrackerWidget
import com.openlauncher.app.util.LocationData
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    settings: AppSettings,
    nowPlaying: NowPlayingState?,
    location: LocationData?,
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

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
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
                        .padding(start = 36.dp, end = 36.dp, top = 12.dp, bottom = 24.dp),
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
                            .widthIn(max = 840.dp)
                    )

                    Spacer(Modifier.width(28.dp))

                    Column(
                        modifier = Modifier.widthIn(min = 260.dp, max = 310.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.Center
                    ) {
                        HomePeripheralReadouts(
                            metric = settings.unitSystem == UnitSystem.METRIC,
                            textColor = hudText,
                            dimColor = hudDim,
                            modifier = Modifier.widthIn(min = 150.dp, max = 190.dp)
                        )

                        Spacer(Modifier.height(18.dp))

                        TripTrackerWidget(
                            location = location,
                            isMetric = settings.unitSystem == UnitSystem.METRIC,
                            accent = accent,
                            isDayMode = isDayMode,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(142.dp)
                        )
                    }
                }
            }
        }

        Text(
            text = settings.vehicleName.ifBlank { "MY CAR" },
            color = hudText.copy(alpha = 0.72f),
            fontSize = 13.sp,
            letterSpacing = 0.8.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 20.dp, top = 10.dp)
        )

        HomeTimeAndDate(
            textColor = hudText,
            clockModifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp),
            dateModifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 20.dp, top = 10.dp)
        )
    }
}

@Composable
private fun HomeTimeAndDate(
    textColor: Color,
    clockModifier: Modifier = Modifier,
    dateModifier: Modifier = Modifier
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val locale = Locale.getDefault()
    val time = remember(now, locale) { SimpleDateFormat("h:mm", locale).format(Date(now)) }
    val date = remember(now, locale) { SimpleDateFormat("EEE, MMM d", locale).format(Date(now)) }

    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }

    Text(
        text = time,
        color = textColor.copy(alpha = 0.72f),
        fontSize = 13.sp,
        letterSpacing = 0.8.sp,
        modifier = clockModifier
    )
    Text(
        text = date,
        color = textColor.copy(alpha = 0.72f),
        fontSize = 13.sp,
        letterSpacing = 0.8.sp,
        modifier = dateModifier
    )
}
