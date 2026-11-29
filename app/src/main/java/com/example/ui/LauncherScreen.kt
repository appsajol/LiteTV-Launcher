package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppIconCache
import com.example.data.FormatUtils
import com.example.model.ActiveOverlay
import com.example.model.LauncherUiState
import com.example.ui.components.AppActionsDialog
import com.example.ui.components.AppTileCard
import com.example.ui.components.LauncherSettingsDialog
import com.example.ui.components.RecentAppsDialog
import com.example.ui.components.RecentMiniChip
import com.example.ui.components.SwitchLauncherDialog
import com.example.ui.components.SystemHealthDialog
import com.example.ui.components.TopControlBar
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TealGlow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun LauncherScreen(
    uiState: LauncherUiState,
    iconCache: AppIconCache,
    viewModel: LauncherViewModel
) {
    // Handle Back cleanly on TV remote: close dialogs or search first; stay on Home at root
    BackHandler(enabled = true) {
        when {
            uiState.activeOverlay != ActiveOverlay.None -> viewModel.dismissOverlay()
            uiState.isSearchVisible -> viewModel.closeSearch()
            else -> Unit // Home launcher intentionally absorbs root Back presses
        }
    }

    LaunchedEffect(uiState.statusNotice) {
        if (uiState.statusNotice != null) {
            delay(3_200L)
            viewModel.clearStatusNotice()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        if (uiState.preferences.showAmbientArt) {
            Image(
                painter = painterResource(id = R.drawable.img_ambient_backdrop),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.20f)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianVoid.copy(alpha = 0.72f),
                                ObsidianVoid.copy(alpha = 0.88f),
                                ObsidianVoid
                            )
                        )
                    )
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            val isWideLayout = maxWidth >= 840.dp
            val isMediumLayout = maxWidth >= 600.dp
            val horizontalPad = when {
                isWideLayout -> 36.dp
                isMediumLayout -> 24.dp
                else -> 16.dp
            }

            val columnCount = when {
                isWideLayout && uiState.preferences.compactGrid -> 6
                isWideLayout -> 5
                isMediumLayout && uiState.preferences.compactGrid -> 4
                isMediumLayout -> 3
                uiState.preferences.compactGrid -> 3
                else -> 2
            }

            val gridSpacing = if (uiState.preferences.compactGrid) 12.dp else 16.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPad, vertical = 18.dp)
            ) {
                TopControlBar(
                    healthInfo = uiState.healthInfo,
                    recentCount = uiState.recentApps.size,
                    use24HourClock = uiState.preferences.use24HourClock,
                    isSearchActive = uiState.isSearchVisible,
                    isWideLayout = isWideLayout,
                    onOpenSystemHealth = { viewModel.openOverlay(ActiveOverlay.SystemHealth) },
                    onOpenRecentApps = { viewModel.openOverlay(ActiveOverlay.RecentApps) },
                    onToggleSearch = { viewModel.toggleSearch() },
                    onOpenSwitchLauncher = { viewModel.openOverlay(ActiveOverlay.SwitchLauncher) },
                    onOpenSettings = { viewModel.openOverlay(ActiveOverlay.Settings) }
                )

                AnimatedVisibility(
                    visible = uiState.isSearchVisible,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = viewModel::updateSearchQuery,
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "Search installed TV & Android apps...",
                                color = TextMuted
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Filter apps",
                                tint = CyanAccent
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Clear search",
                                        tint = TextSecondary
                                    )
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = ObsidianSurface,
                            unfocusedContainerColor = ObsidianSurface,
                            focusedBorderColor = CyanAccent,
                            unfocusedBorderColor = ObsidianOutline,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp)
                            .testTag("search_apps_input")
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = CyanAccent)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Loading installed TV apps...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columnCount),
                        horizontalArrangement = Arrangement.spacedBy(gridSpacing),
                        verticalArrangement = Arrangement.spacedBy(gridSpacing),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("installed_apps_grid")
                    ) {
                        // Quick Access (Recent & Pinned) strip when not actively filtering
                        if (uiState.searchQuery.isBlank()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Column {
                                    SectionHeader(
                                        title = stringResource(id = R.string.section_quick_access),
                                        subtitle = "D-pad Select to open • Long-press or Menu key for options",
                                        icon = Icons.Filled.History
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))

                                    if (uiState.quickAccessApps.isEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(ObsidianSurface.copy(alpha = 0.72f))
                                                .border(1.dp, ObsidianOutline.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                        ) {
                                            Text(
                                                text = stringResource(id = R.string.empty_recent_hint),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextSecondary
                                            )
                                        }
                                    } else {
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("quick_access_row")
                                        ) {
                                            items(
                                                items = uiState.quickAccessApps,
                                                key = { "quick_${it.packageName}" }
                                            ) { app ->
                                                val tagLabel = when {
                                                    app.isPinned && app.lastLaunchedAt > 0L ->
                                                        "Pinned • ${FormatUtils.formatRelativeTime(app.lastLaunchedAt)}"
                                                    app.isPinned -> "Pinned"
                                                    else -> FormatUtils.formatRelativeTime(app.lastLaunchedAt)
                                                }
                                                RecentMiniChip(
                                                    app = app,
                                                    iconCache = iconCache,
                                                    relativeTime = tagLabel,
                                                    onLaunch = { viewModel.launchApp(app) },
                                                    onOpenMenu = { viewModel.openAppActions(app) }
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(14.dp))
                                }
                            }
                        }

                        // Installed Apps Header
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            SectionHeader(
                                title = stringResource(id = R.string.section_all_apps),
                                subtitle = "${uiState.visibleApps.size} apps",
                                icon = Icons.Filled.Apps
                            )
                        }

                        if (uiState.visibleApps.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.empty_apps_hint),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        } else {
                            items(
                                items = uiState.visibleApps,
                                key = { "grid_${it.packageName}_${it.activityName}" }
                            ) { app ->
                                AppTileCard(
                                    app = app,
                                    iconCache = iconCache,
                                    compact = uiState.preferences.compactGrid,
                                    onLaunch = { viewModel.launchApp(app) },
                                    onOpenMenu = { viewModel.openAppActions(app) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Transient status notice pill at bottom-center
        AnimatedVisibility(
            visible = uiState.statusNotice != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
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
                onTogglePin = { viewModel.togglePin(overlay.app.packageName) },
                onToggleHidden = { viewModel.toggleHidden(overlay.app.packageName) },
                onOpenAppInfo = { viewModel.openAppInfo(overlay.app.packageName) },
                onDismiss = { viewModel.dismissOverlay() }
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TealGlow,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        }
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
    }
}
