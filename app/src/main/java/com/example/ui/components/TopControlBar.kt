package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsInputHdmi
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FormatUtils
import com.example.model.SystemHealthInfo
import com.example.ui.theme.AmberNotice
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.TealGlow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun TopControlBar(
    currentTimeMillis: Long,
    healthInfo: SystemHealthInfo,
    use24HourClock: Boolean,
    isWideLayout: Boolean,
    onSwitchHdmi1: () -> Unit,
    onSwitchHdmi2: () -> Unit,
    onOpenWifiSettings: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSystemHealth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timePattern = if (use24HourClock) "HH:mm" else "h:mm a"
    val timeText = SimpleDateFormat(timePattern, Locale.getDefault()).format(Date(currentTimeMillis))
    val dateText = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date(currentTimeMillis))

    val hour = Calendar.getInstance().apply { timeInMillis = currentTimeMillis }.get(Calendar.HOUR_OF_DAY)
    val bengaliGreeting = when (hour) {
        in 5..11 -> "শুভ সকাল"
        in 12..15 -> "শুভ দুপুর"
        in 16..18 -> "শুভ বিকাল"
        else -> "শুভ রাত্রি"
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
        verticalAlignment = Alignment.Top
    ) {
        // Top-Left: Large Time, Date underneath, Bengali Greeting underneath
        Column(
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Text(
                text = timeText,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (isWideLayout) 56.sp else 40.sp,
                lineHeight = if (isWideLayout) 60.sp else 44.sp,
                letterSpacing = (-1).sp,
                color = TextPrimary,
                modifier = Modifier.testTag("home_clock_text")
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = dateText,
                style = if (isWideLayout) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = TextSecondary,
                modifier = Modifier.testTag("home_date_text")
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = bengaliGreeting,
                fontSize = if (isWideLayout) 22.sp else 18.sp,
                lineHeight = if (isWideLayout) 28.sp else 24.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.sp,
                color = TealGlow,
                modifier = Modifier.testTag("home_greeting_text")
            )
        }

        // Top-Right Corner: Compact HDMI 1, HDMI 2, Wi-Fi, and Gear at the far right corner
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CornerMiniChip(
                    label = "HDMI 1",
                    icon = Icons.Filled.SettingsInputHdmi,
                    contentDescription = "Switch to HDMI 1",
                    onClick = onSwitchHdmi1,
                    modifier = Modifier.testTag("hdmi_1_button")
                )

                CornerMiniChip(
                    label = "HDMI 2",
                    icon = Icons.Filled.SettingsInputHdmi,
                    contentDescription = "Switch to HDMI 2",
                    onClick = onSwitchHdmi2,
                    modifier = Modifier.testTag("hdmi_2_button")
                )

                CornerIconChip(
                    icon = Icons.Filled.Wifi,
                    contentDescription = "Wi-Fi Settings",
                    iconTint = CyanAccent,
                    onClick = onOpenWifiSettings,
                    modifier = Modifier.testTag("wifi_settings_button")
                )

                CornerIconChip(
                    icon = Icons.Filled.Settings,
                    contentDescription = "Settings",
                    iconTint = TextPrimary,
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("settings_pill")
                )
            }

            // Quiet, safe RAM & Storage status badge right below corner controls
            TvFocusableCard(
                onClick = onOpenSystemHealth,
                shape = RoundedCornerShape(999.dp),
                containerColor = ObsidianSurface.copy(alpha = 0.55f),
                focusedContainerColor = ObsidianElevated,
                unfocusedBorderColor = ObsidianOutline.copy(alpha = 0.4f),
                focusedScale = 1.04f,
                minHeight = 40.dp,
                modifier = Modifier.testTag("system_health_pill")
            ) { isFocused ->
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(ramHealthColor)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Icon(
                        imageVector = Icons.Filled.Memory,
                        contentDescription = "System RAM and Storage Monitor",
                        tint = if (isFocused) CyanAccent else TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "RAM $ramPercent% · $storageFreeLabel free",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isFocused) TextPrimary else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun CornerMiniChip(
    label: String,
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TvFocusableCard(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        containerColor = ObsidianSurface.copy(alpha = 0.65f),
        focusedContainerColor = ObsidianElevated,
        unfocusedBorderColor = ObsidianOutline.copy(alpha = 0.5f),
        focusedScale = 1.05f,
        minHeight = 48.dp,
        modifier = modifier
    ) { isFocused ->
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (isFocused) CyanAccent else TealGlow,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun CornerIconChip(
    icon: ImageVector,
    contentDescription: String,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TvFocusableCard(
        onClick = onClick,
        shape = CircleShape,
        containerColor = ObsidianSurface.copy(alpha = 0.65f),
        focusedContainerColor = ObsidianElevated,
        unfocusedBorderColor = ObsidianOutline.copy(alpha = 0.5f),
        focusedScale = 1.06f,
        minHeight = 48.dp,
        modifier = modifier.size(48.dp)
    ) { isFocused ->
        Box(
            modifier = Modifier.align(Alignment.Center),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (isFocused) CyanAccent else iconTint,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}
