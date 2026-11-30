package com.example.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppIconCache
import com.example.model.ActiveOverlay
import com.example.model.LauncherUiState
import com.example.model.TimeOfDayPeriod
import com.example.ui.components.AllAppsDialog
import com.example.ui.components.AppActionsDialog
import com.example.ui.components.EditHomeAppsDialog
import com.example.ui.components.HomeDockAppCard
import com.example.ui.components.LauncherSettingsDialog
import com.example.ui.components.RecentAppsDialog
import com.example.ui.components.SwitchLauncherDialog
import com.example.ui.components.SystemHealthDialog
import com.example.ui.components.TopControlBar
import com.example.ui.components.TvFocusableCard
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TealGlow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Calendar
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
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
        else -> Color(0xFF0D2142) // Evening & Night: calm light-blue sapphire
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
                isWideLayout -> 40.dp
                isMediumLayout -> 24.dp
                else -> 16.dp
            }
            val rowSpacing = if (uiState.preferences.compactGrid) 12.dp else 16.dp
            val cardSpacing = if (uiState.preferences.compactGrid) 12.dp else 16.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPad, vertical = 22.dp)
            ) {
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

                // Open calm breathing space in the middle of the TV display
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
                    // Minimal Action Strip above the 2 Editable App Rows
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        DockActionPill(
                            label = "Edit Apps",
                            icon = Icons.Filled.Edit,
                            iconTint = TealGlow,
                            onClick = { viewModel.openOverlay(ActiveOverlay.EditHomeApps) },
                            modifier = Modifier.testTag("edit_home_apps_pill")
                        )
                        DockActionPill(
                            label = if (uiState.recentApps.isNotEmpty()) "Recent (${uiState.recentApps.size})" else "Recent",
                            icon = Icons.Filled.History,
                            iconTint = CyanAccent,
                            onClick = { viewModel.openOverlay(ActiveOverlay.RecentApps) },
                            modifier = Modifier.testTag("recent_apps_pill")
                        )
                        DockActionPill(
                            label = "All Apps",
                            icon = Icons.Filled.Apps,
                            iconTint = TextPrimary,
                            onClick = { viewModel.openOverlay(ActiveOverlay.AllApps) },
                            modifier = Modifier.testTag("all_apps_pill")
                        )
                        DockActionPill(
                            label = "Original Launcher",
                            icon = Icons.Filled.Home,
                            iconTint = TealGlow,
                            onClick = { viewModel.openOverlay(ActiveOverlay.SwitchLauncher) },
                            modifier = Modifier.testTag("switch_launcher_pill")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val combinedDockApps = uiState.dockRowOneApps + uiState.dockRowTwoApps
                    if (combinedDockApps.isEmpty()) {
                        TvFocusableCard(
                            onClick = { viewModel.openOverlay(ActiveOverlay.EditHomeApps) },
                            shape = RoundedCornerShape(18.dp),
                            containerColor = ObsidianSurface.copy(alpha = 0.65f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(22.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = null, tint = TealGlow)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Select apps to show in your 2 Home rows",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    } else {
                        // Bottom Row 1 of Large Un-squished App Logos
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(cardSpacing),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_dock_row_1")
                        ) {
                            items(
                                items = uiState.dockRowOneApps,
                                key = { "row1_${it.packageName}" }
                            ) { app ->
                                HomeDockAppCard(
                                    app = app,
                                    iconCache = iconCache,
                                    compact = uiState.preferences.compactGrid,
                                    isWideScreen = isWideLayout,
                                    onLaunch = { viewModel.launchApp(app) },
                                    onOpenMenu = { viewModel.openAppActions(app) }
                                )
                            }
                        }

                        if (uiState.dockRowTwoApps.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(rowSpacing))

                            // Bottom Row 2 of Large Un-squished App Logos
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(cardSpacing),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_dock_row_2")
                            ) {
                                items(
                                    items = uiState.dockRowTwoApps,
                                    key = { "row2_${it.packageName}" }
                                ) { app ->
                                    HomeDockAppCard(
                                        app = app,
                                        iconCache = iconCache,
                                        compact = uiState.preferences.compactGrid,
                                        isWideScreen = isWideLayout,
                                        onLaunch = { viewModel.launchApp(app) },
                                        onOpenMenu = { viewModel.openAppActions(app) }
                                    )
                                }
                            }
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
                dockAppsOrdered = uiState.dockRowOneApps + uiState.dockRowTwoApps,
                iconCache = iconCache,
                onToggleHomeApp = { viewModel.toggleHomeApp(it) },
                onMoveHomeApp = { pkg, delta -> viewModel.moveHomeApp(pkg, delta) },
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
                onToggleHomeDock = { viewModel.toggleHomeApp(overlay.app.packageName) },
                onToggleHidden = { viewModel.toggleHidden(overlay.app.packageName) },
                onOpenAppInfo = { viewModel.openAppInfo(overlay.app.packageName) },
                onDismiss = { viewModel.dismissOverlay() }
            )
        }
    }
}

@Composable
private fun DockActionPill(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TvFocusableCard(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        containerColor = ObsidianSurface.copy(alpha = 0.56f),
        focusedContainerColor = ObsidianElevated,
        unfocusedBorderColor = ObsidianOutline.copy(alpha = 0.42f),
        focusedScale = 1.04f,
        minHeight = 48.dp,
        modifier = modifier
    ) { isFocused ->
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isFocused) CyanAccent else iconTint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (isFocused) TextPrimary else TextSecondary
            )
        }
    }
}
