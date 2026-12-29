package com.animewalls.app.ui.screens.categories

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.animewalls.app.domain.model.GridColumnsMode
import com.animewalls.app.domain.model.Wallpaper
import com.animewalls.app.domain.model.WallpaperCategory
import com.animewalls.app.ui.components.ShimmerBox
import com.animewalls.app.ui.components.StateMessageCard
import com.animewalls.app.ui.components.WallpaperCard
import com.animewalls.app.ui.theme.DeepPlum
import com.animewalls.app.ui.theme.OrchidSecondary
import com.animewalls.app.ui.theme.SubtleBorder
import com.animewalls.app.ui.theme.TextPrimary
import com.animewalls.app.ui.theme.TextSecondary

@Composable
fun CategoriesScreen(
    uiState: CategoriesUiState,
    defaultColumns: Int,
    bottomContentPadding: Dp,
    onOpenCategory: (WallpaperCategory) -> Unit,
    onCloseCategory: () -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onWallpaperClick: (Wallpaper) -> Unit,
    onToggleFavorite: (Wallpaper) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = uiState.selectedCategory != null) {
        onCloseCategory()
    }

    val columnCount = when (uiState.settings.gridColumnsMode) {
        GridColumnsMode.AUTO -> defaultColumns
        GridColumnsMode.TWO -> 2
        GridColumnsMode.THREE -> 3
    }

    AnimatedContent(
        targetState = uiState.selectedCategory,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "categories_transition",
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) { activeCategory ->
        if (activeCategory == null) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(maxOf(2, if (defaultColumns >= 4) 3 else 2)),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = bottomContentPadding + 16.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "cat_header") {
                    Column(modifier = Modifier.padding(bottom = 8.dp)) {
                        Text(
                            text = "Explore Categories",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Dive into curated anime themes and live collections",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                items(uiState.categories, key = { it.id }) { category ->
                    CategoryBannerCard(
                        category = category,
                        onClick = { onOpenCategory(category) }
                    )
                }
            }
        } else {
            val gridState = rememberLazyGridState()
            val shouldLoadMore by remember(uiState.wallpapers.size, uiState.hasMore, uiState.isLoadingMore) {
                derivedStateOf {
                    val info = gridState.layoutInfo
                    info.totalItemsCount > 0 &&
                        (info.visibleItemsInfo.lastOrNull()?.index ?: 0) >= info.totalItemsCount - 6
                }
            }
            LaunchedEffect(shouldLoadMore, uiState.hasMore, uiState.isLoadingMore) {
                if (shouldLoadMore && uiState.hasMore && !uiState.isLoadingMore && !uiState.isLoading) {
                    onLoadMore()
                }
            }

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
                item(span = { GridItemSpan(maxLineSpan) }, key = "active_cat_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = DeepPlum.copy(alpha = 0.9f),
                            border = BorderStroke(0.8.dp, SubtleBorder)
                        ) {
                            IconButton(
                                onClick = onCloseCategory,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back to categories",
                                    tint = TextPrimary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeCategory.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = activeCategory.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                when {
                    uiState.isLoading -> {
                        items(6, key = { "cat_skel_$it" }) {
                            ShimmerBox(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(250.dp),
                                cornerRadius = 20
                            )
                        }
                    }

                    uiState.wallpapers.isEmpty() && uiState.networkError != null -> {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "cat_error") {
                            StateMessageCard(
                                icon = Icons.Rounded.CloudOff,
                                title = "Unable to Load ${activeCategory.title}",
                                message = uiState.networkError,
                                actionLabel = "Retry",
                                onAction = onRetry,
                                isError = true
                            )
                        }
                    }

                    uiState.wallpapers.isEmpty() -> {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "cat_empty") {
                            StateMessageCard(
                                icon = Icons.Rounded.GridView,
                                title = "No Results",
                                message = "No wallpapers available in this category right now.",
                                actionLabel = "Reload",
                                onAction = onRetry
                            )
                        }
                    }

                    else -> {
                        items(uiState.wallpapers, key = { it.id }) { wall ->
                            WallpaperCard(
                                wallpaper = wall,
                                isFavorite = wall.id in uiState.favoriteIds,
                                highContrastBorder = uiState.settings.highContrastCards,
                                onClick = { onWallpaperClick(wall) },
                                onToggleFavorite = { onToggleFavorite(wall) }
                            )
                        }
                        if (uiState.isLoadingMore) {
                            item(span = { GridItemSpan(maxLineSpan) }, key = "cat_loading_more") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp),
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
}

@Composable
private fun CategoryBannerCard(
    category: WallpaperCategory,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val resId = remember(category.previewDrawableName) {
        context.resources.getIdentifier(
            category.previewDrawableName,
            "drawable",
            context.packageName
        )
    }
    val accent = Color(category.accentColorHex)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.92f)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = DeepPlum,
        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.35f)),
        shadowElevation = 8.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(if (resId != 0) resId else null)
                    .crossfade(250)
                    .build(),
                contentDescription = category.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x28090512),
                                Color(0x880B0616),
                                Color(0xEB07040F)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 24.dp, height = 4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(accent)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = category.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
