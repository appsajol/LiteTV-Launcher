package com.example.model

import androidx.compose.runtime.Immutable

@Immutable
data class TvAppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val isTvNative: Boolean,
    val isSystemApp: Boolean,
    val isPinned: Boolean = false,
    val isInHomeDock: Boolean = false,
    val isInRowTwo: Boolean = false,
    val lastLaunchedAt: Long = 0L
)

@Immutable
data class HomeAppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val isCurrentDefault: Boolean
)

@Immutable
data class SystemHealthInfo(
    val ramUsedBytes: Long = 0L,
    val ramTotalBytes: Long = 0L,
    val ramAvailableBytes: Long = 0L,
    val isLowMemory: Boolean = false,
    val lowMemThresholdBytes: Long = 0L,
    val storageUsedBytes: Long = 0L,
    val storageTotalBytes: Long = 0L,
    val storageAvailableBytes: Long = 0L,
    val deviceModel: String = "",
    val androidRelease: String = "",
    val sdkInt: Int = 0,
    val primaryAbi: String = ""
) {
    val ramUsageFraction: Float
        get() = if (ramTotalBytes > 0L) (ramUsedBytes.toFloat() / ramTotalBytes.toFloat()).coerceIn(0f, 1f) else 0f

    val storageUsageFraction: Float
        get() = if (storageTotalBytes > 0L) (storageUsedBytes.toFloat() / storageTotalBytes.toFloat()).coerceIn(0f, 1f) else 0f
}

data class RecentLaunchEntry(
    val packageName: String,
    val launchedAtMillis: Long
)

data class LauncherPreferences(
    val homeAppPackages: List<String> = emptyList(),
    val hasCustomizedHome: Boolean = false,
    val rowTwoAppPackages: List<String> = emptyList(),
    val pinnedPackages: List<String> = emptyList(),
    val recentEntries: List<RecentLaunchEntry> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val showSystemApps: Boolean = false,
    val use24HourClock: Boolean = false,
    val showAmbientArt: Boolean = true,
    val compactGrid: Boolean = false
)

enum class TimeOfDayPeriod {
    MORNING,
    MIDDAY,
    EVENING_NIGHT
}

sealed interface ActiveOverlay {
    data object None : ActiveOverlay
    data object SystemHealth : ActiveOverlay
    data object SwitchLauncher : ActiveOverlay
    data object RecentApps : ActiveOverlay
    data object AllApps : ActiveOverlay
    data object EditHomeApps : ActiveOverlay
    data object Settings : ActiveOverlay
    data class AppActions(val app: TvAppInfo) : ActiveOverlay
}

@Immutable
data class LauncherUiState(
    val isLoading: Boolean = true,
    val allInstalledApps: List<TvAppInfo> = emptyList(),
    val favRowApps: List<TvAppInfo> = emptyList(),
    val rowTwoCustomApps: List<TvAppInfo> = emptyList(),
    val allModalApps: List<TvAppInfo> = emptyList(),
    val recentApps: List<TvAppInfo> = emptyList(),
    val hiddenApps: List<TvAppInfo> = emptyList(),
    val otherLaunchers: List<HomeAppInfo> = emptyList(),
    val isLiteTvDefaultHome: Boolean = false,
    val healthInfo: SystemHealthInfo = SystemHealthInfo(),
    val preferences: LauncherPreferences = LauncherPreferences(),
    val searchQuery: String = "",
    val activeOverlay: ActiveOverlay = ActiveOverlay.None,
    val statusNotice: String? = null
)
