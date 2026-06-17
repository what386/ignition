package com.openlauncher.app.ui.widget

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun StatusBarWidget(
    vehicleName: String,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val locale = Locale.getDefault()
    val time = remember(now, locale) { SimpleDateFormat("h:mm", locale).format(Date(now)) }
    val date = remember(now, locale) { SimpleDateFormat("EEE, MMM d", locale).format(Date(now)) }
    val statusColor = textColor.copy(alpha = 0.72f)

    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }

    Box(modifier = modifier) {
        Text(
            text = vehicleName.ifBlank { "MY CAR" },
            color = statusColor,
            fontSize = 13.sp,
            letterSpacing = 0.8.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 20.dp, top = 10.dp)
        )

        Text(
            text = time,
            color = statusColor,
            fontSize = 13.sp,
            letterSpacing = 0.8.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp)
        )

        Text(
            text = date,
            color = statusColor,
            fontSize = 13.sp,
            letterSpacing = 0.8.sp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 20.dp, top = 10.dp)
        )
    }
}
