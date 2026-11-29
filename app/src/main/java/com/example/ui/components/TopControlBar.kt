package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tv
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FormatUtils
import com.example.model.SystemHealthInfo
import com.example.ui.theme.AmberNotice
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TealGlow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TopControlBar(
    healthInfo: SystemHealthInfo,
    recentCount: Int,
    use24HourClock: Boolean,
    isSearchActive: Boolean,
    isWideLayout: Boolean,
    onOpenSystemHealth: () -> Unit,
    onOpenRecentApps: () -> Unit,
    onToggleSearch: () -> Unit,
    onOpenSwitchLauncher: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            val millisIntoMinute = currentTimeMillis % 60_000L
            delay((60_000L - millisIntoMinute).coerceAtLeast(1_000L))
        }
    }

    val timePattern = if (use24HourClock) "HH:mm" else "h:mm a"
    val timeText = remember(currentTimeMillis, timePattern) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(Date(currentTimeMillis))
    }
    val dateText = remember(currentTimeMillis) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(currentTimeMillis))
    }

    val ramPercent = (healthInfo.ramUsageFraction * 100f).toInt()
    val ramHealthColor = when {
        healthInfo.isLowMemory || ramPercent >= 88 -> CoralAlert
        ramPercent >= 74 -> AmberNotice
        else -> EmeraldOk
    }
    val storageFreeLabel = FormatUtils.formatCompactBytes(healthInfo.storageAvailableBytes)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Brand & Clock Cluster
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CyanAccent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Tv,
                    contentDescription = "LiteTV Launcher 14",
                    tint = CyanAccent,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    if (isWideLayout) {
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                Text(
                    text = "LiteTV 14",
                    style = MaterialTheme.typography.labelSmall,
                    color = TealGlow
                )
            }
        }

        // Action & Telemetry Pills (D-pad navigable)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TopActionPill(
                label = if (isWideLayout) "RAM $ramPercent%  •  $storageFreeLabel free" else "RAM $ramPercent%",
                icon = Icons.Filled.Memory,
                contentDescription = "System RAM and storage health monitor",
                accentDotColor = ramHealthColor,
                onClick = onOpenSystemHealth,
                modifier = Modifier.testTag("system_health_pill")
            )

            TopActionPill(
                label = if (recentCount > 0) "Recent ($recentCount)" else "Recent",
                icon = Icons.Filled.History,
                contentDescription = "Recent apps shortcut",
                onClick = onOpenRecentApps,
                modifier = Modifier.testTag("recent_apps_pill")
            )

            TopActionPill(
                label = if (isSearchActive) "Close" else "Filter",
                icon = if (isSearchActive) Icons.Filled.Close else Icons.Filled.Search,
                contentDescription = "Filter installed apps",
                isHighlighted = isSearchActive,
                onClick = onToggleSearch,
                modifier = Modifier.testTag("filter_apps_pill")
            )

            TopActionPill(
                label = if (isWideLayout) "Original Launcher" else "Home",
                icon = Icons.Filled.Home,
                contentDescription = "Switch back to original TV launcher",
                iconTint = TealGlow,
                onClick = onOpenSwitchLauncher,
                modifier = Modifier.testTag("switch_launcher_pill")
            )

            TopActionPill(
                label = if (isWideLayout) "Settings" else "",
                icon = Icons.Filled.Settings,
                contentDescription = "Launcher settings",
                onClick = onOpenSettings,
                modifier = Modifier.testTag("settings_pill")
            )
        }
    }
}

@Composable
private fun TopActionPill(
    label: String,
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color = TextPrimary,
    accentDotColor: Color? = null,
    isHighlighted: Boolean = false
) {
    TvFocusableCard(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        containerColor = if (isHighlighted) CyanAccent.copy(alpha = 0.18f) else ObsidianSurface.copy(alpha = 0.9f),
        focusedContainerColor = ObsidianElevated,
        focusedScale = 1.05f,
        minHeight = 48.dp,
        modifier = modifier
    ) { isFocused ->
        Row(
            modifier = Modifier.padding(
                horizontal = if (label.isEmpty()) 14.dp else 16.dp,
                vertical = 11.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (accentDotColor != null) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentDotColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (isFocused) CyanAccent else iconTint,
                modifier = Modifier.size(18.dp)
            )
            if (label.isNotEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isFocused) FontWeight.Bold else FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
