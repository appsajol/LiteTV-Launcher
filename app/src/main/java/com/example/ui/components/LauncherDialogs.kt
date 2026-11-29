package com.example.ui.components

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppIconCache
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
                .widthIn(max = 560.dp)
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

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = ObsidianOutline.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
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
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isFocused) CyanAccent else iconTint,
                modifier = Modifier.size(22.dp)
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
    onLaunchOriginal: (HomeAppInfo) -> Unit,
    onOpenHomeSettings: () -> Unit,
    onOpenOwnAppInfo: () -> Unit,
    onDismiss: () -> Unit
) {
    LiteTvModalDialog(
        title = "Switch Back to Original Launcher",
        subtitle = if (isLiteTvDefaultHome) {
            "LiteTV Launcher 14 is currently your default Home"
        } else {
            "Choose a launcher to open or change default Home"
        },
        icon = Icons.Filled.Home,
        iconTint = TealGlow,
        onDismiss = onDismiss
    ) {
        if (otherLaunchers.isEmpty()) {
            Text(
                text = "No alternate Home launchers were reported directly. Use Android Default Home Settings below to switch back to your TV's built-in launcher.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        } else {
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
            title = "Change Default Home App",
            subtitle = "Opens Android Default Home settings to restore your stock launcher",
            icon = Icons.Filled.Settings,
            iconTint = CyanAccent,
            testTag = "open_default_home_settings",
            onClick = onOpenHomeSettings
        )

        DialogActionRow(
            title = "LiteTV App Info (Clear Defaults)",
            subtitle = "Fallback if your TV firmware hides Default Home settings",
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
    onTogglePin: () -> Unit,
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
            title = if (app.isPinned) "Unpin from Quick Access" else "Pin to Quick Access",
            subtitle = if (app.isPinned) "Remove from the top favorites row" else "Keep at the front of your top row",
            icon = Icons.Filled.PushPin,
            iconTint = CyanAccent,
            testTag = "action_pin_app",
            onClick = {
                onTogglePin()
                onDismiss()
            }
        )

        DialogActionRow(
            title = "Hide from Home Grid",
            subtitle = "You can restore hidden apps anytime in Launcher Settings",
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
    onToggle24HourClock: (Boolean) -> Unit,
    onToggleShowSystemApps: (Boolean) -> Unit,
    onToggleAmbientArt: (Boolean) -> Unit,
    onToggleCompactGrid: (Boolean) -> Unit,
    onUnhideApp: (String) -> Unit,
    onRefreshApps: () -> Unit,
    onDismiss: () -> Unit
) {
    LiteTvModalDialog(
        title = "Launcher Settings",
        subtitle = "Tuned for low-RAM Android 14 Smart TVs",
        icon = Icons.Filled.Settings,
        iconTint = CyanAccent,
        onDismiss = onDismiss
    ) {
        SettingsToggleRow(
            title = "24-Hour Clock",
            subtitle = "Display time in 24h format on the top bar",
            checked = preferences.use24HourClock,
            testTag = "toggle_24h_clock",
            onCheckedChange = onToggle24HourClock
        )

        SettingsToggleRow(
            title = "Show System Apps",
            subtitle = "Include pre-installed TV settings and system tools",
            checked = preferences.showSystemApps,
            testTag = "toggle_system_apps",
            onCheckedChange = onToggleShowSystemApps
        )

        SettingsToggleRow(
            title = "Subtle Ambient Backdrop",
            subtitle = "Turn off for pure obsidian background & lowest memory usage",
            checked = preferences.showAmbientArt,
            testTag = "toggle_ambient_art",
            onCheckedChange = onToggleAmbientArt
        )

        SettingsToggleRow(
            title = "Compact App Grid",
            subtitle = "Fit more app tiles per screen with tighter spacing",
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
