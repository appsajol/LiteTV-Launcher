package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import com.example.model.SystemHealthInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads only safe, public, non-invasive memory and storage metrics using ActivityManager and StatFs.
 * Never attempts to inspect, force-stop, or clear other applications' processes or tasks.
 */
class SystemMonitorRepository(private val context: Context) {

    suspend fun readSystemHealth(): SystemHealthInfo = withContext(Dispatchers.IO) {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memoryInfo)

        val ramTotal = memoryInfo.totalMem.coerceAtLeast(0L)
        val ramAvail = memoryInfo.availMem.coerceAtLeast(0L)
        val ramUsed = (ramTotal - ramAvail).coerceAtLeast(0L)

        var storageTotal = 0L
        var storageAvail = 0L
        try {
            val statFs = StatFs(Environment.getDataDirectory().path)
            storageTotal = statFs.totalBytes.coerceAtLeast(0L)
            storageAvail = statFs.availableBytes.coerceAtLeast(0L)
        } catch (_: Exception) {
            // Leave zeroes if StatFs is unavailable in restricted test environments
        }
        val storageUsed = (storageTotal - storageAvail).coerceAtLeast(0L)

        val manufacturer = Build.MANUFACTURER.orEmpty().trim()
        val model = Build.MODEL.orEmpty().trim()
        val displayModel = when {
            model.isEmpty() -> "Android TV"
            manufacturer.isNotEmpty() && !model.startsWith(manufacturer, ignoreCase = true) ->
                "$manufacturer $model"
            else -> model
        }

        SystemHealthInfo(
            ramUsedBytes = ramUsed,
            ramTotalBytes = ramTotal,
            ramAvailableBytes = ramAvail,
            isLowMemory = memoryInfo.lowMemory,
            lowMemThresholdBytes = memoryInfo.threshold.coerceAtLeast(0L),
            storageUsedBytes = storageUsed,
            storageTotalBytes = storageTotal,
            storageAvailableBytes = storageAvail,
            deviceModel = displayModel,
            androidRelease = Build.VERSION.RELEASE ?: "14",
            sdkInt = Build.VERSION.SDK_INT,
            primaryAbi = Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a"
        )
    }
}
