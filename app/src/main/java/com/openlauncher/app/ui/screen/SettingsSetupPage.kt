package com.openlauncher.app.ui.screen

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.platform.LocalContext
import com.openlauncher.app.data.AppSettings
import com.openlauncher.app.data.ShortcutConfig
import com.openlauncher.app.data.SidebarPosition
import com.openlauncher.app.data.UnitSystem
import com.openlauncher.app.ui.theme.LocalDayMode

@Composable
internal fun SettingsSetupPage(
    settings: AppSettings,
    accent: Color,
    onUpdate: (AppSettings.() -> AppSettings) -> Unit,
    onAssignCarPlay: () -> Unit,
    onAssignAndroidAuto: () -> Unit,
    onAssignPip: () -> Unit,
    onAssignRadio: () -> Unit,
    onClearCarPlay: () -> Unit,
    onClearAndroidAuto: () -> Unit,
    onClearPip: () -> Unit,
    onClearRadio: () -> Unit
) {
    val context = LocalContext.current
    val isDayMode = LocalDayMode.current

// ── Permissions ──────────────────────────────────────────────────────
SettingsSection("Permissions") {
    val isMediaConnected by com.openlauncher.app.service.MediaListenerService.isConnected.collectAsState()

    // Bumped on ON_RESUME so statuses refresh when the user returns from
    // system settings (recomposition alone doesn't re-run these checks)
    var permissionRefresh by remember { mutableIntStateOf(0) }
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) permissionRefresh++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // canDrawOverlays requires API 23 — on Android 5.x the permission
    // model doesn't exist, so treat it as granted
    val canDrawOverlays = remember(permissionRefresh) {
        android.os.Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(context)
    }
    val hasLocation = remember(permissionRefresh) {
        androidx.core.content.ContextCompat.checkSelfPermission(
            context, android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }
    val isDefaultLauncher = remember(permissionRefresh) {
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        context.packageManager.resolveActivity(
            home, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY
        )?.activityInfo?.packageName == context.packageName
    }

    val homeRoleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { permissionRefresh++ }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionRefresh++ }

    SettingsButton(
        label    = "Set as Default Launcher",
        sublabel = if (isDefaultLauncher) "Active — Open Launcher is the home app"
                   else "Required so the head unit boots into Open Launcher",
        icon     = Icons.Default.Home,
        accent   = if (isDefaultLauncher) accent else Color(0xFF993333),
        onClick  = {
            // Preferred: the system home-role dialog (API 29+). Vendor ROMs
            // sometimes ship without it, so fall through to the home-settings
            // screen, then the default-apps screen.
            var launched = false
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                val rm = context.getSystemService(android.app.role.RoleManager::class.java)
                if (rm != null && rm.isRoleAvailable(android.app.role.RoleManager.ROLE_HOME) &&
                    !rm.isRoleHeld(android.app.role.RoleManager.ROLE_HOME)
                ) {
                    launched = runCatching {
                        homeRoleLauncher.launch(rm.createRequestRoleIntent(android.app.role.RoleManager.ROLE_HOME))
                    }.isSuccess
                }
            }
            if (!launched) {
                launched = runCatching {
                    context.startActivity(
                        Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }.isSuccess
            }
            if (!launched) {
                runCatching {
                    context.startActivity(
                        Intent("android.settings.MANAGE_DEFAULT_APPS_SETTINGS")
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }
        }
    )
    SettingsDivider()
    SettingsButton(
        label    = "Notification Access",
        sublabel = if (isMediaConnected) "Granted — media controls active" else "Required for Now Playing widget",
        icon     = if (isMediaConnected) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
        accent   = if (isMediaConnected) accent else Color(0xFF993333),
        onClick  = {
            context.startActivity(
                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    )
    SettingsDivider()
    SettingsButton(
        label    = "Draw Over Other Apps",
        sublabel = if (canDrawOverlays) "Granted — PIP overlay enabled" else "Required for PIP floating window",
        icon     = if (canDrawOverlays) Icons.Default.Layers else Icons.Default.LayersClear,
        accent   = if (canDrawOverlays) accent else Color(0xFF993333),
        onClick  = {
            if (android.os.Build.VERSION.SDK_INT >= 23) {
                runCatching {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }
        }
    )
    SettingsDivider()
    SettingsButton(
        label    = "Location Access",
        sublabel = if (hasLocation) "Granted — GPS, compass & weather active" else "Required for compass, speed & weather",
        icon     = if (hasLocation) Icons.Default.LocationOn else Icons.Default.LocationOff,
        accent   = if (hasLocation) accent else Color(0xFF993333),
        onClick  = {
            if (!hasLocation) {
                // Ask in-app first — previously the only grant path was the
                // onboarding flow; skipping it left GPS features dead forever
                locationPermissionLauncher.launch(arrayOf(
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION
                ))
            } else {
                runCatching {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:${context.packageName}")
                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }
        }
    )
}

// ── Vehicle Name ─────────────────────────────────────────────────────
SettingsSection("Vehicle") {
    var nameInput by remember(settings.vehicleName) { mutableStateOf(settings.vehicleName) }
    SettingsRow(
        label    = "Vehicle Name",
        sublabel = "",
        icon     = Icons.Default.DirectionsCar
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            OutlinedTextField(
                value         = nameInput,
                onValueChange = { nameInput = it },
                placeholder   = { Text("MY CAR", color = if (isDayMode) Color(0xFF999999) else Color(0xFF444444), fontSize = 12.sp) },
                singleLine    = true,
                textStyle     = LocalTextStyle.current.copy(fontSize = 12.sp, color = if (isDayMode) Color(0xFF111111) else Color.White),
                colors        = outlinedFieldColors(accent),
                modifier      = Modifier.width(140.dp)
            )
            if (nameInput != settings.vehicleName) {
                IconButton(onClick = { onUpdate { copy(vehicleName = nameInput) } }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Check, "Save", tint = accent, modifier = Modifier.size(16.dp))
                }
            }
        }
    }

    SettingsDivider()

    SettingsRow(
        label    = "Sidebar Position",
        sublabel = when (settings.sidebarPosition) {
            SidebarPosition.LEFT   -> "Left side"
            SidebarPosition.RIGHT  -> "Right side"
            SidebarPosition.BOTTOM -> "Bottom"
        },
        icon     = Icons.Default.SwapHoriz
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            SidebarPosition.entries.forEach { pos ->
                FilterChip(
                    selected = settings.sidebarPosition == pos,
                    onClick  = { onUpdate { copy(sidebarPosition = pos) } },
                    label    = {
                        Text(
                            when (pos) {
                                SidebarPosition.LEFT   -> "Left"
                                SidebarPosition.RIGHT  -> "Right"
                                SidebarPosition.BOTTOM -> "Bottom"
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

    if (settings.sidebarPosition == SidebarPosition.BOTTOM) {
        SettingsDivider()
        SettingsRow(
            label    = "Shortcuts Side",
            sublabel = if (settings.bottomBarShortcutsRight) "Right — nav buttons on left" else "Left — nav buttons on right",
            icon     = Icons.Default.FormatAlignRight
        ) {
            Switch(
                checked         = settings.bottomBarShortcutsRight,
                onCheckedChange = { onUpdate { copy(bottomBarShortcutsRight = it) } },
                colors          = switchColors(accent)
            )
        }
    }

    SettingsDivider()

    SettingsRow(
        label    = "Show Home Button",
        sublabel = if (settings.hideSidebarHomeButton) "Hidden — use the head unit's physical Home control" else "Visible in sidebar navigation",
        icon     = Icons.Default.Home
    ) {
        Switch(
            checked         = !settings.hideSidebarHomeButton,
            onCheckedChange = { onUpdate { copy(hideSidebarHomeButton = !it) } },
            colors          = switchColors(accent)
        )
    }

    SettingsDivider()

    SettingsRow(label = "Unit System", sublabel = if (settings.unitSystem == UnitSystem.METRIC) "Metric (°C, km)" else "Imperial (°F, mi)", icon = Icons.Default.Straighten) {
        Row {
            FilterChip(
                selected = settings.unitSystem == UnitSystem.METRIC,
                onClick  = { onUpdate { copy(unitSystem = UnitSystem.METRIC) } },
                label    = { Text("Metric", fontSize = 11.sp) },
                colors   = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accent,
                    selectedLabelColor     = Color.Black
                )
            )
            Spacer(Modifier.width(6.dp))
            FilterChip(
                selected = settings.unitSystem == UnitSystem.IMPERIAL,
                onClick  = { onUpdate { copy(unitSystem = UnitSystem.IMPERIAL) } },
                label    = { Text("Imperial", fontSize = 11.sp) },
                colors   = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accent,
                    selectedLabelColor     = Color.Black
                )
            )
        }
    }
}

// ── Media Apps ───────────────────────────────────────────────────────
SettingsSection("Media Apps") {
    AssignableAppRow(
        label = "CarPlay App",
        packageName = settings.carPlayPackage,
        icon = Icons.Default.PhoneAndroid,
        accent = accent,
        onAssign = onAssignCarPlay,
        onClear = onClearCarPlay
    )
    SettingsDivider()
    AssignableAppRow(
        label = "Android Auto App",
        packageName = settings.androidAutoPackage,
        icon = Icons.Default.DirectionsCar,
        accent = accent,
        onAssign = onAssignAndroidAuto,
        onClear = onClearAndroidAuto
    )
    SettingsDivider()
    AssignableAppRow(
        label = "PIP App",
        packageName = settings.pipAppPackage,
        icon = Icons.Default.PictureInPicture,
        accent = accent,
        onAssign = onAssignPip,
        onClear = onClearPip
    )
    SettingsDivider()
    AssignableAppRow(
        label = "Radio App",
        packageName = settings.radioPackage,
        icon = Icons.Default.Radio,
        accent = accent,
        onAssign = onAssignRadio,
        onClear = onClearRadio
    )
}

// ── Sidebar Shortcuts ─────────────────────────────────────────────────
SettingsSection("Sidebar") {
    settings.shortcuts.forEachIndexed { index, shortcut ->
        if (index > 0) SettingsDivider()
        SettingsRow(
            label    = "Slot ${index + 1}",
            sublabel = when {
                shortcut.label.isNotEmpty()       -> shortcut.label
                shortcut.packageName.isNotEmpty() -> shortcut.packageName
                else                              -> "Empty"
            },
            icon     = Icons.Default.Apps
        ) {
            if (settings.shortcuts.size > 1) {
                IconButton(
                    onClick  = {
                        onUpdate {
                            copy(shortcuts = shortcuts.toMutableList().also { it.removeAt(index) })
                        }
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Default.Close, null, tint = Color(0xFF993333), modifier = Modifier.size(14.dp))
                }
            }
        }
    }

    SettingsDivider()

    SettingsButton(
        label    = "Add Slot",
        sublabel = "Append an empty shortcut to the sidebar",
        icon     = Icons.Default.Add,
        accent   = accent,
        onClick  = { onUpdate { copy(shortcuts = shortcuts + ShortcutConfig()) } }
    )
}
}

@Composable
private fun AssignableAppRow(
    label: String,
    packageName: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onAssign: () -> Unit,
    onClear: () -> Unit
) {
    SettingsRow(
        label = label,
        sublabel = packageName.ifEmpty { "Not assigned" },
        icon = icon
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(
                onClick = onAssign,
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier.height(30.dp)
            ) {
                Text(if (packageName.isEmpty()) "SET" else "CHANGE", color = accent, fontSize = 9.sp, letterSpacing = 1.sp)
            }
            if (packageName.isNotEmpty()) {
                TextButton(
                    onClick = onClear,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text("CLEAR", color = Color(0xFF993333), fontSize = 9.sp, letterSpacing = 1.sp)
                }
            }
        }
    }
}
