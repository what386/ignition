package com.openlauncher.app.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import com.openlauncher.app.model.AppInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

internal class AppCatalogController(
    private val application: Application,
    private val scope: CoroutineScope
) {
    private val _apps = MutableStateFlow<List<AppInfo>>(emptyList())
    val apps: StateFlow<List<AppInfo>> = _apps

    private val _appsLoading = MutableStateFlow(false)
    val appsLoading: StateFlow<Boolean> = _appsLoading

    fun loadInstalledApps() {
        if (_appsLoading.value) return
        scope.launch(Dispatchers.IO) {
            _appsLoading.value = true
            try {
                val pm = application.packageManager

                // Same source Android Settings uses; includes head-unit helper apps
                // that may not expose a normal launcher activity.
                _apps.value = pm.getInstalledApplications(0)
                    .mapNotNull { appInfo ->
                        try {
                            val label = pm.getApplicationLabel(appInfo).toString()
                            if (label.isBlank()) return@mapNotNull null
                            AppInfo(
                                packageName = appInfo.packageName,
                                appName = label,
                                icon = pm.getApplicationIcon(appInfo),
                                isSystemApp = (appInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
                            )
                        } catch (_: Exception) {
                            null
                        }
                    }
                    .distinctBy { it.packageName }
                    .sortedBy { it.appName }
            } finally {
                _appsLoading.value = false
            }
        }
    }

    fun launchApp(packageName: String) {
        val pm = application.packageManager
        val intent = pm.getLaunchIntentForPackage(packageName)
            ?: pm.queryIntentActivities(
                Intent(Intent.ACTION_MAIN).setPackage(packageName), 0
            ).firstOrNull()?.activityInfo?.let { ai ->
                Intent(Intent.ACTION_MAIN).apply {
                    setClassName(ai.packageName, ai.name)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
        }
        intent?.let { application.startActivity(it) }
    }

    fun requestUninstall(packageName: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_DELETE, Uri.parse("package:$packageName"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            application.startActivity(intent)
        }
    }
}
