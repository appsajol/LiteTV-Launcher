package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppIconCache
import com.example.data.CachedAppVisual
import com.example.data.FormatUtils
import com.example.model.HomeAppInfo
import com.example.model.LauncherPreferences
import com.example.model.SystemHealthInfo
import com.example.model.TvAppInfo
import com.example.ui.theme.AmberNotice
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TealGlow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
private fun LiteTvModalDialog(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    iconTint: Color = CyanAccent,
    maxWidthDp: Int = 580,
    scrollableBody: Boolean = true,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = maxWidthDp.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(ObsidianSurface)
                .border(1.dp, ObsidianOutline, RoundedCornerShape(22.dp))
                .padding(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(iconTint.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!subtitle.isNullOrEmpty()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                TvFocusableCard(
                    onClick = onDismiss,
                    shape = CircleShape,
                    containerColor = ObsidianElevated,
                    minHeight = 48.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("dialog_close_button")
                ) { isFocused ->
                    Box(
                        modifier = Modifier.align(Alignment.Center),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close dialog",
                            tint = if (isFocused) CyanAccent else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = ObsidianOutline.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(14.dp))

            if (scrollableBody) {
                Column(
                    modifier = Modifier
                        .heightIn(max = 430.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    content = content
                )
            } else {
                Column(
                    modifier = Modifier.heightIn(max = 460.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    content = content
                )
            }
        }
    }
}

@Composable
private fun DialogActionRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    iconTint: Color = CyanAccent,
    testTag: String,
    onClick: () -> Unit
) {
    TvFocusableCard(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        containerColor = ObsidianElevated,
        focusedContainerColor = ObsidianOutline.copy(alpha = 0.7f),
        focusedScale = 1.02f,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isFocused) CyanAccent else iconTint,
                modifier = Modifier.size(21.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                if (!subtitle.isNullOrEmpty()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun EditHomeAppsDialog(
    allApps: List<TvAppInfo>,
    favAppsOrdered: List<TvAppInfo>,
    rowTwoAppsOrdered: List<TvAppInfo>,
    iconCache: AppIconCache,
    onToggleFavApp: (String) -> Unit,
    onMoveFavApp: (String, Int) -> Unit,
    onToggleRowTwoApp: (String) -> Unit,
    onResetAuto: () -> Unit,
    onDismiss: () -> Unit
) {
    val favPackages = favAppsOrdered.mapTo(HashSet()) { it.packageName }
    val rowTwoPackages = rowTwoAppsOrdered.mapTo(HashSet()) { it.packageName }
    val otherApps = allApps.filterNot { favPackages.contains(it.packageName) }

    LiteTvModalDialog(
        title = "Edit Home Screen Apps",
        subtitle = "${favAppsOrdered.size} in Fav Apps • ${rowTwoAppsOrdered.size} in Tools Row",
        icon = Icons.Filled.Edit,
        iconTint = TealGlow,
        maxWidthDp = 660,
        scrollableBody = false,
        onDismiss = onDismiss
    ) {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
        ) {
            if (favAppsOrdered.isNotEmpty()) {
                item {
                    Text(
                        text = "Row 1 — Fav Apps (Tap to remove, arrows to reorder)",
                        style = MaterialTheme.typography.labelLarge,
                        color = TealGlow
                    )
                }
                items(
                    items = favAppsOrdered,
                    key = { "selected_${it.packageName}" }
                ) { app ->
                    EditHomeAppRow(
                        app = app,
                        isSelectedInFav = true,
                        isSelectedInRowTwo = rowTwoPackages.contains(app.packageName),
                        iconCache = iconCache,
                        onToggleFav = { onToggleFavApp(app.packageName) },
                        onToggleRowTwo = { onToggleRowTwoApp(app.packageName) },
                        onMoveUp = { onMoveFavApp(app.packageName, -1) },
                        onMoveDown = { onMoveFavApp(app.packageName, +1) }
                    )
                }
            }

            if (otherApps.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "All Other Apps (Check to add to Fav Apps or star for Row 2)",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                }
                items(
                    items = otherApps,
                    key = { "avail_${it.packageName}" }
                ) { app ->
                    EditHomeAppRow(
                        app = app,
                        isSelectedInFav = false,
                        isSelectedInRowTwo = rowTwoPackages.contains(app.packageName),
                        iconCache = iconCache,
                        onToggleFav = { onToggleFavApp(app.packageName) },
                        onToggleRowTwo = { onToggleRowTwoApp(app.packageName) },
                        onMoveUp = null,
                        onMoveDown = null
                    )
                }
            }
        }

        DialogActionRow(
            title = "Reset to Automatic TV Apps",
            subtitle = "Restore default curated selection",
            icon = Icons.Filled.Refresh,
            iconTint = AmberNotice,
            testTag = "reset_home_apps_button",
            onClick = onResetAuto
        )
    }
}

@Composable
private fun EditHomeAppRow(
    app: TvAppInfo,
    isSelectedInFav: Boolean,
    isSelectedInRowTwo: Boolean,
    iconCache: AppIconCache,
    onToggleFav: () -> Unit,
    onToggleRowTwo: () -> Unit,
    onMoveUp: (() -> Unit)?,
    onMoveDown: (() -> Unit)?
) {
    val visualState = produceState<CachedAppVisual?>(
        initialValue = null,
        key1 = app.packageName,
        key2 = app.activityName
    ) {
        value = iconCache.loadVisual(
            packageName = app.packageName,
            activityName = app.activityName,
            preferBanner = false
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TvFocusableCard(
            onClick = onToggleFav,
            shape = RoundedCornerShape(14.dp),
            containerColor = if (isSelectedInFav) ObsidianElevated else ObsidianVoid.copy(alpha = 0.6f),
            focusedScale = 1.02f,
            modifier = Modifier
                .weight(1f)
                .testTag("edit_toggle_${app.packageName}")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isSelectedInFav) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = if (isSelectedInFav) "In Fav Apps" else "Not in Fav Apps",
                    tint = if (isSelectedInFav) CyanAccent else TextMuted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                val visual = visualState.value
                if (visual != null) {
                    Image(
                        bitmap = visual.bitmap,
                        contentDescription = app.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Apps,
                        contentDescription = app.label,
                        tint = TextMuted,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Toggle into Row 2 (Tools row)
        TvFocusableCard(
            onClick = onToggleRowTwo,
            shape = RoundedCornerShape(12.dp),
            containerColor = if (isSelectedInRowTwo) TealGlow.copy(alpha = 0.22f) else ObsidianElevated,
            minHeight = 48.dp,
            modifier = Modifier.size(48.dp)
        ) {
            Box(modifier = Modifier.align(Alignment.Center)) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Toggle in Row 2",
                    tint = if (isSelectedInRowTwo) TealGlow else TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (isSelectedInFav && onMoveUp != null && onMoveDown != null) {
            TvFocusableCard(
                onClick = onMoveUp,
                shape = RoundedCornerShape(12.dp),
                containerColor = ObsidianElevated,
                minHeight = 48.dp,
                modifier = Modifier.size(48.dp)
            ) { isFocused ->
                Box(modifier = Modifier.align(Alignment.Center)) {
                    Icon(
                        imageVector = Icons.Filled.ArrowUpward,
                        contentDescription = "Move earlier",
                        tint = if (isFocused) CyanAccent else TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            TvFocusableCard(
                onClick = onMoveDown,
                shape = RoundedCornerShape(12.dp),
                containerColor = ObsidianElevated,
                minHeight = 48.dp,
                modifier = Modifier.size(48.dp)
            ) { isFocused ->
                Box(modifier = Modifier.align(Alignment.Center)) {
                    Icon(
                        imageVector = Icons.Filled.ArrowDownward,
                        contentDescription = "Move later",
                        tint = if (isFocused) CyanAccent else TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AllAppsDialog(
    apps: List<TvAppInfo>,
    searchQuery: String,
    compact: Boolean,
    iconCache: AppIconCache,
    onSearchChange: (String) -> Unit,
    onLaunchApp: (TvAppInfo) -> Unit,
    onOpenAppActions: (TvAppInfo) -> Unit,
    onDismiss: () -> Unit
) {
    LiteTvModalDialog(
        title = "My Apps",
        subtitle = "${apps.size} apps • Long-press or Menu key to add to Home",
        icon = Icons.Filled.Apps,
        iconTint = CyanAccent,
        maxWidthDp = 760,
        scrollableBody = false,
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            singleLine = true,
            placeholder = { Text("Search apps...", color = TextMuted) },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = "Search", tint = CyanAccent)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear", tint = TextSecondary)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ObsidianVoid,
                unfocusedContainerColor = ObsidianVoid,
                focusedBorderColor = CyanAccent,
                unfocusedBorderColor = ObsidianOutline,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("all_apps_search_input")
        )

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 140.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
        ) {
            items(
                items = apps,
                key = { "modal_${it.packageName}_${it.activityName}" }
            ) { app ->
                AppTileCard(
                    app = app,
                    iconCache = iconCache,
                    compact = compact,
                    onLaunch = { onLaunchApp(app) },
                    onOpenMenu = { onOpenAppActions(app) }
                )
            }
        }
    }
}

@Composable
fun SystemHealthDialog(
    healthInfo: SystemHealthInfo,
    onRefresh: () -> Unit,
    onOpenStorageSettings: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val ramPercent = (healthInfo.ramUsageFraction * 100f).toInt()
    val storagePercent = (healthInfo.storageUsageFraction * 100f).toInt()
    val ramBarColor = when {
        healthInfo.isLowMemory || ramPercent >= 88 -> CoralAlert
        ramPercent >= 74 -> AmberNotice
        else -> EmeraldOk
    }
    val storageBarColor = when {
        storagePercent >= 90 -> CoralAlert
        storagePercent >= 78 -> AmberNotice
        else -> CyanAccent
    }

    LiteTvModalDialog(
        title = "System Health Monitor",
        subtitle = "${healthInfo.deviceModel} • Android ${healthInfo.androidRelease} (${healthInfo.primaryAbi})",
        icon = Icons.Filled.Memory,
        iconTint = ramBarColor,
        onDismiss = onDismiss
    ) {
        MetricBarCard(
            title = "Memory (RAM)",
            statusBadge = if (healthInfo.isLowMemory) "Low Memory Signal" else "Healthy",
            statusColor = ramBarColor,
            usedText = "${FormatUtils.formatBytes(healthInfo.ramUsedBytes)} used of ${FormatUtils.formatBytes(healthInfo.ramTotalBytes)}",
            freeText = "${FormatUtils.formatBytes(healthInfo.ramAvailableBytes)} available ($ramPercent%)",
            fraction = healthInfo.ramUsageFraction,
            barColor = ramBarColor
        )

        MetricBarCard(
            title = "Internal Storage",
            statusBadge = "$storagePercent% used",
            statusColor = storageBarColor,
            usedText = "${FormatUtils.formatBytes(healthInfo.storageUsedBytes)} used of ${FormatUtils.formatBytes(healthInfo.storageTotalBytes)}",
            freeText = "${FormatUtils.formatBytes(healthInfo.storageAvailableBytes)} free",
            fraction = healthInfo.storageUsageFraction,
            barColor = storageBarColor
        )

        Text(
            text = "Read-only system telemetry via Android ActivityManager and StatFs. LiteTV does not force-close apps or clear system tasks, keeping Android 14 memory management stable.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TvFocusableCard(
                onClick = onRefresh,
                shape = RoundedCornerShape(14.dp),
                containerColor = ObsidianElevated,
                focusedScale = 1.03f,
                modifier = Modifier
                    .weight(1f)
                    .testTag("health_refresh_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 13.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = CyanAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Refresh", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                }
            }

            TvFocusableCard(
                onClick = onOpenStorageSettings,
                shape = RoundedCornerShape(14.dp),
                containerColor = ObsidianElevated,
                focusedScale = 1.03f,
                modifier = Modifier
                    .weight(1.4f)
                    .testTag("open_storage_settings_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 13.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Storage, contentDescription = "Android Storage", tint = TealGlow, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Storage Settings", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                }
            }
        }

        DialogActionRow(
            title = "Open Android System Settings",
            subtitle = "Manage apps, display, network, and device preferences",
            icon = Icons.Filled.Settings,
            testTag = "open_android_settings_row",
            onClick = onOpenSystemSettings
        )
    }
}

@Composable
private fun MetricBarCard(
    title: String,
    statusBadge: String,
    statusColor: Color,
    usedText: String,
    freeText: String,
    fraction: Float,
    barColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianVoid.copy(alpha = 0.75f))
            .border(1.dp, ObsidianOutline.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(statusColor.copy(alpha = 0.16f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(text = statusBadge, style = MaterialTheme.typography.labelSmall, color = statusColor)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(ObsidianElevated)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0.02f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(barColor)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = usedText, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Text(text = freeText, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
        }
    }
}

@Composable
fun SwitchLauncherDialog(
    otherLaunchers: List<HomeAppInfo>,
    isLiteTvDefaultHome: Boolean,
    onRequestSetLiteTvDefault: () -> Unit,
    onLaunchOriginal: (HomeAppInfo) -> Unit,
    onOpenHomeSettings: () -> Unit,
    onOpenOwnAppInfo: () -> Unit,
    onDismiss: () -> Unit
) {
    LiteTvModalDialog(
        title = "Default TV Launcher",
        subtitle = if (isLiteTvDefaultHome) {
            "LiteTV Launcher 14 is currently your default Home"
        } else {
            "Stock TV launcher is currently handling the Home button"
        },
        icon = Icons.Filled.Home,
        iconTint = TealGlow,
        onDismiss = onDismiss
    ) {
        if (!isLiteTvDefaultHome) {
            DialogActionRow(
                title = "Set LiteTV Launcher 14 as Default Home",
                subtitle = "Keep LiteTV active when pressing the remote's Home button",
                icon = Icons.Filled.CheckCircle,
                iconTint = EmeraldOk,
                testTag = "set_litetv_default_home",
                onClick = onRequestSetLiteTvDefault
            )
        }

        if (otherLaunchers.isNotEmpty()) {
            otherLaunchers.forEach { home ->
                DialogActionRow(
                    title = "Open ${home.label}",
                    subtitle = if (home.isCurrentDefault) {
                        "Current default Home (${home.packageName})"
                    } else {
                        "Switch immediately to ${home.packageName}"
                    },
                    icon = Icons.AutoMirrored.Filled.OpenInNew,
                    iconTint = TealGlow,
                    testTag = "launch_home_${home.packageName}",
                    onClick = { onLaunchOriginal(home) }
                )
            }
        }

        DialogActionRow(
            title = "Change Default Home App (Android Settings)",
            subtitle = "Choose LiteTV or restore your original TV launcher",
            icon = Icons.Filled.Settings,
            iconTint = CyanAccent,
            testTag = "open_default_home_settings",
            onClick = onOpenHomeSettings
        )

        DialogActionRow(
            title = "LiteTV App Info (Clear Defaults)",
            subtitle = "Fallback if TV firmware hides Default Home settings",
            icon = Icons.Filled.Info,
            iconTint = TextSecondary,
            testTag = "open_own_app_info",
            onClick = onOpenOwnAppInfo
        )
    }
}

@Composable
fun RecentAppsDialog(
    recentApps: List<TvAppInfo>,
    iconCache: AppIconCache,
    onLaunchApp: (TvAppInfo) -> Unit,
    onClearHistory: () -> Unit,
    onDismiss: () -> Unit
) {
    LiteTvModalDialog(
        title = "Recent Apps Shortcut",
        subtitle = "Quickly resume apps opened from LiteTV Launcher 14",
        icon = Icons.Filled.History,
        iconTint = CyanAccent,
        onDismiss = onDismiss
    ) {
        if (recentApps.isEmpty()) {
            Text(
                text = "No apps launched yet. Select any app on the home screen to build your quick recent list.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        } else {
            recentApps.forEach { app ->
                RecentMiniChip(
                    app = app,
                    iconCache = iconCache,
                    relativeTime = FormatUtils.formatRelativeTime(app.lastLaunchedAt),
                    onLaunch = { onLaunchApp(app) },
                    onOpenMenu = { },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            DialogActionRow(
                title = "Clear Launcher History List",
                subtitle = "Removes shortcuts from this list only (does not close running apps)",
                icon = Icons.Filled.DeleteSweep,
                iconTint = AmberNotice,
                testTag = "clear_recent_history_button",
                onClick = onClearHistory
            )
        }
    }
}

@Composable
fun AppActionsDialog(
    app: TvAppInfo,
    onLaunch: () -> Unit,
    onToggleFavApps: () -> Unit,
    onToggleRowTwo: () -> Unit,
    onToggleHidden: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onDismiss: () -> Unit
) {
    LiteTvModalDialog(
        title = app.label,
        subtitle = app.packageName,
        icon = Icons.AutoMirrored.Filled.OpenInNew,
        iconTint = CyanAccent,
        onDismiss = onDismiss
    ) {
        DialogActionRow(
            title = "Open ${app.label}",
            subtitle = if (app.isTvNative) "Launch Android TV experience" else "Launch application",
            icon = Icons.AutoMirrored.Filled.OpenInNew,
            iconTint = TealGlow,
            testTag = "action_open_app",
            onClick = onLaunch
        )

        DialogActionRow(
            title = if (app.isInHomeDock) "Remove from Fav Apps (Row 1)" else "Add to Fav Apps (Row 1)",
            subtitle = if (app.isInHomeDock) "Remove from the big square Fav Apps row" else "Show in your big square Fav Apps row",
            icon = Icons.Filled.Edit,
            iconTint = CyanAccent,
            testTag = "action_toggle_home_dock",
            onClick = {
                onToggleFavApps()
                onDismiss()
            }
        )

        DialogActionRow(
            title = if (app.isInRowTwo) "Remove from Tools Row (Row 2)" else "Add to Tools Row (Row 2)",
            subtitle = if (app.isInRowTwo) "Remove from the bottom Tools row" else "Pin alongside Tools in the second bottom row",
            icon = Icons.Filled.Star,
            iconTint = TealGlow,
            testTag = "action_toggle_row_two",
            onClick = {
                onToggleRowTwo()
                onDismiss()
            }
        )

        DialogActionRow(
            title = "Hide from My Apps",
            subtitle = "You can restore hidden apps anytime in Settings",
            icon = Icons.Filled.VisibilityOff,
            iconTint = AmberNotice,
            testTag = "action_hide_app",
            onClick = onToggleHidden
        )

        DialogActionRow(
            title = "App Info (Android Settings)",
            subtitle = "View app storage, cache, permissions, or uninstall",
            icon = Icons.Filled.Info,
            iconTint = TextSecondary,
            testTag = "action_app_info",
            onClick = onOpenAppInfo
        )
    }
}

@Composable
fun LauncherSettingsDialog(
    preferences: LauncherPreferences,
    hiddenApps: List<TvAppInfo>,
    isLiteTvDefaultHome: Boolean,
    onRequestSetLiteTvDefault: () -> Unit,
    onOpenEditHomeApps: () -> Unit,
    onOpenAllApps: () -> Unit,
    onOpenRecentApps: () -> Unit,
    onOpenSystemHealth: () -> Unit,
    onOpenWifiSettings: () -> Unit,
    onOpenSwitchLauncher: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onToggle24HourClock: (Boolean) -> Unit,
    onToggleShowSystemApps: (Boolean) -> Unit,
    onToggleAmbientArt: (Boolean) -> Unit,
    onToggleCompactGrid: (Boolean) -> Unit,
    onUnhideApp: (String) -> Unit,
    onRefreshApps: () -> Unit,
    onDismiss: () -> Unit
) {
    LiteTvModalDialog(
        title = "Settings & Quick Tools",
        subtitle = "LiteTV Launcher 14 • Tuned for 2 GB RAM TVs",
        icon = Icons.Filled.Settings,
        iconTint = CyanAccent,
        onDismiss = onDismiss
    ) {
        if (!isLiteTvDefaultHome) {
            DialogActionRow(
                title = "Set LiteTV as Default Home",
                subtitle = "Stop the remote Home button from opening the stock launcher",
                icon = Icons.Filled.CheckCircle,
                iconTint = EmeraldOk,
                testTag = "settings_set_default_home",
                onClick = onRequestSetLiteTvDefault
            )
        }

        DialogActionRow(
            title = "Edit Home Screen Apps",
            subtitle = "Choose and reorder apps in Fav Apps & Tools rows",
            icon = Icons.Filled.Edit,
            iconTint = TealGlow,
            testTag = "settings_edit_home_apps",
            onClick = onOpenEditHomeApps
        )

        DialogActionRow(
            title = "My Apps (All Installed)",
            subtitle = "Browse and search every app on your TV",
            icon = Icons.Filled.Apps,
            iconTint = CyanAccent,
            testTag = "settings_all_apps",
            onClick = onOpenAllApps
        )

        DialogActionRow(
            title = "Recent Apps Shortcut",
            subtitle = "Quickly reopen recently launched apps",
            icon = Icons.Filled.History,
            iconTint = CyanAccent,
            testTag = "settings_recent_apps",
            onClick = onOpenRecentApps
        )

        DialogActionRow(
            title = "RAM & Storage Monitor",
            subtitle = "View safe, read-only memory and storage health",
            icon = Icons.Filled.Memory,
            iconTint = EmeraldOk,
            testTag = "settings_system_health",
            onClick = onOpenSystemHealth
        )

        DialogActionRow(
            title = "Wi-Fi Settings",
            subtitle = "Open Android TV network and Wi-Fi connections",
            icon = Icons.Filled.Wifi,
            iconTint = CyanAccent,
            testTag = "settings_wifi",
            onClick = onOpenWifiSettings
        )

        DialogActionRow(
            title = "Default Launcher / Original TV",
            subtitle = "Switch back to your original launcher or change default Home",
            icon = Icons.Filled.Home,
            iconTint = TealGlow,
            testTag = "settings_switch_launcher",
            onClick = onOpenSwitchLauncher
        )

        DialogActionRow(
            title = "Android System Settings",
            subtitle = "Open full Android TV device settings",
            icon = Icons.Filled.Settings,
            iconTint = TextSecondary,
            testTag = "settings_android_system",
            onClick = onOpenSystemSettings
        )

        Spacer(modifier = Modifier.height(4.dp))
        HorizontalDivider(color = ObsidianOutline.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(4.dp))

        SettingsToggleRow(
            title = "24-Hour Clock",
            subtitle = "Display time in 24h format on Home",
            checked = preferences.use24HourClock,
            testTag = "toggle_24h_clock",
            onCheckedChange = onToggle24HourClock
        )

        SettingsToggleRow(
            title = "Show System Utilities in My Apps",
            subtitle = "Include pre-installed system tools inside My Apps",
            checked = preferences.showSystemApps,
            testTag = "toggle_system_apps",
            onCheckedChange = onToggleShowSystemApps
        )

        SettingsToggleRow(
            title = "Time-of-Day Dynamic Gradient",
            subtitle = "Morning, midday, and evening/night light-blue ambience",
            checked = preferences.showAmbientArt,
            testTag = "toggle_ambient_art",
            onCheckedChange = onToggleAmbientArt
        )

        SettingsToggleRow(
            title = "Compact App Logos",
            subtitle = "Slightly smaller cards to fit more apps on screen",
            checked = preferences.compactGrid,
            testTag = "toggle_compact_grid",
            onCheckedChange = onToggleCompactGrid
        )

        DialogActionRow(
            title = "Rescan Installed Apps",
            subtitle = "Refresh app list and clear cached icons",
            icon = Icons.Filled.Refresh,
            iconTint = TealGlow,
            testTag = "settings_refresh_apps",
            onClick = {
                onRefreshApps()
                onDismiss()
            }
        )

        if (hiddenApps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Hidden Apps (${hiddenApps.size}) — Select to restore",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary
            )
            hiddenApps.forEach { app ->
                DialogActionRow(
                    title = "Restore ${app.label}",
                    subtitle = app.packageName,
                    icon = Icons.Filled.Visibility,
                    iconTint = EmeraldOk,
                    testTag = "unhide_${app.packageName}",
                    onClick = { onUnhideApp(app.packageName) }
                )
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    TvFocusableCard(
        onClick = { onCheckedChange(!checked) },
        shape = RoundedCornerShape(14.dp),
        containerColor = ObsidianElevated,
        focusedScale = 1.02f,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ObsidianVoid,
                    checkedTrackColor = CyanAccent,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = ObsidianVoid
                )
            )
        }
    }
}
