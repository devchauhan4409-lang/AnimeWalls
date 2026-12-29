package com.animewalls.app.ui.screens.settings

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.animewalls.app.BuildConfig
import com.animewalls.app.domain.model.DataSourceMode
import com.animewalls.app.domain.model.GridColumnsMode
import com.animewalls.app.domain.model.ImageQuality
import com.animewalls.app.ui.theme.AmethystPrimary
import com.animewalls.app.ui.theme.DeepPlum
import com.animewalls.app.ui.theme.ErrorRose
import com.animewalls.app.ui.theme.GlassBorder
import com.animewalls.app.ui.theme.OrchidSecondary
import com.animewalls.app.ui.theme.SubtleBorder
import com.animewalls.app.ui.theme.TextPrimary
import com.animewalls.app.ui.theme.TextSecondary
import kotlinx.coroutines.flow.SharedFlow
import java.util.Locale

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    messages: SharedFlow<String>,
    bottomContentPadding: Dp,
    onSelectDataSource: (DataSourceMode) -> Unit,
    onSelectQuality: (ImageQuality) -> Unit,
    onSelectGridColumns: (GridColumnsMode) -> Unit,
    onToggleHighContrast: (Boolean) -> Unit,
    onToggleWifiOnly: (Boolean) -> Unit,
    onClearCache: () -> Unit,
    onRequestResetFavorites: () -> Unit,
    onDismissResetFavorites: () -> Unit,
    onConfirmResetFavorites: () -> Unit,
    onRefreshCacheSize: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        onRefreshCacheSize()
        messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (uiState.showResetFavoritesDialog) {
        AlertDialog(
            onDismissRequest = onDismissResetFavorites,
            containerColor = DeepPlum,
            title = { Text("Reset favorites?", color = TextPrimary) },
            text = {
                Text(
                    "Remove all ${uiState.favoritesCount} saved wallpapers from your Favorites database?",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmResetFavorites) {
                    Text("Reset", color = ErrorRose)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissResetFavorites) {
                    Text("Cancel", color = OrchidSecondary)
                }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 14.dp,
                bottom = bottomContentPadding + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(key = "settings_header") {
                Column(modifier = Modifier.padding(bottom = 4.dp)) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Customize sources, quality, layout, and storage",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            // Stats Strip
            item(key = "stats_strip") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        label = "Saved",
                        value = uiState.favoritesCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Downloads",
                        value = uiState.settings.downloadCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Cache",
                        value = formatBytes(uiState.cacheSizeBytes),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Data Source
            item(key = "source_card") {
                SettingsGroupCard(title = "Content Source", icon = Icons.Rounded.CloudQueue) {
                    DataSourceMode.entries.forEachIndexed { idx, mode ->
                        if (idx > 0) SettingsDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectDataSource(mode) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = uiState.settings.dataSourceMode == mode,
                                onClick = { onSelectDataSource(mode) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = OrchidSecondary,
                                    unselectedColor = TextSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mode.label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(mode.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                        }
                    }
                }
            }

            // Quality & Network
            item(key = "quality_card") {
                SettingsGroupCard(title = "Image Quality & Network", icon = Icons.Rounded.HighQuality) {
                    ImageQuality.entries.forEachIndexed { idx, quality ->
                        if (idx > 0) SettingsDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectQuality(quality) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = uiState.settings.imageQuality == quality,
                                onClick = { onSelectQuality(quality) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = OrchidSecondary,
                                    unselectedColor = TextSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(quality.label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(quality.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                        }
                    }
                    SettingsDivider()
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Wifi,
                        title = "Wi-Fi Only Full Resolution",
                        subtitle = "Use balanced samples on metered mobile data",
                        checked = uiState.settings.wifiOnlyFullRes,
                        onCheckedChange = onToggleWifiOnly
                    )
                }
            }

            // Layout & Display
            item(key = "layout_card") {
                SettingsGroupCard(title = "Display & Grid", icon = Icons.Rounded.GridView) {
                    Text(
                        text = "Wallpaper Grid Columns",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GridColumnsMode.entries.forEach { mode ->
                            val selected = uiState.settings.gridColumnsMode == mode
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectGridColumns(mode) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) AmethystPrimary else Color(0xFF1F143B),
                                border = BorderStroke(
                                    0.8.dp,
                                    if (selected) OrchidSecondary else SubtleBorder
                                )
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 11.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color(0xFF140424) else TextPrimary
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingsDivider()
                    SettingsSwitchRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "Luminous Card Borders",
                        subtitle = "Enhance purple outlines around wallpaper cards",
                        checked = uiState.settings.highContrastCards,
                        onCheckedChange = onToggleHighContrast
                    )
                }
            }

            // Storage & Maintenance
            item(key = "storage_card") {
                SettingsGroupCard(title = "Storage & Data", icon = Icons.Rounded.FolderOpen) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DownloadDone,
                            contentDescription = null,
                            tint = OrchidSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Download Folder", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Pictures/AnimeWalls (Scoped Storage)", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.CleaningServices,
                        title = if (uiState.isClearingCache) "Clearing cache..." else "Clear Image Cache",
                        subtitle = "Currently using ${formatBytes(uiState.cacheSizeBytes)}",
                        accent = OrchidSecondary,
                        enabled = !uiState.isClearingCache,
                        onClick = onClearCache
                    )
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.DeleteOutline,
                        title = "Reset Favorites",
                        subtitle = if (uiState.favoritesCount == 0) {
                            "No saved favorites to remove"
                        } else {
                            "Remove all ${uiState.favoritesCount} saved wallpapers"
                        },
                        accent = if (uiState.favoritesCount > 0) ErrorRose else TextSecondary,
                        enabled = uiState.favoritesCount > 0,
                        onClick = onRequestResetFavorites
                    )
                }
            }

            // About & Attribution
            item(key = "about_card") {
                SettingsGroupCard(title = "About & Attribution", icon = Icons.Rounded.Info) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        Text(
                            text = "AnimeWalls v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Built with Kotlin, Jetpack Compose, Material 3, Room, DataStore, Retrofit, and Coil in MVVM architecture.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Image Sources: Bundled original artwork created for AnimeWalls Studio plus live strictly general-rated (SFW) community artwork from Safebooru (safebooru.org). All rights belong to their respective creators.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = bottomContentPadding + 10.dp)
        ) { data ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DeepPlum,
                border = BorderStroke(0.9.dp, GlassBorder),
                shadowElevation = 10.dp,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(
                    text = data.visuals.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = DeepPlum.copy(alpha = 0.85f),
        border = BorderStroke(0.8.dp, SubtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = OrchidSecondary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = DeepPlum.copy(alpha = 0.82f),
        border = BorderStroke(0.8.dp, SubtleBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(AmethystPrimary.copy(alpha = 0.18f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = OrchidSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = OrchidSecondary
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = OrchidSecondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF140424),
                checkedTrackColor = AmethystPrimary,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = Color(0xFF21153F),
                uncheckedBorderColor = SubtleBorder
            )
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) accent else TextSecondary.copy(alpha = 0.5f),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) TextPrimary else TextSecondary.copy(alpha = 0.6f)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        color = SubtleBorder.copy(alpha = 0.7f),
        thickness = 0.7.dp
    )
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 KB"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.US, "%.0f KB", kb)
    val mb = kb / 1024.0
    return String.format(Locale.US, "%.1f MB", mb)
}
