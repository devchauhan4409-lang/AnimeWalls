package com.animewalls.app.ui.screens.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.animewalls.app.domain.model.GridColumnsMode
import com.animewalls.app.domain.model.Wallpaper
import com.animewalls.app.ui.components.ShimmerBox
import com.animewalls.app.ui.components.StateMessageCard
import com.animewalls.app.ui.components.WallpaperCard
import com.animewalls.app.ui.theme.AmethystPrimary
import com.animewalls.app.ui.theme.DeepPlum
import com.animewalls.app.ui.theme.GlassBorder
import com.animewalls.app.ui.theme.OrchidSecondary
import com.animewalls.app.ui.theme.SubtleBorder
import com.animewalls.app.ui.theme.TextPrimary
import com.animewalls.app.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    uiState: SearchUiState,
    trendingTags: List<String>,
    defaultColumns: Int,
    bottomContentPadding: Dp,
    onQueryChange: (String) -> Unit,
    onSubmitQuery: (String?) -> Unit,
    onSelectCategory: (String) -> Unit,
    onClear: () -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onWallpaperClick: (Wallpaper) -> Unit,
    onToggleFavorite: (Wallpaper) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val gridState = rememberLazyGridState()

    val columnCount = when (uiState.settings.gridColumnsMode) {
        GridColumnsMode.AUTO -> defaultColumns
        GridColumnsMode.TWO -> 2
        GridColumnsMode.THREE -> 3
    }

    val shouldLoadMore by remember(uiState.results.size, uiState.hasMore, uiState.isLoadingMore) {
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
            top = 14.dp,
            bottom = bottomContentPadding + 16.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        item(span = { GridItemSpan(maxLineSpan) }, key = "search_header") {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Search",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Find wallpapers by title, tag, or anime category",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = uiState.query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = "Try \"sakura\", \"cyberpunk\", \"eclipse\"...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = OrchidSecondary
                        )
                    },
                    trailingIcon = {
                        if (uiState.query.isNotEmpty() || uiState.selectedCategoryId != "all") {
                            IconButton(onClick = {
                                onClear()
                                focusManager.clearFocus()
                            }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = TextSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            onSubmitQuery(null)
                            focusManager.clearFocus()
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DeepPlum.copy(alpha = 0.92f),
                        unfocusedContainerColor = DeepPlum.copy(alpha = 0.72f),
                        focusedBorderColor = AmethystPrimary,
                        unfocusedBorderColor = SubtleBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = OrchidSecondary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uiState.categories, key = { "srch_cat_${it.id}" }) { cat ->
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
                                containerColor = DeepPlum.copy(alpha = 0.65f),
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
        }

        when {
            !uiState.hasSearched -> {
                item(span = { GridItemSpan(maxLineSpan) }, key = "trending_section") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = DeepPlum.copy(alpha = 0.72f),
                        border = BorderStroke(0.8.dp, SubtleBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                                    contentDescription = null,
                                    tint = OrchidSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Popular Searches",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                trendingTags.forEach { tag ->
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFF211540),
                                        border = BorderStroke(0.8.dp, GlassBorder),
                                        modifier = Modifier.clickable {
                                            onSubmitQuery(tag)
                                            focusManager.clearFocus()
                                        }
                                    ) {
                                        Text(
                                            text = "# $tag",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = OrchidSecondary,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            uiState.isLoading -> {
                items(6, key = { "srch_skel_$it" }) {
                    ShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp),
                        cornerRadius = 20
                    )
                }
            }

            uiState.results.isEmpty() && uiState.networkError != null -> {
                item(span = { GridItemSpan(maxLineSpan) }, key = "srch_err") {
                    StateMessageCard(
                        icon = Icons.Rounded.CloudOff,
                        title = "Search Unavailable",
                        message = uiState.networkError,
                        actionLabel = "Retry Search",
                        onAction = onRetry,
                        isError = true
                    )
                }
            }

            uiState.results.isEmpty() -> {
                item(span = { GridItemSpan(maxLineSpan) }, key = "srch_empty") {
                    StateMessageCard(
                        icon = Icons.Rounded.SearchOff,
                        title = "No Matches Found",
                        message = "Try a simpler keyword like \"night\", \"sky\", \"sakura\", or switch category.",
                        actionLabel = "Clear Filters",
                        onAction = onClear
                    )
                }
            }

            else -> {
                item(span = { GridItemSpan(maxLineSpan) }, key = "srch_count") {
                    Text(
                        text = "${uiState.results.size} results" +
                            if (uiState.networkError != null) " (showing offline matches)" else "",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
                items(uiState.results, key = { it.id }) { wall ->
                    WallpaperCard(
                        wallpaper = wall,
                        isFavorite = wall.id in uiState.favoriteIds,
                        highContrastBorder = uiState.settings.highContrastCards,
                        onClick = { onWallpaperClick(wall) },
                        onToggleFavorite = { onToggleFavorite(wall) }
                    )
                }
                if (uiState.isLoadingMore) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "srch_more") {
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
