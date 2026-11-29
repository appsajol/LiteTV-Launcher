package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppIconCache
import com.example.data.CachedAppVisual
import com.example.model.TvAppInfo
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TealGlow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AppTileCard(
    app: TvAppInfo,
    iconCache: AppIconCache,
    compact: Boolean,
    isQuickAccessTile: Boolean = false,
    onLaunch: () -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visualState = produceState<CachedAppVisual?>(
        initialValue = null,
        key1 = app.packageName,
        key2 = app.activityName,
        key3 = app.isTvNative
    ) {
        value = iconCache.loadVisual(
            packageName = app.packageName,
            activityName = app.activityName,
            preferBanner = app.isTvNative
        )
    }

    val tileHeight = when {
        isQuickAccessTile -> 114.dp
        compact -> 108.dp
        else -> 124.dp
    }

    TvFocusableCard(
        onClick = onLaunch,
        onMenuAction = onOpenMenu,
        shape = RoundedCornerShape(16.dp),
        containerColor = ObsidianSurface.copy(alpha = 0.92f),
        focusedContainerColor = ObsidianElevated,
        focusedScale = 1.05f,
        modifier = modifier
            .height(tileHeight)
            .testTag("app_tile_${app.packageName}")
    ) { isFocused ->
        val visual = visualState.value

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
        ) {
            // Top subtle status badges (Pin / TV)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (app.isPinned) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(CyanAccent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PushPin,
                            contentDescription = "Pinned app",
                            tint = CyanAccent,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
                if (app.isTvNative) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(TealGlow.copy(alpha = 0.15f))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "TV",
                            style = MaterialTheme.typography.labelSmall,
                            color = TealGlow
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (visual != null && visual.isWideBanner) {
                    Image(
                        bitmap = visual.bitmap,
                        contentDescription = app.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth(0.78f)
                            .height(if (compact) 48.dp else 56.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianVoid)
                    )
                } else if (visual != null) {
                    Image(
                        bitmap = visual.bitmap,
                        contentDescription = app.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(if (compact) 44.dp else 50.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(if (compact) 44.dp else 50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianVoid),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Apps,
                            contentDescription = app.label,
                            tint = TextMuted,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isFocused) TextPrimary else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun RecentMiniChip(
    app: TvAppInfo,
    iconCache: AppIconCache,
    relativeTime: String,
    onLaunch: () -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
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

    TvFocusableCard(
        onClick = onLaunch,
        onMenuAction = onOpenMenu,
        shape = RoundedCornerShape(14.dp),
        containerColor = ObsidianSurface.copy(alpha = 0.92f),
        focusedContainerColor = ObsidianElevated,
        focusedScale = 1.03f,
        modifier = modifier
            .width(210.dp)
            .height(66.dp)
            .testTag("recent_chip_${app.packageName}")
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val visual = visualState.value
            if (visual != null) {
                Image(
                    bitmap = visual.bitmap,
                    contentDescription = app.label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianVoid),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Apps,
                        contentDescription = app.label,
                        tint = TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isFocused) TextPrimary else TextPrimary.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (relativeTime.isNotEmpty()) {
                    Text(
                        text = relativeTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isFocused) CyanAccent else TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
