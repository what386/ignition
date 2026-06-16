package com.openlauncher.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.openlauncher.app.data.AppSettings
import com.openlauncher.app.ui.widget.CompassStrip

@Composable
fun HomeScreen(
    settings: AppSettings,
    bearing: Float,
    isDayMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val accent = Color(settings.accentColor)
    val panelBg = when {
        isDayMode -> Color(0xFFFFFFFF)
        settings.wallpaperUri.isNotEmpty() -> Color(0x66000000)
        else -> Color.Black.copy(alpha = 0.18f)
    }

    Column(modifier = modifier.fillMaxSize()) {
        CompassStrip(
            bearing = (bearing + settings.compassOffset + 360f) % 360f,
            accent = accent,
            isDayMode = isDayMode,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 20.dp, vertical = 4.dp)
        )

        HorizontalDivider(color = if (isDayMode) Color(0xFFCCCCCC) else Color(0xFF141414))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
                .background(panelBg)
        )
    }
}
