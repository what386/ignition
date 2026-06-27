package com.what386.ignition.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.what386.ignition.model.AppInfo
import com.what386.ignition.ui.theme.LocalDayMode

private enum class AppFilter { USER, SYSTEM, ALL }

private val TILE_RADIUS = RoundedCornerShape(4.dp)

@Composable
fun AppLibraryScreen(
    apps: List<AppInfo>,
    isLoading: Boolean,
    isPickerMode: Boolean,
    pickerSlot: Int?,
    isAppAssignmentPickerMode: Boolean,
    appAssignmentPickerLabel: String = "CHOOSE APP",
    accent: Color,
    onAppClick: (AppInfo) -> Unit,
    onAddToSidebar: (AppInfo) -> Unit,
    onUninstall: (AppInfo) -> Unit,
    onPickerSelect: (Int, AppInfo) -> Unit,
    onAppAssignmentSelect: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDayMode     = LocalDayMode.current
    val screenBg      = MaterialTheme.colorScheme.background
    val headerColor   = MaterialTheme.colorScheme.onBackground
    val placeholderC  = if (isDayMode) Color(0xFF999999) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
    val dividerColor  = if (isDayMode) Color(0xFFCCCCCC) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f)
    val emptyColor    = if (isDayMode) Color(0xFF888888) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
    val fieldTextC    = MaterialTheme.colorScheme.onBackground
    val fieldBorderU  = if (isDayMode) Color(0xFFCCCCCC) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f)

    val anyPickerMode = isPickerMode || isAppAssignmentPickerMode
    var query     by remember { mutableStateOf("") }
    var appFilter by remember { mutableStateOf(AppFilter.USER) }

    val filtered = remember(apps, query, appFilter, anyPickerMode) {
        val byName = if (query.isBlank()) apps
                     else apps.filter { it.appName.contains(query, ignoreCase = true) }
        // In picker mode always show everything so shortcuts can be set to any app
        if (anyPickerMode) byName
        else when (appFilter) {
            AppFilter.USER   -> byName.filter { !it.isSystemApp }
            AppFilter.SYSTEM -> byName.filter { it.isSystemApp }
            AppFilter.ALL    -> byName
        }
    }

    Column(modifier = modifier.fillMaxSize().background(screenBg)) {
        // ── Header ─────────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text          = when {
                    isAppAssignmentPickerMode -> appAssignmentPickerLabel
                    anyPickerMode       -> "CHOOSE APP"
                    else                -> "APPS"
                },
                style         = MaterialTheme.typography.titleLarge,
                color         = if (anyPickerMode) accent else headerColor,
                letterSpacing = 3.sp,
                fontSize      = 16.sp
            )
            if (!anyPickerMode) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = appFilter == filter,
                            onClick  = { appFilter = filter },
                            modifier = Modifier.heightIn(min = 48.dp),
                            label    = {
                                Text(
                                    when (filter) {
                                        AppFilter.USER   -> "Installed"
                                        AppFilter.SYSTEM -> "System"
                                        AppFilter.ALL    -> "All"
                                    },
                                    fontSize = 11.sp,
                                    letterSpacing = 0.5.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent,
                                selectedLabelColor     = Color.Black,
                                labelColor             = placeholderC
                            )
                        )
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            var searchFocused by remember { mutableStateOf(false) }
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .width(260.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .border(1.dp, if (searchFocused) accent else fieldBorderU, RoundedCornerShape(4.dp))
                    .padding(horizontal = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Search, null, tint = placeholderC, modifier = Modifier.size(18.dp))
                    BasicTextField(
                        value         = query,
                        onValueChange = { query = it },
                        singleLine    = true,
                        textStyle     = TextStyle(color = fieldTextC, fontSize = 15.sp),
                        cursorBrush   = SolidColor(accent),
                        modifier      = Modifier
                            .weight(1f)
                            .onFocusChanged { searchFocused = it.isFocused },
                        decorationBox = { inner ->
                            Box {
                                if (query.isEmpty()) Text("Search...", color = placeholderC, fontSize = 15.sp)
                                inner()
                            }
                        }
                    )
                }
            }
        }

        HorizontalDivider(color = dividerColor)

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = accent, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            }
            return@Column
        }

        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No apps found", color = emptyColor, letterSpacing = 1.sp, fontSize = 12.sp)
            }
            return@Column
        }

        // ── App grid ────────────────────────────────────────────────────────────
        LazyVerticalGrid(
            columns               = GridCells.Adaptive(minSize = 132.dp),
            contentPadding        = PaddingValues(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement   = Arrangement.spacedBy(8.dp),
            modifier              = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.packageName }) { app ->
                AppTile(
                    app     = app,
                    accent  = accent,
                    actionsEnabled = !anyPickerMode,
                    onClick = {
                        when {
                            isAppAssignmentPickerMode      -> onAppAssignmentSelect(app)
                            isPickerMode && pickerSlot != null -> onPickerSelect(pickerSlot, app)
                            else                           -> onAppClick(app)
                        }
                    },
                    onAddToSidebar = { onAddToSidebar(app) },
                    onUninstall = { onUninstall(app) }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppTile(
    app: AppInfo,
    accent: Color,
    actionsEnabled: Boolean,
    onClick: () -> Unit,
    onAddToSidebar: () -> Unit,
    onUninstall: () -> Unit
) {
    val isDayMode  = LocalDayMode.current
    val tileBg     = if (isDayMode) Color(0xFFFFFFFF) else Color(0xFF0B0B0B)
    val tileBorder = if (isDayMode) Color(0xFFCCCCCC) else Color(0xFF1A1A1A)
    var menuOpen by remember { mutableStateOf(false) }

    Box {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .aspectRatio(1f)
                .clip(TILE_RADIUS)
                .background(tileBg)
                .border(1.dp, tileBorder, TILE_RADIUS)
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = { if (actionsEnabled) menuOpen = true }
                )
                .padding(10.dp)
        ) {
            val bmp = remember(app.packageName) {
                try { app.icon.toBitmap(96, 96) } catch (_: Exception) { null }
            }
            if (bmp != null) {
                androidx.compose.foundation.Image(
                    painter            = BitmapPainter(bmp.asImageBitmap()),
                    contentDescription = app.appName,
                    modifier           = Modifier.size(48.dp)
                )
            } else {
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    Text(app.appName.take(1).uppercase(), color = accent, fontSize = 22.sp)
                }
            }
            Spacer(Modifier.height(7.dp))
            Text(
                text          = app.appName.uppercase(),
                style         = MaterialTheme.typography.labelSmall,
                color         = if (isDayMode) Color(0xFF666666) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                maxLines      = 2,
                overflow      = TextOverflow.Ellipsis,
                textAlign     = TextAlign.Center,
                letterSpacing = 0.8.sp,
                fontSize      = 10.sp,
                lineHeight    = 12.sp
            )
        }

        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false }
        ) {
            DropdownMenuItem(
                text = { Text("Add to sidebar", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.PushPin, null, tint = accent) },
                onClick = {
                    menuOpen = false
                    onAddToSidebar()
                }
            )
            DropdownMenuItem(
                text = { Text("Uninstall", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Delete, null, tint = Color(0xFFCC4444)) },
                onClick = {
                    menuOpen = false
                    onUninstall()
                }
            )
        }
    }
}
