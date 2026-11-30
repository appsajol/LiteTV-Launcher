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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.theme.TealGlow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.absoluteValue

private val FavTileTintPalette = listOf(
    Color(0xFF1F3B5C),
    Color(0xFF3E2D1C),
    Color(0xFF471B25),
    Color(0xFF193C3A),
    Color(0xFF28244D),
    Color(0xFF1E3A54)
)

/**
 * Large square logo card matching the reference "Fav Apps" row.
 * Logos fill the tile generously without any squishing or flattening.
 */
@Composable
fun FavSquareAppTile(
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

    val tileSize = when {
        compact && isWideScreen -> 132.dp
        isWideScreen -> 154.dp
        compact -> 108.dp
        else -> 124.dp
    }
    val iconSize = when {
        compact && isWideScreen -> 92.dp
        isWideScreen -> 112.dp
        compact -> 76.dp
        else -> 88.dp
    }

    val tintBase = remember(app.packageName) {
        val idx = app.packageName.hashCode().absoluteValue % FavTileTintPalette.size
        FavTileTintPalette[idx]
    }

    TvFocusableCard(
        onClick = onLaunch,
        onMenuAction = onOpenMenu,
        shape = RoundedCornerShape(22.dp),
        containerColor = tintBase.copy(alpha = 0.78f),
        focusedContainerColor = tintBase.copy(alpha = 0.96f),
        unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
        focusedBorderColor = CyanAccent,
        focusedScale = 1.07f,
        modifier = modifier
            .size(tileSize)
            .testTag("home_app_tile_${app.packageName}")
    ) { isFocused ->
        val visual = visualState.value

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                visual != null && visual.isWideBanner -> {
                    Image(
                        bitmap = visual.bitmap,
                        contentDescription = app.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = iconSize)
                            .aspectRatio(
                                ratio = visual.aspectRatio.coerceIn(1.35f, 2.15f),
                                matchHeightConstraintsFirst = false
                            )
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
                visual != null -> {
                    Image(
                        bitmap = visual.bitmap,
                        contentDescription = app.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(iconSize)
                            .clip(RoundedCornerShape(20.dp))
                    )
                }
                else -> {
                    Icon(
                        imageVector = Icons.Filled.Apps,
                        contentDescription = app.label,
                        tint = TextPrimary.copy(alpha = 0.75f),
                        modifier = Modifier.size(iconSize * 0.55f)
                    )
                }
            }

            if (isFocused) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianVoid.copy(alpha = 0.82f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Large "+" square tile at the end of the Fav Apps row for customizing/adding apps.
 */
@Composable
fun FavAddSquareTile(
    compact: Boolean,
    isWideScreen: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileSize = when {
        compact && isWideScreen -> 132.dp
        isWideScreen -> 154.dp
        compact -> 108.dp
        else -> 124.dp
    }

    TvFocusableCard(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        containerColor = Color(0xFF1E7B68).copy(alpha = 0.72f),
        focusedContainerColor = Color(0xFF23927B).copy(alpha = 0.94f),
        unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
        focusedBorderColor = CyanAccent,
        focusedScale = 1.07f,
        modifier = modifier
            .size(tileSize)
            .testTag("edit_home_apps_pill")
    ) { isFocused ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Edit or add Home apps",
                tint = if (isFocused) Color.White else Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(if (isWideScreen) 52.dp else 42.dp)
            )
        }
    }
}

/**
 * Wide rounded-rectangle card matching the reference "Tools" bottom row.
 */
@Composable
fun ToolsWideTile(
    label: String,
    icon: ImageVector,
    tintColor: Color,
    compact: Boolean,
    isWideScreen: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val width = when {
        compact && isWideScreen -> 180.dp
        isWideScreen -> 208.dp
        compact -> 144.dp
        else -> 164.dp
    }
    val height = when {
        compact && isWideScreen -> 106.dp
        isWideScreen -> 122.dp
        compact -> 92.dp
        else -> 104.dp
    }

    TvFocusableCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        containerColor = tintColor.copy(alpha = 0.78f),
        focusedContainerColor = tintColor.copy(alpha = 0.96f),
        unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
        focusedBorderColor = CyanAccent,
        focusedScale = 1.06f,
        modifier = modifier
            .width(width)
            .height(height)
    ) { isFocused ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isFocused) 0.12f else 0.05f),
                            Color.Transparent
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(if (isWideScreen) 44.dp else 36.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Wide rounded-rectangle tile for user-selected apps placed into the second bottom row.
 */
@Composable
fun ToolsCustomAppWideTile(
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

    val width = when {
        compact && isWideScreen -> 180.dp
        isWideScreen -> 208.dp
        compact -> 144.dp
        else -> 164.dp
    }
    val height = when {
        compact && isWideScreen -> 106.dp
        isWideScreen -> 122.dp
        compact -> 92.dp
        else -> 104.dp
    }
    val tintBase = remember(app.packageName) {
        val idx = app.packageName.hashCode().absoluteValue % FavTileTintPalette.size
        FavTileTintPalette[idx]
    }

    TvFocusableCard(
        onClick = onLaunch,
        onMenuAction = onOpenMenu,
        shape = RoundedCornerShape(18.dp),
        containerColor = tintBase.copy(alpha = 0.80f),
        focusedContainerColor = tintBase.copy(alpha = 0.96f),
        unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
        focusedBorderColor = CyanAccent,
        focusedScale = 1.06f,
        modifier = modifier
            .width(width)
            .height(height)
            .testTag("row2_app_tile_${app.packageName}")
    ) {
        val visual = visualState.value
        val iconSlotHeight = if (isWideScreen) 58.dp else 46.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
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
                                .clip(RoundedCornerShape(10.dp))
                        )
                    }
                    visual != null -> {
                        Image(
                            bitmap = visual.bitmap,
                            contentDescription = app.label,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(iconSlotHeight)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }
                    else -> {
                        Icon(
                            imageVector = Icons.Filled.Apps,
                            contentDescription = app.label,
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = app.label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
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
