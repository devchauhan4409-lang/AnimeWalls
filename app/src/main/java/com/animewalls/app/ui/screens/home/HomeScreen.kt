package com.animewalls.app.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.animewalls.app.domain.model.DataSourceMode
import com.animewalls.app.domain.model.GridColumnsMode
import com.animewalls.app.domain.model.Wallpaper
import com.animewalls.app.domain.model.WallpaperSource
import com.animewalls.app.ui.components.ShimmerBox
import com.animewalls.app.ui.components.StateMessageCard
import com.animewalls.app.ui.components.WallpaperCard
import com.animewalls.app.ui.theme.AmethystPrimary
import com.animewalls.app.ui.theme.CardScrimBrush
import com.animewalls.app.ui.theme.DeepPlum
import com.animewalls.app.ui.theme.ErrorRose
import com.animewalls.app.ui.theme.GlassBorder
import com.animewalls.app.ui.theme.OrchidSecondary
import com.animewalls.app.ui.theme.SubtleBorder
import com.animewalls.app.ui.theme.TextPrimary
import com.animewalls.app.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    defaultColumns: Int,
    bottomContentPadding: androidx.compose.ui.unit.Dp,
    onSelectCategory: (String) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onWallpaperClick: (Wallpaper) -> Unit,
    onToggleFavorite: (Wallpaper) -> Unit,
    modifier: Modifier = Modifier
) {
    val gridState = rememberLazyGridState()
    val pullState = rememberPullToRefreshState()

    val columnCount = when (uiState.settings.gridColumnsMode) {
        GridColumnsMode.AUTO -> defaultColumns
        GridColumnsMode.TWO -> 2
        GridColumnsMode.THREE -> 3
    }

    val shouldLoadMore by remember(uiState.wallpapers.size, uiState.hasMore, uiState.isLoadingMore) {
        derivedStateOf {
            val layoutInfo = gridState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 0 && lastVisible >= totalItems - 6
        }
    }

    LaunchedEffect(shouldLoadMore, uiState.hasMore, uiState.isLoadingMore) {
        if (shouldLoadMore && uiState.hasMore && !uiState.isLoadingMore && !uiState.isLoading) {
            onLoadMore()
        }
    }

    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        state = pullState,
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = pullState,
                isRefreshing = uiState.isRefreshing,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = DeepPlum,
                color = OrchidSecondary
            )
        }
    ) {
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(columnCount),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = bottomContentPadding + 16.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Header
            item(span = { GridItemSpan(maxLineSpan) }, key = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF7C3AED), Color(0xFFC084FC))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "AnimeWalls",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = when (uiState.settings.dataSourceMode) {
                                DataSourceMode.ALL -> "Studio curated & live SFW gallery"
                                DataSourceMode.SAFEBOORU_ONLY -> "Live Safebooru SFW feed"
                                DataSourceMode.CURATED_ONLY -> "Offline studio collection"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = DeepPlum.copy(alpha = 0.85f),
                        border = BorderStroke(0.8.dp, SubtleBorder)
                    ) {
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh wallpapers",
                                tint = OrchidSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Spotlight Carousel (only on "All")
            if (uiState.selectedCategoryId == "all" && uiState.featured.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "spotlight") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Featured Collection",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(bottom = 10.dp, top = 4.dp)
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(end = 4.dp)
                        ) {
                            items(uiState.featured, key = { "feat_${it.id}" }) { wall ->
                                FeaturedSpotlightCard(
                                    wallpaper = wall,
                                    onClick = { onWallpaperClick(wall) }
                                )
                            }
                        }
                    }
                }
            }

            // Category Filter Chips
            item(span = { GridItemSpan(maxLineSpan) }, key = "chips") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    items(uiState.categories, key = { it.id }) { cat ->
                        val selected = uiState.selectedCategoryId == cat.id
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(cat.id) },
                            label = {
                                Text(
                                    text = cat.title,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = DeepPlum.copy(alpha = 0.7f),
                                labelColor = TextSecondary,
                                selectedContainerColor = AmethystPrimary,
                                selectedLabelColor = Color(0xFF140424)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = SubtleBorder,
                                selectedBorderColor = OrchidSecondary
                            )
                        )
                    }
                }
            }

            // Inline network error banner (when cached/curated items are still visible)
            if (uiState.networkError != null && uiState.wallpapers.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "error_banner") {
                    AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0x33FB7185),
                            border = BorderStroke(0.8.dp, ErrorRose.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WifiOff,
                                        contentDescription = null,
                                        tint = ErrorRose,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = uiState.networkError,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                TextButton(onClick = onRetry) {
                                    Text("Retry", color = OrchidSecondary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Section Title
            item(span = { GridItemSpan(maxLineSpan) }, key = "section_label") {
                val activeTitle = uiState.categories
                    .firstOrNull { it.id == uiState.selectedCategoryId }
                    ?.title ?: "All"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (activeTitle == "All") "Fresh Wallpapers" else "$activeTitle Wallpapers",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "${uiState.wallpapers.size} items",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
            }

            // Main content states
            when {
                uiState.isLoading -> {
                    items(6, key = { "skeleton_$it" }) {
                        ShimmerBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp),
                            cornerRadius = 20
                        )
                    }
                }

                uiState.wallpapers.isEmpty() && uiState.networkError != null -> {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "full_error") {
                        StateMessageCard(
                            icon = Icons.Rounded.CloudOff,
                            title = "Connection Issue",
                            message = uiState.networkError,
                            actionLabel = "Try Again",
                            onAction = onRetry,
                            isError = true,
                            modifier = Modifier.padding(top = 18.dp)
                        )
                    }
                }

                uiState.wallpapers.isEmpty() -> {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "empty") {
                        StateMessageCard(
                            icon = Icons.Rounded.AutoAwesome,
                            title = "No Wallpapers Yet",
                            message = "Try switching categories or pull down to refresh the feed.",
                            actionLabel = "Reload",
                            onAction = onRetry,
                            modifier = Modifier.padding(top = 18.dp)
                        )
                    }
                }

                else -> {
                    items(
                        items = uiState.wallpapers,
                        key = { it.id }
                    ) { wall ->
                        WallpaperCard(
                            wallpaper = wall,
                            isFavorite = wall.id in uiState.favoriteIds,
                            highContrastBorder = uiState.settings.highContrastCards,
                            onClick = { onWallpaperClick(wall) },
                            onToggleFavorite = { onToggleFavorite(wall) }
                        )
                    }

                    if (uiState.isLoadingMore) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "loading_more") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = OrchidSecondary,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedSpotlightCard(
    wallpaper: Wallpaper,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val imageModel = remember(wallpaper.id, wallpaper.previewUrl, wallpaper.drawableResName) {
        if (wallpaper.source == WallpaperSource.CURATED && wallpaper.drawableResName != null) {
            val resId = context.resources.getIdentifier(
                wallpaper.drawableResName,
                "drawable",
                context.packageName
            )
            if (resId != 0) resId else wallpaper.previewUrl
        } else {
            wallpaper.previewUrl
        }
    }

    Surface(
        modifier = Modifier
            .width(248.dp)
            .height(148.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = DeepPlum,
        border = BorderStroke(0.9.dp, GlassBorder),
        shadowElevation = 10.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(imageModel)
                    .crossfade(280)
                    .build(),
                contentDescription = wallpaper.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { ShimmerBox(modifier = Modifier.fillMaxSize()) }
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CardScrimBrush)
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AmethystPrimary.copy(alpha = 0.85f)
                ) {
                    Text(
                        text = wallpaper.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF140424),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = wallpaper.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
