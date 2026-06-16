package com.openlauncher.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlauncher.app.data.AppSettings
import com.openlauncher.app.data.ClockStyle
import com.openlauncher.app.data.DayNightMode
import com.openlauncher.app.data.GradientDirection
import com.openlauncher.app.ui.theme.LocalDayMode

@Composable
internal fun SettingsAppearancePage(
    settings: AppSettings,
    accent: Color,
    onUpdate: (AppSettings.() -> AppSettings) -> Unit,
    onShowAccentPicker: () -> Unit,
    onShowBgPicker: () -> Unit,
    onShowGradientEndPicker: () -> Unit,
    onShowFontColorPicker: () -> Unit,
    onPickWallpaper: () -> Unit
) {
    val isDayMode = LocalDayMode.current

// ── Appearance ───────────────────────────────────────────────────────
SettingsSection("Appearance") {
    // Display Mode
    SettingsRow(
        label    = "Display Mode",
        sublabel = when (settings.dayNightMode) {
            DayNightMode.DARK   -> "Always dark"
            DayNightMode.LIGHT  -> "Always light"
            DayNightMode.AUTO   -> "Sunrise / sunset"
            DayNightMode.SYSTEM -> "Follows system theme"
        },
        icon = when (settings.dayNightMode) {
            DayNightMode.DARK   -> Icons.Default.NightlightRound
            DayNightMode.LIGHT  -> Icons.Default.LightMode
            DayNightMode.AUTO   -> Icons.Default.Brightness4
            DayNightMode.SYSTEM -> Icons.Default.PhoneAndroid
        }
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            DayNightMode.entries.forEach { mode ->
                FilterChip(
                    selected = settings.dayNightMode == mode,
                    onClick  = { onUpdate { copy(dayNightMode = mode) } },
                    label    = {
                        Text(
                            text      = when (mode) {
                                DayNightMode.DARK   -> "Dark"
                                DayNightMode.LIGHT  -> "Light"
                                DayNightMode.AUTO   -> "Sunset"
                                DayNightMode.SYSTEM -> "System"
                            },
                            fontSize  = 9.sp,
                            letterSpacing = 0.5.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent,
                        selectedLabelColor     = Color.Black
                    )
                )
            }
        }
    }

    SettingsDivider()

    SettingsRow(
        label    = "Clock Style",
        sublabel = when (settings.clockStyle) {
            ClockStyle.DIGITAL -> "Digital"
            ClockStyle.ANALOG  -> "Analog"
        },
        icon     = Icons.Default.Schedule
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            ClockStyle.entries.forEach { style ->
                FilterChip(
                    selected = settings.clockStyle == style,
                    onClick  = { onUpdate { copy(clockStyle = style) } },
                    label    = {
                        Text(
                            text = when (style) {
                                ClockStyle.DIGITAL -> "Digital"
                                ClockStyle.ANALOG  -> "Analog"
                            },
                            fontSize = 9.sp,
                            letterSpacing = 0.5.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent,
                        selectedLabelColor     = Color.Black
                    )
                )
            }
        }
    }

    SettingsDivider()

    // Accent color
    SettingsRow(
        label    = "Accent Color",
        sublabel = "UI highlight color",
        icon     = Icons.Default.Palette
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(settings.accentColor))
                .clickable { onShowAccentPicker() }
        )
    }

    SettingsDivider()

    // Background color + gradient
    SettingsRow(
        label    = "Background",
        sublabel = if (settings.useGradient) "Gradient" else "Solid color",
        icon     = Icons.Default.FormatColorFill
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment     = Alignment.CenterVertically
        ) {
            // Start color swatch
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(settings.backgroundColor))
                    .clickable { onShowBgPicker() }
            )
            if (settings.useGradient) {
                androidx.compose.material3.Icon(
                    Icons.Default.ArrowForward, null,
                    tint = if (isDayMode) Color(0xFF999999) else Color(0xFF555555), modifier = Modifier.size(14.dp)
                )
                // End color swatch
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(settings.gradientEndColor))
                        .clickable { onShowGradientEndPicker() }
                )
            }
            if (settings.useCustomBackgroundColor) {
                TextButton(
                    onClick = {
                        onUpdate {
                            copy(
                                useCustomBackgroundColor = false,
                                backgroundColor = Color.Black.toArgb(),
                                useGradient = false
                            )
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text("DEFAULT", color = accent, fontSize = 9.sp, letterSpacing = 1.sp)
                }
            }
        }
    }

    SettingsDivider()

    // Font Color row
    SettingsRow(
        label    = "Font Color",
        sublabel = "Custom text color in dark mode",
        icon     = Icons.Default.FormatSize
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(settings.fontColor))
                .clickable { onShowFontColorPicker() }
        )
    }

    SettingsDivider()

    SettingsRow(label = "Use Gradient", sublabel = "Blend two colors as background", icon = Icons.Default.Gradient) {
        Switch(checked = settings.useGradient,
            onCheckedChange = { onUpdate { copy(useGradient = it) } },
            colors = switchColors(accent))
    }

    if (settings.useGradient) {
        SettingsDivider()
        SettingsRow(
            label    = "Gradient Direction",
            sublabel = when (settings.gradientDirection) {
                GradientDirection.TOP_TO_BOTTOM -> "Top to Bottom"
                GradientDirection.LEFT_TO_RIGHT -> "Left to Right"
                GradientDirection.DIAGONAL      -> "Diagonal (Linear)"
                GradientDirection.RADIAL        -> "Radial (Circular)"
            },
            icon     = Icons.Default.TrendingFlat
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                GradientDirection.entries.forEach { dir ->
                    FilterChip(
                        selected = settings.gradientDirection == dir,
                        onClick  = { onUpdate { copy(gradientDirection = dir) } },
                        label    = {
                            Text(
                                text      = when (dir) {
                                    GradientDirection.TOP_TO_BOTTOM -> "Vertical"
                                    GradientDirection.LEFT_TO_RIGHT -> "Horizontal"
                                    GradientDirection.DIAGONAL      -> "Diagonal"
                                    GradientDirection.RADIAL        -> "Radial"
                                },
                                fontSize  = 9.sp,
                                letterSpacing = 0.5.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent,
                            selectedLabelColor     = Color.Black
                        )
                    )
                }
            }
        }
    }

    SettingsDivider()

    // Wallpaper
    SettingsButton(
        label    = "Set Wallpaper",
        sublabel = if (settings.wallpaperUri.isNotEmpty()) "Custom wallpaper active" else "Choose image from gallery",
        icon     = Icons.Default.Wallpaper,
        accent   = accent,
        onClick  = { onPickWallpaper() }
    )
    if (settings.wallpaperUri.isNotEmpty()) {
        Column {
            SettingsRow(
                label    = "Wallpaper Dim",
                sublabel = "${"%.0f".format(settings.wallpaperDim * 100)}%",
                icon     = Icons.Default.BrightnessLow
            ) {}
            Slider(
                value         = settings.wallpaperDim,
                onValueChange = { onUpdate { copy(wallpaperDim = it) } },
                valueRange    = 0f..0.95f,
                steps         = 18,
                colors        = sliderColors(accent),
                modifier      = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(4.dp))
            TextButton(
                onClick  = { onUpdate { copy(wallpaperUri = "") } },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("REMOVE WALLPAPER", color = Color(0xFF993333), fontSize = 9.sp, letterSpacing = 1.sp)
            }
        }
    }
}

