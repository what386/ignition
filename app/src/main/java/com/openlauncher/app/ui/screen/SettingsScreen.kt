package com.openlauncher.app.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlauncher.app.data.AppSettings
import com.openlauncher.app.ui.components.ColorPickerDialog
import com.openlauncher.app.ui.components.ConfirmDialog
import com.openlauncher.app.ui.theme.LocalDayMode

@Composable
fun SettingsScreen(
    settings: AppSettings,
    accent: Color,
    onUpdate: (AppSettings.() -> AppSettings) -> Unit,
    onReset: () -> Unit,
    onAssignCarPlay: () -> Unit,
    onAssignAndroidAuto: () -> Unit,
    onAssignPip: () -> Unit,
    onAssignRadio: () -> Unit,
    onClearCarPlay: () -> Unit,
    onClearAndroidAuto: () -> Unit,
    onClearPip: () -> Unit,
    onClearRadio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showResetDialog by remember { mutableStateOf(false) }
    var showAccentPicker by remember { mutableStateOf(false) }
    var showBgPicker by remember { mutableStateOf(false) }
    var showGradientEndPicker by remember { mutableStateOf(false) }
    var showFontColorPicker by remember { mutableStateOf(false) }
    var selectedPage by remember { mutableStateOf(SettingsPage.SETUP) }

    val wallpaperPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onUpdate { copy(wallpaperUri = it.toString()) }
        }
    }

    val isDayMode = LocalDayMode.current
    val screenBg = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(screenBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "SETTINGS",
                style = MaterialTheme.typography.titleLarge,
                color = if (isDayMode) Color(0xFF111111) else accent,
                letterSpacing = 3.sp,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(4.dp))

            SettingsPageSelector(
                selectedPage = selectedPage,
                accent = accent,
                onSelect = { selectedPage = it }
            )

            when (selectedPage) {
                SettingsPage.SETUP -> SettingsSetupPage(
                    settings = settings,
                    accent = accent,
                    onUpdate = onUpdate,
                    onAssignCarPlay = onAssignCarPlay,
                    onAssignAndroidAuto = onAssignAndroidAuto,
                    onAssignPip = onAssignPip,
                    onAssignRadio = onAssignRadio,
                    onClearCarPlay = onClearCarPlay,
                    onClearAndroidAuto = onClearAndroidAuto,
                    onClearPip = onClearPip,
                    onClearRadio = onClearRadio
                )
                SettingsPage.APPEARANCE -> SettingsAppearancePage(
                    settings = settings,
                    accent = accent,
                    onUpdate = onUpdate,
                    onShowAccentPicker = { showAccentPicker = true },
                    onShowBgPicker = { showBgPicker = true },
                    onShowGradientEndPicker = { showGradientEndPicker = true },
                    onShowFontColorPicker = { showFontColorPicker = true },
                    onPickWallpaper = { wallpaperPicker.launch(arrayOf("image/*")) }
                )
                SettingsPage.SYSTEM -> SettingsSystemPage(
                    settings = settings,
                    accent = accent,
                    onUpdate = onUpdate,
                    onResetClick = { showResetDialog = true }
                )
            }

            Spacer(Modifier.height(32.dp))

            Text(
                text = "v0.0.5  ·  Made by David Lam  ·  2026",
                color = if (isDayMode) Color(0xFFAAAAAA) else Color(0xFF2A2A2A),
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 16.dp)
            )
        }
    }

    if (showResetDialog) {
        ConfirmDialog(
            title = "Reset Settings",
            message = "Are you sure you want to reset all settings to default? This cannot be undone.",
            confirmLabel = "Reset",
            onConfirm = { onReset(); showResetDialog = false },
            onDismiss = { showResetDialog = false }
        )
    }

    if (showAccentPicker) {
        ColorPickerDialog(
            title = "Accent Color",
            initialColor = Color(settings.accentColor),
            onColorSelected = { c -> onUpdate { copy(accentColor = c.toArgb()) } },
            onDismiss = { showAccentPicker = false }
        )
    }

    if (showBgPicker) {
        ColorPickerDialog(
            title = "Background Color",
            initialColor = Color(settings.backgroundColor),
            onColorSelected = { c ->
                onUpdate {
                    copy(
                        backgroundColor = c.toArgb(),
                        useCustomBackgroundColor = true
                    )
                }
            },
            onDismiss = { showBgPicker = false }
        )
    }

    if (showGradientEndPicker) {
        ColorPickerDialog(
            title = "Gradient End Color",
            initialColor = Color(settings.gradientEndColor),
            onColorSelected = { c ->
                onUpdate {
                    copy(
                        gradientEndColor = c.toArgb(),
                        useCustomBackgroundColor = true
                    )
                }
            },
            onDismiss = { showGradientEndPicker = false }
        )
    }

    if (showFontColorPicker) {
        ColorPickerDialog(
            title = "Font Color",
            initialColor = Color(settings.fontColor),
            onColorSelected = { c -> onUpdate { copy(fontColor = c.toArgb()) } },
            onDismiss = { showFontColorPicker = false }
        )
    }
}
