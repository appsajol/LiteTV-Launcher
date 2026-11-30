package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppIconCache
import com.example.data.CachedAppVisual
import com.example.model.TvAppInfo
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Large, un-squished app logo card used in the two editable bottom Home rows.
 * Always preserves the natural aspect ratio of both 1:1 icons and 16:9 TV banners.
 */
@Composable
fun HomeDockAppCard(
    app: TvAppInfo,
    iconCache: AppIconCache,
    compact: Boolean,
    isWideScreen: Boolean,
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

    val cardWidth = when {
        compact && isWideScreen -> 136.dp
        isWideScreen -> 158.dp
        compact -> 118.dp
        else -> 134.dp
    }
    val cardHeight = when {
        compact && isWideScreen -> 118.dp
        isWideScreen -> 134.dp
        compact -> 108.dp
        else -> 122.dp
    }
    val iconSlotHeight = if (compact) 58.dp else 68.dp
    val squareIconSize = if (compact) 54.dp else 64.dp

    TvFocusableCard(
        onClick = onLaunch,
        onMenuAction = onOpenMenu,
        shape = RoundedCornerShape(20.dp),
        containerColor = ObsidianSurface.copy(alpha = 0.66f),
        focusedContainerColor = ObsidianElevated.copy(alpha = 0.94f),
        unfocusedBorderColor = ObsidianOutline.copy(alpha = 0.45f),
        focusedScale = 1.06f,
        modifier = modifier
            .width(cardWidth)
            .height(cardHeight)
            .testTag("home_app_tile_${app.packageName}")
    ) { isFocused ->
        val visual = visualState.value

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(iconSlotHeight),
                contentAlignment = Alignment.Center
            ) {
                when {
                    visual != null && visual.isWideBanner -> {
                        Image(
                            bitmap = visual.bitmap,
                            contentDescription = app.label,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .heightIn(max = iconSlotHeight)
                                .aspectRatio(
                                    ratio = visual.aspectRatio.coerceIn(1.35f, 2.15f),
                                    matchHeightConstraintsFirst = true
                                )
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                    visual != null -> {
                        Image(
                            bitmap = visual.bitmap,
                            contentDescription = app.label,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(squareIconSize)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .size(squareIconSize)
                                .clip(RoundedCornerShape(16.dp))
                                .background(ObsidianVoid.copy(alpha = 0.7f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Apps,
                                contentDescription = app.label,
                                tint = TextMuted,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = app.label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Medium,
                color = if (isFocused) TextPrimary else TextPrimary.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun AppTileCard(
    app: TvAppInfo,
    iconCache: AppIconCache,
    compact: Boolean,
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

    val tileHeight = if (compact) 114.dp else 128.dp
    val iconBoxHeight = if (compact) 54.dp else 62.dp

    TvFocusableCard(
        onClick = onLaunch,
        onMenuAction = onOpenMenu,
        shape = RoundedCornerShape(16.dp),
        containerColor = ObsidianElevated,
        focusedContainerColor = ObsidianOutline.copy(alpha = 0.7f),
        focusedScale = 1.03f,
        modifier = modifier
            .height(tileHeight)
            .testTag("app_tile_${app.packageName}")
    ) { isFocused ->
        val visual = visualState.value

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(iconBoxHeight),
                contentAlignment = Alignment.Center
            ) {
                when {
                    visual != null && visual.isWideBanner -> {
                        Image(
                            bitmap = visual.bitmap,
                            contentDescription = app.label,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .heightIn(max = iconBoxHeight)
                                .aspectRatio(
                                    ratio = visual.aspectRatio.coerceIn(1.35f, 2.15f),
                                    matchHeightConstraintsFirst = true
                                )
                                .clip(RoundedCornerShape(10.dp))
                        )
                    }
                    visual != null -> {
                        Image(
                            bitmap = visual.bitmap,
                            contentDescription = app.label,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(if (compact) 48.dp else 54.dp)
                                .clip(RoundedCornerShape(13.dp))
                        )
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .size(if (compact) 48.dp else 54.dp)
                                .clip(RoundedCornerShape(13.dp))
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
        containerColor = ObsidianElevated,
        focusedContainerColor = ObsidianOutline.copy(alpha = 0.7f),
        focusedScale = 1.02f,
        modifier = modifier
            .width(204.dp)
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
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(40.dp)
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
                    color = if (isFocused) TextPrimary else TextPrimary.copy(alpha = 0.92f),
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