// ── Typography ───────────────────────────────────────────────────────
SettingsSection("Typography") {
    SettingsRow(label = "Font", sublabel = fontDisplayName(settings.appFont), icon = Icons.Default.FontDownload) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            com.openlauncher.app.data.AppFont.entries.forEach { font ->
                FilterChip(
                    selected = settings.appFont == font,
                    onClick  = { onUpdate { copy(appFont = font) } },
                    label    = { Text(fontDisplayName(font), fontSize = 9.sp, letterSpacing = 0.5.sp) },
                    colors   = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent,
                        selectedLabelColor     = Color.Black
                    )
                )
            }
        }
    }

    SettingsDivider()

    SettingsRow(label = "Bold Font", sublabel = "Heavier weight across all text", icon = Icons.Default.FormatBold) {
        Switch(
            checked         = settings.fontBold,
            onCheckedChange = { onUpdate { copy(fontBold = it) } },
            colors          = switchColors(accent)
        )
    }

    SettingsDivider()

    Column {
        SettingsRow(
            label    = "Text Scale",
            sublabel = "${"%.0f".format(settings.textScale * 100)}%",
            icon     = Icons.Default.TextFields
        ) {}
        Slider(
            value         = settings.textScale,
            onValueChange = { onUpdate { copy(textScale = it) } },
            valueRange    = 0.8f..1.4f,
            steps         = 5,
            colors        = sliderColors(accent),
            modifier      = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )
    }

    SettingsDivider()

    Column {
        SettingsRow(
            label    = "UI Scale",
            sublabel = "${"%.0f".format(settings.uiScale * 100)}%  — scales all elements",
            icon     = Icons.Default.ZoomIn
        ) {}
        Slider(
            value         = settings.uiScale,
            onValueChange = { onUpdate { copy(uiScale = it) } },
            valueRange    = 0.7f..1.5f,
            steps         = 7,
            colors        = sliderColors(accent),
            modifier      = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )
    }
}
}
