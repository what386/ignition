package com.openlauncher.app.ui.widget

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlauncher.app.model.WeatherState

@Composable
fun WeatherWidget(
    state: WeatherState?,
    accent: Color,
    metric: Boolean,
    isDayMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val contentColor = if (isDayMode) Color(0xFF111111) else MaterialTheme.colorScheme.onBackground
    val subColor     = if (isDayMode) Color(0xFF888888) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
    val windUnit = if (metric) "KM/H" else "MPH"

    Box(modifier = modifier, contentAlignment = Alignment.CenterStart) {
        if (state != null) {
            val windSpeed = if (metric) state.windspeedKmh else state.windspeedKmh * KMH_TO_MPH
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = state.conditionIcon,
                    fontSize = 22.sp
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = state.temperatureDisplay(metric),
                        color = contentColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = state.conditionLabel.uppercase(),
                        color = subColor,
                        fontSize = 7.sp,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "WIND %.0f %s".format(windSpeed, windUnit),
                        color = subColor,
                        fontSize = 7.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(1.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "--",
                    color = contentColor.copy(alpha = 0.42f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "WEATHER",
                    color = subColor,
                    fontSize = 7.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

private const val KMH_TO_MPH = 0.621371
