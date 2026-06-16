package com.openlauncher.app.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlauncher.app.data.AppSettings
import com.openlauncher.app.data.UnitSystem
import com.openlauncher.app.model.NowPlayingState
import com.openlauncher.app.model.WeatherState
import com.openlauncher.app.ui.widget.ClockWidget
import com.openlauncher.app.ui.widget.NowPlayingWidget
import com.openlauncher.app.ui.widget.TelemetryWidget
import com.openlauncher.app.ui.widget.WeatherWidget
import com.openlauncher.app.ui.widget.clockTimeLabel
import com.openlauncher.app.util.LocationData
import com.openlauncher.app.viewmodel.HardwareRadioState
import java.util.Calendar

private val WIDGET_RADIUS = RoundedCornerShape(0.dp)
private const val DASHBOARD_COLS = 3
private const val DASHBOARD_ROWS = 2

@Composable
fun HomeScreen(
    settings: AppSettings,
    weather: WeatherState?,
    nowPlaying: NowPlayingState?,
    location: LocationData?,
    bearing: Float,
    isWifi: Boolean,
    isData: Boolean,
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
    val accent       = Color(settings.accentColor)
    val gap          = 6.dp
    val hasWallpaper = settings.wallpaperUri.isNotEmpty()
    val widgetBg     = when {
        isDayMode    -> Color(0xFFFFFFFF)
        hasWallpaper -> Color(0xCC000000)
        else         -> Color.Black.copy(alpha = 0.35f)
    }
    val widgetBorder = when {
        isDayMode    -> Color(0xFFCCCCCC)
        hasWallpaper -> Color(0x22FFFFFF)
        else         -> MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f)
    }
    val headerTextColor  = if (isDayMode) Color(0xFF111111) else accent
    val statusIconColor  = if (isDayMode) Color(0xFF444444) else Color(0xFF666666)
    val labelColor       = if (isDayMode) Color(0xFF999999) else Color(0xFF3A3A3A)

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text          = settings.vehicleName.uppercase(),
                style         = MaterialTheme.typography.titleLarge,
                color         = headerTextColor,
                letterSpacing = 3.sp,
                fontSize      = 14.sp
            )
            Spacer(Modifier.weight(1f))
            AnimatedVisibility(visible = isWifi, enter = fadeIn(), exit = fadeOut()) {
                Icon(Icons.Default.Wifi, "WiFi", tint = statusIconColor, modifier = Modifier.size(16.dp))
            }
            if (isWifi) Spacer(Modifier.width(6.dp))
            AnimatedVisibility(visible = isData, enter = fadeIn(), exit = fadeOut()) {
                Icon(Icons.Default.SignalCellularAlt, "Data", tint = statusIconColor, modifier = Modifier.size(16.dp))
            }
        }

        HorizontalDivider(color = if (isDayMode) Color(0xFFCCCCCC) else Color(0xFF141414))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(gap)
        ) {
            val cellW = (maxWidth - gap * (DASHBOARD_COLS - 1)) / DASHBOARD_COLS
            val cellH = (maxHeight - gap * (DASHBOARD_ROWS - 1)) / DASHBOARD_ROWS

            DashboardTile(
                label = clockTimeLabel(Calendar.getInstance()),
                gridX = 0,
                gridY = 0,
                spanX = 1,
                spanY = 1,
                cellW = cellW,
                cellH = cellH,
                gap = gap,
                background = widgetBg,
                border = widgetBorder,
                labelColor = labelColor
            ) {
                ClockWidget(
                    style     = settings.clockStyle,
                    accent    = accent,
                    isDayMode = isDayMode,
                    modifier  = Modifier.fillMaxSize()
                )
            }

            DashboardTile(
                label = "WEATHER",
                gridX = 1,
                gridY = 0,
                spanX = 1,
                spanY = 1,
                cellW = cellW,
                cellH = cellH,
                gap = gap,
                background = widgetBg,
                border = widgetBorder,
                labelColor = labelColor
            ) {
                WeatherWidget(
                    state     = weather,
                    accent    = accent,
                    metric    = settings.unitSystem == UnitSystem.METRIC,
                    isDayMode = isDayMode,
                    modifier  = Modifier.fillMaxSize()
                )
            }

            DashboardTile(
                label = "COMPASS",
                gridX = 2,
                gridY = 0,
                spanX = 1,
                spanY = 2,
                cellW = cellW,
                cellH = cellH,
                gap = gap,
                background = widgetBg,
                border = widgetBorder,
                labelColor = labelColor
            ) {
                TelemetryWidget(
                    location  = location,
                    bearing   = (bearing + settings.compassOffset + 360f) % 360f,
                    accent    = accent,
                    isDayMode = isDayMode,
                    modifier  = Modifier.fillMaxSize()
                )
            }

            DashboardTile(
                label = "NOW PLAYING",
                gridX = 0,
                gridY = 1,
                spanX = 2,
                spanY = 1,
                cellW = cellW,
                cellH = cellH,
                gap = gap,
                background = widgetBg,
                border = widgetBorder,
                labelColor = if (nowPlaying?.albumArt != null && nowPlaying.title.isNotEmpty()) Color.Transparent else labelColor
            ) {
                NowPlayingWidget(
                    state               = nowPlaying,
                    accent              = accent,
                    carPlayPackage      = settings.carPlayPackage,
                    androidAutoPackage  = settings.androidAutoPackage,
                    onPlayPause         = onPlayPause,
                    onNext              = onNext,
                    onPrev              = onPrev,
                    onLaunchCarPlay     = onLaunchCarPlay,
                    onLaunchAndroidAuto = onLaunchAndroidAuto,
                    onTapToOpenApp      = onTapNowPlaying,
                    modifier            = Modifier.fillMaxSize(),
                    isEditing           = false,
                    isDayMode           = isDayMode,
                    hardwareRadio         = hardwareRadio,
                    onLaunchHardwareRadio = onLaunchHardwareRadio,
                    onStopHardwareRadio   = onStopHardwareRadio,
                    onRadioSeekUp         = onRadioSeekUp,
                    onRadioSeekDown       = onRadioSeekDown,
                    onRadioCycleFm        = onRadioCycleFm,
                    onRadioSwitchAm       = onRadioSwitchAm,
                    onRadioTune           = onRadioTune,
                    onAssignRadio         = onAssignRadio
                )
            }
        }
    }
}

@Composable
private fun DashboardTile(
    label: String,
    gridX: Int,
    gridY: Int,
    spanX: Int,
    spanY: Int,
    cellW: androidx.compose.ui.unit.Dp,
    cellH: androidx.compose.ui.unit.Dp,
    gap: androidx.compose.ui.unit.Dp,
    background: Color,
    border: Color,
    labelColor: Color,
    content: @Composable BoxScope.() -> Unit
) {
    val xOff   = (cellW + gap) * gridX
    val yOff   = (cellH + gap) * gridY
    val width  = cellW * spanX + gap * (spanX - 1)
    val height = cellH * spanY + gap * (spanY - 1)

    Box(
        modifier = Modifier
            .absoluteOffset(x = xOff, y = yOff)
            .size(width, height)
            .clip(WIDGET_RADIUS)
            .background(background)
            .border(1.dp, border, WIDGET_RADIUS)
    ) {
        content()
        Text(
            text          = label,
            style         = MaterialTheme.typography.labelSmall,
            color         = labelColor,
            letterSpacing = 2.sp,
            fontSize      = 8.sp,
            modifier      = Modifier
                .align(Alignment.TopStart)
                .padding(start = 10.dp, top = 7.dp)
        )
    }
}
