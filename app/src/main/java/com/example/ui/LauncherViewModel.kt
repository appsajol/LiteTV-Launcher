package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppIconCache
import com.example.data.LauncherPreferencesRepository
import com.example.data.PackageAppsRepository
import com.example.data.SystemMonitorRepository
import com.example.model.ActiveOverlay
import com.example.model.HomeAppInfo
import com.example.model.LauncherPreferences
import com.example.model.LauncherUiState
import com.example.model.SystemHealthInfo
import com.example.model.TvAppInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val packageRepo = PackageAppsRepository(application)
    private val systemMonitor = SystemMonitorRepository(application)
    private val prefsRepo = LauncherPreferencesRepository(application)
    val iconCache = AppIconCache(application, maxEntries = 48)

    private val rawApps = MutableStateFlow<List<TvAppInfo>>(emptyList())
    private val homeLaunchers = MutableStateFlow<Pair<List<HomeAppInfo>, Boolean>>(emptyList<HomeAppInfo>() to false)
    private val healthInfo = MutableStateFlow(SystemHealthInfo())
    private val isLoading = MutableStateFlow(true)
    private val searchQuery = MutableStateFlow("")
    private val isSearchVisible = MutableStateFlow(false)
    private val activeOverlay = MutableStateFlow<ActiveOverlay>(ActiveOverlay.None)
    private val statusNotice = MutableStateFlow<String?>(null)

    private data class ControlState(
        val loading: Boolean,
        val query: String,
        val searchVisible: Boolean,
        val overlay: ActiveOverlay,
        val notice: String?
    )

    private val controlFlow = combine(
        isLoading,
        searchQuery,
        isSearchVisible,
        activeOverlay,
        statusNotice
    ) { loading, query, searchOpen, overlay, notice ->
        ControlState(loading, query, searchOpen, overlay, notice)
    }

    val uiState: StateFlow<LauncherUiState> = combine(
        rawApps,
        homeLaunchers,
        healthInfo,
        prefsRepo.preferencesFlow,
        controlFlow
    ) { apps, homesPair, health, prefs, ctrl ->
        val pinnedOrder = prefs.pinnedPackages.withIndex().associate { it.value to it.index }
        val recentMap = prefs.recentEntries.associate { it.packageName to it.launchedAtMillis }

        val enrichedApps = apps.map { app ->
            app.copy(
                isPinned = pinnedOrder.containsKey(app.packageName),
                lastLaunchedAt = recentMap[app.packageName] ?: 0L
            )
        }

        val hiddenApps = enrichedApps.filter { prefs.hiddenPackages.contains(it.packageName) }

        val nonHiddenApps = enrichedApps.filter { app ->
            !prefs.hiddenPackages.contains(app.packageName) &&
                (prefs.showSystemApps || !app.isSystemApp || app.isPinned)
        }

        val pinnedApps = nonHiddenApps
            .filter { it.isPinned }
            .sortedBy { pinnedOrder[it.packageName] ?: Int.MAX_VALUE }

        val recentApps = nonHiddenApps
            .filter { it.lastLaunchedAt > 0L }
            .sortedByDescending { it.lastLaunchedAt }
            .take(8)

        // Quick access merges pinned favorites first, then recent non-pinned apps (up to 10 total)
        val pinnedSet = pinnedApps.mapTo(HashSet()) { it.packageName }
        val quickAccess = (pinnedApps + recentApps.filterNot { pinnedSet.contains(it.packageName) }).take(10)

        val trimmedQuery = ctrl.query.trim()
        val visibleApps = if (trimmedQuery.isEmpty()) {
            nonHiddenApps
        } else {
            nonHiddenApps.filter {
                it.label.contains(trimmedQuery, ignoreCase = true) ||
                    it.packageName.contains(trimmedQuery, ignoreCase = true)
            }
        }

        LauncherUiState(
            isLoading = ctrl.loading,
            allInstalledApps = enrichedApps,
            visibleApps = visibleApps,
            quickAccessApps = quickAccess,
            recentApps = recentApps,
            hiddenApps = hiddenApps,
            otherLaunchers = homesPair.first,
            isLiteTvDefaultHome = homesPair.second,
            healthInfo = health,
            preferences = prefs,
            searchQuery = ctrl.query,
            isSearchVisible = ctrl.searchVisible,
            activeOverlay = ctrl.overlay,
            statusNotice = ctrl.notice
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState()
    )

    init {
        refreshAll()
    }

    fun refreshAll() {
        viewModelScope.launch {
            isLoading.value = rawApps.value.isEmpty()
            val apps = packageRepo.loadInstalledApps()
            val homes = packageRepo.loadHomeLaunchers()
            val health = systemMonitor.readSystemHealth()
            rawApps.value = apps
            homeLaunchers.value = homes
            healthInfo.value = health
            isLoading.value = false
        }
    }

    fun refreshHealthAndLaunchers() {
        viewModelScope.launch {
            healthInfo.value = systemMonitor.readSystemHealth()
            homeLaunchers.value = packageRepo.loadHomeLaunchers()
        }
    }

    fun onPackageChanged(packageName: String?) {
        if (!packageName.isNullOrEmpty()) {
            iconCache.evict(packageName)
        }
        refreshAll()
    }

    fun launchApp(app: TvAppInfo) {
        val launched = packageRepo.launchApp(app)
        if (launched) {
            activeOverlay.value = ActiveOverlay.None
            viewModelScope.launch {
                prefsRepo.recordAppLaunch(app.packageName)
            }
        } else {
            statusNotice.value = "Unable to open ${app.label}"
        }
    }

    fun openAppActions(app: TvAppInfo) {
        activeOverlay.value = ActiveOverlay.AppActions(app)
    }

    fun openOverlay(overlay: ActiveOverlay) {
        if (overlay == ActiveOverlay.SystemHealth || overlay == ActiveOverlay.SwitchLauncher) {
            refreshHealthAndLaunchers()
        }
        activeOverlay.value = overlay
    }

    fun dismissOverlay() {
        activeOverlay.value = ActiveOverlay.None
    }

    fun toggleSearch() {
        val next = !isSearchVisible.value
        isSearchVisible.value = next
        if (!next) {
            searchQuery.value = ""
        }
    }

    fun closeSearch() {
        isSearchVisible.value = false
        searchQuery.value = ""
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun togglePin(packageName: String) {
        viewModelScope.launch {
            prefsRepo.togglePin(packageName)
        }
    }

    fun toggleHidden(packageName: String) {
        viewModelScope.launch {
            prefsRepo.toggleHidden(packageName)
            if (activeOverlay.value is ActiveOverlay.AppActions) {
                activeOverlay.value = ActiveOverlay.None
            }
        }
    }

    fun clearRecentHistory() {
        viewModelScope.launch {
            prefsRepo.clearRecentHistory()
            statusNotice.value = "Cleared launcher recent list"
        }
    }

    fun launchOriginalHome(homeApp: HomeAppInfo) {
        val ok = packageRepo.launchOriginalHome(homeApp)
        if (ok) {
            activeOverlay.value = ActiveOverlay.None
        } else {
            statusNotice.value = "Could not start ${homeApp.label}. Try Default Home Settings."
        }
    }

    fun openHomeSettings() {
        if (!packageRepo.openHomeSettings()) {
            statusNotice.value = "Open Android Settings > Apps > Default apps > Home app"
        }
    }

    fun openOwnAppInfo() {
        if (!packageRepo.openAppInfo(getApplication<Application>().packageName)) {
            statusNotice.value = "Unable to open App Info"
        }
    }

    fun openAppInfo(packageName: String) {
        activeOverlay.value = ActiveOverlay.None
        if (!packageRepo.openAppInfo(packageName)) {
            statusNotice.value = "Unable to open App Info"
        }
    }

    fun openStorageSettings() {
        if (!packageRepo.openStorageSettings()) {
            statusNotice.value = "Unable to open Android Storage Settings"
        }
    }

    fun openSystemSettings() {
        if (!packageRepo.openSystemSettings()) {
            statusNotice.value = "Unable to open Android Settings"
        }
    }

    fun setShowSystemApps(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setShowSystemApps(enabled) }
    }

    fun setUse24HourClock(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setUse24HourClock(enabled) }
    }

    fun setShowAmbientArt(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setShowAmbientArt(enabled) }
    }

    fun setCompactGrid(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setCompactGrid(enabled) }
    }

    fun clearStatusNotice() {
        statusNotice.value = null
    }
}
