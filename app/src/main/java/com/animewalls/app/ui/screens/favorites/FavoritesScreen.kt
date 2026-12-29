package com.animewalls.app.ui.screens.favorites

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.animewalls.app.domain.model.GridColumnsMode
import com.animewalls.app.domain.model.Wallpaper
import com.animewalls.app.ui.components.ShimmerBox
import com.animewalls.app.ui.components.StateMessageCard
import com.animewalls.app.ui.components.WallpaperCard
import com.animewalls.app.ui.theme.DeepPlum
import com.animewalls.app.ui.theme.ErrorRose
import com.animewalls.app.ui.theme.OrchidSecondary
import com.animewalls.app.ui.theme.SubtleBorder
import com.animewalls.app.ui.theme.TextPrimary
import com.animewalls.app.ui.theme.TextSecondary

@Composable
fun FavoritesScreen(
    uiState: FavoritesUiState,
    defaultColumns: Int,
    bottomContentPadding: Dp,
    onWallpaperClick: (Wallpaper) -> Unit,
    onRemoveFavorite: (Wallpaper) -> Unit,
    onRequestClearAll: () -> Unit,
    onDismissClearAll: () -> Unit,
    onConfirmClearAll: () -> Unit,
    onExploreHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val columnCount = when (uiState.settings.gridColumnsMode) {
        GridColumnsMode.AUTO -> defaultColumns
        GridColumnsMode.TWO -> 2
        GridColumnsMode.THREE -> 3
    }

    if (uiState.showClearDialog) {
        AlertDialog(
            onDismissRequest = onDismissClearAll,
            containerColor = DeepPlum,
            title = { Text("Clear all favorites?", color = TextPrimary) },
            text = {
                Text(
                    "This removes all ${uiState.favorites.size} saved wallpapers from your Favorites list. Downloaded files in Pictures/AnimeWalls will stay untouched.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmClearAll) {
                    Text("Clear All", color = ErrorRose)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissClearAll) {
                    Text("Cancel", color = OrchidSecondary)
                }
            }
        )
    }

    LazyVerticalGrid(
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
        item(span = { GridItemSpan(maxLineSpan) }, key = "fav_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Favorites",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (uiState.favorites.isEmpty()) {
                            "Your personal dark gallery"
                        } else {
                            "${uiState.favorites.size} saved artwork${if (uiState.favorites.size == 1) "" else "s"}"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                if (uiState.favorites.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DeepPlum.copy(alpha = 0.85f),
                        border = BorderStroke(0.8.dp, SubtleBorder)
                    ) {
                        IconButton(onClick = onRequestClearAll) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = "Clear all favorites",
                                tint = ErrorRose
                            )
                        }
                    }
                }
            }
        }

        when {
            uiState.isLoading -> {
                items(4, key = { "fav_skel_$it" }) {
                    ShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                        cornerRadius = 20
                    )
                }
            }

            uiState.favorites.isEmpty() -> {
                item(span = { GridItemSpan(maxLineSpan) }, key = "fav_empty") {
                    StateMessageCard(
                        icon = Icons.Rounded.FavoriteBorder,
                        title = "No Favorites Yet",
                        message = "Tap the heart icon on any wallpaper to keep it saved right here — even offline.",
                        actionLabel = "Browse Home",
                        onAction = onExploreHome,
                        modifier = Modifier.padding(top = 18.dp)
                    )
                }
            }

            else -> {
                items(uiState.favorites, key = { it.id }) { wall ->
                    WallpaperCard(
                        wallpaper = wall,
                        isFavorite = true,
                        highContrastBorder = uiState.settings.highContrastCards,
                        onClick = { onWallpaperClick(wall) },
                        onToggleFavorite = { onRemoveFavorite(wall) }
                    )
                }
            }
        }
    }
}
