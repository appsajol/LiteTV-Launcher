package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppIconCache
import com.example.model.ActiveOverlay
import com.example.model.LauncherUiState
import com.example.model.TimeOfDayPeriod
import com.example.ui.components.AllAppsDialog
import com.example.ui.components.AppActionsDialog
import com.example.ui.components.EditHomeAppsDialog
import com.example.ui.components.FavAddSquareTile
import com.example.ui.components.FavSquareAppTile
import com.example.ui.components.LauncherSettingsDialog
import com.example.ui.components.RecentAppsDialog
import com.example.ui.components.SwitchLauncherDialog
import com.example.ui.components.SystemHealthDialog
import com.example.ui.components.ToolsCustomAppWideTile
import com.example.ui.components.ToolsWideTile
import com.example.ui.components.TopControlBar
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import java.util.Calendar
import kotlinx.coroutines.delay

@Composable
fun LauncherScreen(
    uiState: LauncherUiState,
    iconCache: AppIconCache,
    viewModel: LauncherViewModel
) {
    BackHandler(enabled = true) {
        if (uiState.activeOverlay != ActiveOverlay.None) {
            viewModel.dismissOverlay()
        }
    }

    val homeRoleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.onHomeRoleResult()
    }

    val triggerSetDefaultHome: () -> Unit = {
        val roleIntent = viewModel.createRequestHomeRoleIntent()
        if (roleIntent != null) {
            try {
                homeRoleLauncher.launch(roleIntent)
            } catch (_: Exception) {
                viewModel.openHomeSettings()
            }
        } else {
            viewModel.openHomeSettings()
        }
    }

    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            val millisIntoMinute = currentTimeMillis % 60_000L
            delay((60_000L - millisIntoMinute).coerceAtLeast(1_000L))
        }
    }

    LaunchedEffect(uiState.statusNotice) {
        if (uiState.statusNotice != null) {
            delay(3_400L)
            viewModel.clearStatusNotice()
        }
    }

    val hour = remember(currentTimeMillis) {
        Calendar.getInstance().apply { timeInMillis = currentTimeMillis }.get(Calendar.HOUR_OF_DAY)
    }
    val timePeriod = when (hour) {
        in 5..11 -> TimeOfDayPeriod.MORNING
        in 12..16 -> TimeOfDayPeriod.MIDDAY
        else -> TimeOfDayPeriod.EVENING_NIGHT
    }

    // Time-of-day atmospheric gradients (Morning warm gold-dawn, Midday ocean teal, Evening/Night light blue)
    val targetTopColor = when {
        !uiState.preferences.showAmbientArt -> ObsidianVoid
        timePeriod == TimeOfDayPeriod.MORNING -> Color(0xFF1F2235)
        timePeriod == TimeOfDayPeriod.MIDDAY -> Color(0xFF0C2338)
        else -> Color(0xFF0D2142)
    }
    val targetMidColor = when {
        !uiState.preferences.showAmbientArt -> ObsidianVoid
        timePeriod == TimeOfDayPeriod.MORNING -> Color(0xFF322938)
        timePeriod == TimeOfDayPeriod.MIDDAY -> Color(0xFF123C54)
        else -> Color(0xFF173D6E)
    }
    val targetBottomColor = when {
        !uiState.preferences.showAmbientArt -> ObsidianVoid
        timePeriod == TimeOfDayPeriod.MORNING -> Color(0xFF282026)
        timePeriod == TimeOfDayPeriod.MIDDAY -> Color(0xFF0B2433)
        else -> Color(0xFF1C4C8A)
    }
    val targetGlowColor = when {
        !uiState.preferences.showAmbientArt -> Color.Transparent
        timePeriod == TimeOfDayPeriod.MORNING -> Color(0xFFF59E0B).copy(alpha = 0.16f)
        timePeriod == TimeOfDayPeriod.MIDDAY -> Color(0xFF2DD4BF).copy(alpha = 0.18f)
        else -> Color(0xFF60A5FA).copy(alpha = 0.24f)
    }

    val topColor by animateColorAsState(targetTopColor, tween(900), label = "grad_top")
    val midColor by animateColorAsState(targetMidColor, tween(900), label = "grad_mid")
    val bottomColor by animateColorAsState(targetBottomColor, tween(900), label = "grad_bottom")
    val glowColor by animateColorAsState(targetGlowColor, tween(900), label = "grad_glow")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(topColor, midColor, bottomColor)
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowColor, Color.Transparent),
                        center = Offset(size.width * 0.2f, size.height * 0.18f),
                        radius = size.maxDimension * 0.65f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowColor.copy(alpha = glowColor.alpha * 0.7f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.82f),
                        radius = size.maxDimension * 0.55f
                    )
                )
            }
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            val isWideLayout = maxWidth >= 840.dp
            val isMediumLayout = maxWidth >= 600.dp
            val horizontalPad = when {
                isWideLayout -> 42.dp
                isMediumLayout -> 26.dp
                else -> 16.dp
            }
            val tileSpacing = if (uiState.preferences.compactGrid) 14.dp else 18.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPad, vertical = 22.dp)
            ) {
                // Only Top Control Bar (Clock/Date/Greeting + HDMI 1/2, Wi-Fi, Gear, RAM status)
                TopControlBar(
                    currentTimeMillis = currentTimeMillis,
                    healthInfo = uiState.healthInfo,
                    use24HourClock = uiState.preferences.use24HourClock,
                    isWideLayout = isWideLayout,
                    onSwitchHdmi1 = { viewModel.switchToHdmi(1) },
                    onSwitchHdmi2 = { viewModel.switchToHdmi(2) },
                    onOpenWifiSettings = { viewModel.openWifiSettings() },
                    onOpenSettings = { viewModel.openOverlay(ActiveOverlay.Settings) },
                    onOpenSystemHealth = { viewModel.openOverlay(ActiveOverlay.SystemHealth) }
                )

                // Serene open space showing the time-of-day gradient
                Spacer(modifier = Modifier.weight(1f))

                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = CyanAccent)
                    }
                } else {
                    // Row 1: "Fav Apps" — Big square app logos + Big "+" button
                    Text(
                        text = "Fav Apps",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(tileSpacing),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_dock_row_1")
                    ) {
                        items(
                            items = uiState.favRowApps,
                            key = { "fav_${it.packageName}" }
                        ) { app ->
                            FavSquareAppTile(
                                app = app,
                                iconCache = iconCache,
                                compact = uiState.preferences.compactGrid,
                                isWideScreen = isWideLayout,
                                onLaunch = { viewModel.launchApp(app) },
                                onOpenMenu = { viewModel.openAppActions(app) }
                            )
                        }

                        item(key = "fav_add_button") {
                            FavAddSquareTile(
                                compact = uiState.preferences.compactGrid,
                                isWideScreen = isWideLayout,
                                onClick = { viewModel.openOverlay(ActiveOverlay.EditHomeApps) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(if (isWideLayout) 24.dp else 18.dp))

                    // Row 2: "Tools" — Big wide tiles matching reference photo + optional custom Row 2 apps
                    Text(
                        text = "Tools",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(tileSpacing),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_dock_row_2")
                    ) {
                        item(key = "tool_my_apps") {
                            ToolsWideTile(
                                label = "My Apps",
                                icon = Icons.Filled.Apps,
                                tintColor = Color(0xFF938148),
                                compact = uiState.preferences.compactGrid,
                                isWideScreen = isWideLayout,
                                onClick = { viewModel.openOverlay(ActiveOverlay.AllApps) },
                                modifier = Modifier.testTag("all_apps_pill")
                            )
                        }

                        items(
                            items = uiState.rowTwoCustomApps,
                            key = { "row2_${it.packageName}" }
                        ) { app ->
                            ToolsCustomAppWideTile(
                                app = app,
                                iconCache = iconCache,
                                compact = uiState.preferences.compactGrid,
                                isWideScreen = isWideLayout,
                                onLaunch = { viewModel.launchApp(app) },
                                onOpenMenu = { viewModel.openAppActions(app) }
                            )
                        }

                        item(key = "tool_recent") {
                            ToolsWideTile(
                                label = if (uiState.recentApps.isNotEmpty()) "Recent (${uiState.recentApps.size})" else "Recent",
                                icon = Icons.Filled.History,
                                tintColor = Color(0xFF9E1F2A),
                                compact = uiState.preferences.compactGrid,
                                isWideScreen = isWideLayout,
                                onClick = { viewModel.openOverlay(ActiveOverlay.RecentApps) },
                                modifier = Modifier.testTag("recent_apps_pill")
                            )
                        }

                        item(key = "tool_ram_storage") {
                            ToolsWideTile(
                                label = "RAM & Storage",
                                icon = Icons.Filled.Memory,
                                tintColor = Color(0xFF285F6B),
                                compact = uiState.preferences.compactGrid,
                                isWideScreen = isWideLayout,
                                onClick = { viewModel.openOverlay(ActiveOverlay.SystemHealth) },
                                modifier = Modifier.testTag("tools_health_tile")
                            )
                        }

                        item(key = "tool_default_tv") {
                            ToolsWideTile(
                                label = if (uiState.isLiteTvDefaultHome) "Original TV" else "Set Default",
                                icon = Icons.Filled.Home,
                                tintColor = Color(0xFF3E4A6B),
                                compact = uiState.preferences.compactGrid,
                                isWideScreen = isWideLayout,
                                onClick = { viewModel.openOverlay(ActiveOverlay.SwitchLauncher) },
                                modifier = Modifier.testTag("switch_launcher_pill")
                            )
                        }

                        item(key = "tool_settings") {
                            ToolsWideTile(
                                label = "Settings",
                                icon = Icons.Filled.Settings,
                                tintColor = Color(0xFF0A439B),
                                compact = uiState.preferences.compactGrid,
                                isWideScreen = isWideLayout,
                                onClick = { viewModel.openOverlay(ActiveOverlay.Settings) },
                                modifier = Modifier.testTag("tools_settings_tile")
                            )
                        }
                    }
                }
            }
        }

        // Transient status toast pill
        AnimatedVisibility(
            visible = uiState.statusNotice != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(ObsidianElevated)
                    .border(1.dp, CyanAccent.copy(alpha = 0.65f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = uiState.statusNotice.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
            }
        }

        // Modal Overlays
        when (val overlay = uiState.activeOverlay) {
            ActiveOverlay.None -> Unit
            ActiveOverlay.EditHomeApps -> EditHomeAppsDialog(
                allApps = uiState.allInstalledApps,
                favAppsOrdered = uiState.favRowApps,
                rowTwoAppsOrdered = uiState.rowTwoCustomApps,
                iconCache = iconCache,
                onToggleFavApp = { viewModel.toggleHomeApp(it) },
                onMoveFavApp = { pkg, delta -> viewModel.moveHomeApp(pkg, delta) },
                onToggleRowTwoApp = { viewModel.toggleRowTwoApp(it) },
                onResetAuto = { viewModel.resetHomeAppsToAuto() },
                onDismiss = { viewModel.dismissOverlay() }
            )
            ActiveOverlay.AllApps -> AllAppsDialog(
                apps = uiState.allModalApps,
                searchQuery = uiState.searchQuery,
                compact = uiState.preferences.compactGrid,
                iconCache = iconCache,
                onSearchChange = { viewModel.updateSearchQuery(it) },
                onLaunchApp = { viewModel.launchApp(it) },
                onOpenAppActions = { viewModel.openAppActions(it) },
                onDismiss = { viewModel.dismissOverlay() }
            )
            ActiveOverlay.SystemHealth -> SystemHealthDialog(
                healthInfo = uiState.healthInfo,
                onRefresh = { viewModel.refreshHealthAndLaunchers() },
                onOpenStorageSettings = { viewModel.openStorageSettings() },
                onOpenSystemSettings = { viewModel.openSystemSettings() },
                onDismiss = { viewModel.dismissOverlay() }
            )
            ActiveOverlay.SwitchLauncher -> SwitchLauncherDialog(
                otherLaunchers = uiState.otherLaunchers,
                isLiteTvDefaultHome = uiState.isLiteTvDefaultHome,
                onRequestSetLiteTvDefault = triggerSetDefaultHome,
                onLaunchOriginal = { viewModel.launchOriginalHome(it) },
                onOpenHomeSettings = { viewModel.openHomeSettings() },
                onOpenOwnAppInfo = { viewModel.openOwnAppInfo() },
                onDismiss = { viewModel.dismissOverlay() }
            )
            ActiveOverlay.RecentApps -> RecentAppsDialog(
                recentApps = uiState.recentApps,
                iconCache = iconCache,
                onLaunchApp = { viewModel.launchApp(it) },
                onClearHistory = { viewModel.clearRecentHistory() },
                onDismiss = { viewModel.dismissOverlay() }
            )
            ActiveOverlay.Settings -> LauncherSettingsDialog(
                preferences = uiState.preferences,
                hiddenApps = uiState.hiddenApps,
                isLiteTvDefaultHome = uiState.isLiteTvDefaultHome,
                onRequestSetLiteTvDefault = triggerSetDefaultHome,
                onOpenEditHomeApps = { viewModel.openOverlay(ActiveOverlay.EditHomeApps) },
                onOpenAllApps = { viewModel.openOverlay(ActiveOverlay.AllApps) },
                onOpenRecentApps = { viewModel.openOverlay(ActiveOverlay.RecentApps) },
                onOpenSystemHealth = { viewModel.openOverlay(ActiveOverlay.SystemHealth) },
                onOpenWifiSettings = { viewModel.openWifiSettings() },
                onOpenSwitchLauncher = { viewModel.openOverlay(ActiveOverlay.SwitchLauncher) },
                onOpenSystemSettings = { viewModel.openSystemSettings() },
                onToggle24HourClock = { viewModel.setUse24HourClock(it) },
                onToggleShowSystemApps = { viewModel.setShowSystemApps(it) },
                onToggleAmbientArt = { viewModel.setShowAmbientArt(it) },
                onToggleCompactGrid = { viewModel.setCompactGrid(it) },
                onUnhideApp = { pkg -> viewModel.toggleHidden(pkg) },
                onRefreshApps = {
                    iconCache.clear()
                    viewModel.refreshAll()
                },
                onDismiss = { viewModel.dismissOverlay() }
            )
            is ActiveOverlay.AppActions -> AppActionsDialog(
                app = overlay.app,
                onLaunch = { viewModel.launchApp(overlay.app) },
                onToggleFavApps = { viewModel.toggleHomeApp(overlay.app.packageName) },
                onToggleRowTwo = { viewModel.toggleRowTwoApp(overlay.app.packageName) },
                onToggleHidden = { viewModel.toggleHidden(overlay.app.packageName) },
                onOpenAppInfo = { viewModel.openAppInfo(overlay.app.packageName) },
                onDismiss = { viewModel.dismissOverlay() }
            )
        }
    }
}
