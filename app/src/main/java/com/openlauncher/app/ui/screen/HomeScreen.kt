package com.openlauncher.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.openlauncher.app.data.AppSettings
import com.openlauncher.app.model.NowPlayingState
import com.openlauncher.app.ui.widget.CompassStrip
import com.openlauncher.app.ui.widget.NowPlayingWidget
import com.openlauncher.app.util.LocationData
import com.openlauncher.app.viewmodel.HardwareRadioState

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
    onLaunchCarPlay: () -> Unit,
    onLaunchAndroidAuto: () -> Unit,
    onTapNowPlaying: () -> Unit,
    hardwareRadio: HardwareRadioState? = null,
    onLaunchHardwareRadio: () -> Unit = {},
    onStopHardwareRadio: () -> Unit = {},
    onRadioSeekUp: () -> Unit = {},
    onRadioSeekDown: () -> Unit = {},
    onRadioCycleFm: () -> Unit = {},
    onRadioSwitchAm: () -> Unit = {},
    onRadioTune: (band: String, freq: Float) -> Unit = { _, _ -> },
    onAssignRadio: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val accent = Color(settings.accentColor)
    val panelBg = when {
        isDayMode -> Color(0xFFFFFFFF)
        settings.wallpaperUri.isNotEmpty() -> Color(0x66000000)
        else -> Color.Black.copy(alpha = 0.18f)
    }
    val compassBarScrim = if (isDayMode) Color(0x44666666) else Color(0x55333333)
    val compassBarBrush = Brush.horizontalGradient(
        0.00f to Color.Transparent,
        0.18f to compassBarScrim,
        0.82f to compassBarScrim,
        1.00f to Color.Transparent
    )

    Column(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(compassBarBrush)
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
            NowPlayingWidget(
                state = nowPlaying,
                accent = accent,
                carPlayPackage = settings.carPlayPackage,
                androidAutoPackage = settings.androidAutoPackage,
                onPlayPause = onPlayPause,
                onNext = onNext,
                onPrev = onPrev,
                onLaunchCarPlay = onLaunchCarPlay,
                onLaunchAndroidAuto = onLaunchAndroidAuto,
                onTapToOpenApp = onTapNowPlaying,
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .widthIn(max = 620.dp)
                    .height(190.dp),
                isEditing = false,
                isDayMode = isDayMode,
                hardwareRadio = hardwareRadio,
                onLaunchHardwareRadio = onLaunchHardwareRadio,
                onStopHardwareRadio = onStopHardwareRadio,
                onRadioSeekUp = onRadioSeekUp,
                onRadioSeekDown = onRadioSeekDown,
                onRadioCycleFm = onRadioCycleFm,
                onRadioSwitchAm = onRadioSwitchAm,
                onRadioTune = onRadioTune,
                onAssignRadio = onAssignRadio
            )
        }
    }
}
