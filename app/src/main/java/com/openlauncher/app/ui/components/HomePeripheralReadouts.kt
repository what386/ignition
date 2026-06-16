package com.openlauncher.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlauncher.app.model.WeatherState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomePeripheralReadouts(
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
