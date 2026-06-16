package com.openlauncher.app.ui.screen

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlauncher.app.data.AppSettings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun SettingsSystemPage(
    settings: AppSettings,
    accent: Color,
    onUpdate: (AppSettings.() -> AppSettings) -> Unit,
    onResetClick: () -> Unit
) {
    val context = LocalContext.current

// ── GPS & Calibration ───────────────────────────────────────────────
SettingsSection("GPS & Calibration") {
    var calibrationStatus by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()
    var isCalibratingCompass by remember { mutableStateOf(false) }
    var compassCountdown by remember { mutableIntStateOf(0) }

    // 1. Reset A-GPS Button
    SettingsButton(
        label    = "Reset A-GPS Assistance Data",
        sublabel = calibrationStatus ?: "Forces cold start to download fresh satellite orbits entirely offline",
        icon     = Icons.Default.MyLocation,
        accent   = accent,
        onClick  = {
            calibrationStatus = "Clearing A-GPS cache..."
            val lm = context.getSystemService(android.content.Context.LOCATION_SERVICE) as android.location.LocationManager
            var success = false
            try {
                // "delete_aiding_data" is the command AOSP's GPS provider
                // actually recognizes (requires ACCESS_LOCATION_EXTRA_COMMANDS)
                success = lm.sendExtraCommand(android.location.LocationManager.GPS_PROVIDER, "delete_aiding_data", android.os.Bundle())
                lm.sendExtraCommand(android.location.LocationManager.GPS_PROVIDER, "force_xtra_injection", null)
                lm.sendExtraCommand(android.location.LocationManager.GPS_PROVIDER, "force_time_injection", null)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            calibrationStatus = if (success) {
                "Cold start forced — go outdoors for a fresh satellite lock (2–3 min)"
            } else {
                "Not supported by this device's GPS driver — no data was cleared"
            }
        }
    )
    
    SettingsDivider()
    
    // 2. Drive-in-circles magnetometer sweep. Android's sensor stack
    // self-calibrates the magnetometer continuously — the circles feed it
    // diverse readings. The timer guides the sweep; it does not (and
    // cannot) apply offsets itself, so the message must not claim it did.
    SettingsButton(
        label    = "Magnetometer Sweep (Parking Lot)",
        sublabel = if (isCalibratingCompass) {
            "Sweep active: Drive slowly in two 360° circles... (${compassCountdown}s remaining)"
        } else {
            "Guided sweep — Android self-calibrates the compass while you circle"
        },
        icon     = Icons.Default.Navigation,
        accent   = if (isCalibratingCompass) Color.Green else accent,
        onClick  = {
            if (!isCalibratingCompass) {
                isCalibratingCompass = true
                compassCountdown = 30
                coroutineScope.launch {
                    while (compassCountdown > 0) {
                        delay(1000)
                        compassCountdown--
                    }
                    isCalibratingCompass = false
                    calibrationStatus = "Sweep complete — check the compass widget; if heading is still off, use the manual offset below"
                }
            }
        }
    )

    SettingsDivider()

    // 4. Manual Compass Heading Offset Slider
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        SettingsRow(
            label    = "Compass Heading Offset",
            sublabel = "Manual Alignment: ${if (settings.compassOffset >= 0) "+" else ""}${settings.compassOffset.toInt()}°  — aligns compass with vehicle front",
            icon     = Icons.Default.Explore
        ) {}
        Slider(
            value         = settings.compassOffset,
            onValueChange = { onUpdate { copy(compassOffset = it) } },
            valueRange    = -180f..180f,
            steps         = 71, // 5 degree steps: 360 / 5 - 1 = 71 steps
            colors        = sliderColors(accent),
            modifier      = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )
    }
}

// ── Updates ──────────────────────────────────────────────────────────
SettingsSection("Updates") {
    SettingsButton(
        label    = "Check for Updates",
        sublabel = "View releases on GitHub",
        icon     = Icons.Default.SystemUpdate,
        accent   = accent,
        onClick  = {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/dw2lam/openlauncher/releases"))
            context.startActivity(intent)
        }
    )
}

// ── Maintenance ──────────────────────────────────────────────────────
SettingsSection("Maintenance") {
    Spacer(Modifier.height(8.dp))
    Button(
        onClick  = { onResetClick() },
        shape    = RoundedCornerShape(4.dp),
        colors   = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A0000)),
        modifier = Modifier.fillMaxWidth().height(44.dp)
    ) {
        Icon(Icons.Default.RestartAlt, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text("Reset to Defaults", color = MaterialTheme.colorScheme.error, fontSize = 13.sp, letterSpacing = 1.sp)
    }
    Spacer(Modifier.height(8.dp))
}
}
