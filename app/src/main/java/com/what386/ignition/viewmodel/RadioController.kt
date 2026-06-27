package com.what386.ignition.viewmodel

import android.app.Application
import android.content.Intent
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings as AndroidSettings
import com.what386.ignition.data.AppSettings
import com.what386.ignition.model.NowPlayingState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HardwareRadioState(
    val band: String,
    val freq: String,
    val stationName: String? = null,
    val canTune: Boolean = false
) {
    val display get() = "$band  $freq"
    val isAm get() = band.equals("AM", ignoreCase = true)
}

internal class RadioController(
    private val application: Application,
    private val scope: CoroutineScope,
    private val settings: StateFlow<AppSettings>,
    private val nowPlaying: StateFlow<NowPlayingState?>
) {
    private val _mcuRadio = MutableStateFlow<HardwareRadioState?>(null)
    private var radioObserver: ContentObserver? = null

    private fun packageInstalled(pkg: String) = runCatching {
        application.packageManager.getPackageInfo(pkg, 0)
    }.isSuccess

    private val hasSzchoicewayMcu: Boolean by lazy {
        packageInstalled("com.szchoiceway.radio") ||
            packageInstalled("com.szchoiceway.eventcenter") ||
            runCatching {
                AndroidSettings.Global.getString(
                    application.contentResolver, "SYS_MEDIA_INFO_JSON"
                ) != null
            }.getOrDefault(false)
    }

    val hardwareRadio: StateFlow<HardwareRadioState?> =
        combine(_mcuRadio, nowPlaying, settings) { mcu, np, _ ->
            mcu ?: np?.let { parseSessionRadio(it) }
        }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        if (hasSzchoicewayMcu) startHardwareRadioObserver()
    }

    private fun parseRadioJson(): HardwareRadioState? {
        return try {
            val json = AndroidSettings.Global.getString(
                application.contentResolver, "SYS_MEDIA_INFO_JSON"
            ) ?: return null
            val title = org.json.JSONObject(json).optString("mediaTitle", "")
            if (title.isEmpty()) return null
            val parts = title.trim().split("\\s+".toRegex())
            if (parts.size < 2) return null
            HardwareRadioState(band = parts[0], freq = parts[1], canTune = true)
        } catch (e: Exception) {
            android.util.Log.e("RadioMcu", "parseRadioJson error", e)
            null
        }
    }

    private fun startHardwareRadioObserver() {
        if (radioObserver != null) return
        _mcuRadio.value = parseRadioJson()
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                _mcuRadio.value = parseRadioJson()
            }
        }
        application.contentResolver.registerContentObserver(
            AndroidSettings.Global.getUriFor("SYS_MEDIA_INFO_JSON"),
            false,
            observer
        )
        radioObserver = observer
    }

    private fun looksLikeRadioPackage(pkg: String): Boolean {
        val p = pkg.lowercase()
        return "radio" in p || "fmradio" in p || "tuner" in p || p.endsWith(".fm") || ".fm." in p
    }

    private fun isRadioSessionPackage(pkg: String): Boolean {
        val assigned = settings.value.radioPackage
        return if (assigned.isNotEmpty()) pkg == assigned else looksLikeRadioPackage(pkg)
    }

    private val sessionFreqPattern =
        Regex("""(?:\b(FM\s?\d?|AM)\b)?\s*(\d{2,4}(?:[.,]\d{1,2})?)\s*(MHz|kHz)?""", RegexOption.IGNORE_CASE)

    private fun parseSessionRadio(np: NowPlayingState): HardwareRadioState? {
        val pkg = np.controller?.packageName ?: return null
        if (!isRadioSessionPackage(pkg)) return null

        val text = listOf(np.title, np.artist)
            .filter { it.isNotBlank() && it != "Unknown" }
            .joinToString("  ")
        val match = sessionFreqPattern.find(text)
        val rawFreq = match?.groupValues?.get(2)?.replace(',', '.')?.takeIf { it.isNotEmpty() }
        val freqVal = rawFreq?.toFloatOrNull()
        val explicitBand = match?.groupValues?.get(1)?.replace(" ", "")?.uppercase().orEmpty()
        val band = when {
            explicitBand.isNotEmpty() -> explicitBand
            freqVal != null && freqVal in 520f..1710f -> "AM"
            else -> "FM"
        }
        val station = (if (match != null) text.replace(match.value, "") else text)
            .trim(' ', '-', '|', '/', '•')
            .takeIf { it.isNotBlank() }
        return HardwareRadioState(band = band, freq = rawFreq ?: "—", stationName = station, canTune = false)
    }

    private fun radioSessionController() = nowPlaying.value?.controller?.takeIf { c ->
        c.packageName?.let { isRadioSessionPackage(it) } == true
    }

    private fun sendMcuByteArray(bytes: ByteArray) {
        runCatching {
            val intent = Intent("com.szchoiceway.eventcenter.EventUtils.ACTION_MCU_CMD_EVENT").apply {
                putExtra("EventUtils.MCU_CMD_DATA", bytes)
            }
            application.sendBroadcast(intent)
        }
    }

    private fun sendMcuBytes(vararg bytes: Byte) = sendMcuByteArray(bytes)

    fun radioTune(band: String, freqMhz: Float) {
        if (!hasSzchoicewayMcu) return
        val bandByte = when (band) {
            "FM3" -> 0x03.toByte()
            "AM" -> 0x04.toByte()
            else -> 0x01.toByte()
        }
        val bankStr = if (band == "FM2") "02" else "01"
        val freqStr = if (band == "AM") {
            String.format(java.util.Locale.US, "%.0f", freqMhz)
        } else {
            String.format(java.util.Locale.US, "%.1f", freqMhz)
        }
        val padding = 9 - freqStr.length
        val header = byteArrayOf(0x5a.toByte(), 0xa5.toByte(), 0x0d.toByte())
        val data = byteArrayOf(
            0x91.toByte(),
            bandByte,
            bankStr[0].code.toByte(),
            bankStr[1].code.toByte()
        ) + ByteArray(padding) + freqStr.map { it.code.toByte() }.toByteArray()
        val frame = header + data
        val checksum = (frame.sumOf { it.toInt() and 0xFF } and 0xFF).toByte()
        val finalPayload = byteArrayOf(0x0d.toByte(), 0x08.toByte()) + frame + byteArrayOf(checksum)
        sendMcuByteArray(finalPayload)
    }

    private val mcuActive get() = _mcuRadio.value != null

    fun radioSeekUp() {
        if (mcuActive) sendMcuBytes(0x02, 0x0f) else radioSessionController()?.transportControls?.skipToNext()
    }

    fun radioSeekDown() {
        if (mcuActive) sendMcuBytes(0x02, 0x0e) else radioSessionController()?.transportControls?.skipToPrevious()
    }

    fun radioCycleFm() {
        if (mcuActive) sendMcuBytes(0x02, 0x1e)
    }

    fun radioSwitchAm() {
        if (mcuActive) sendMcuBytes(0x02, 0x1f)
    }

    fun radioStart() {
        sendMcuBytes(0x01, 0x01)
    }

    fun radioStop() {
        sendMcuBytes(0x01, 0x63)
    }

    fun stopHardwareRadioApp() {
        if (mcuActive) radioStop() else radioSessionController()?.transportControls?.pause()
    }

    fun launchHardwareRadioApp() {
        if (hasSzchoicewayMcu) radioStart()
        val pkg = settings.value.radioPackage.ifEmpty {
            when {
                hasSzchoicewayMcu -> "com.szchoiceway.radio"
                else -> radioSessionController()?.packageName ?: ""
            }
        }
        if (pkg.isNotEmpty()) {
            runCatching {
                val intent = application.packageManager
                    .getLaunchIntentForPackage(pkg)
                    ?: Intent(Intent.ACTION_MAIN).apply {
                        `package` = pkg
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                application.startActivity(intent)
            }
        }
        radioSessionController()?.transportControls?.play()
    }

    fun clear() {
        radioObserver?.let { application.contentResolver.unregisterContentObserver(it) }
        radioObserver = null
    }
}
