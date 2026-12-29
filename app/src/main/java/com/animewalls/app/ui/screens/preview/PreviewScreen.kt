package com.animewalls.app.ui.screens.preview

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.animewalls.app.domain.model.ImageQuality
import com.animewalls.app.domain.model.WallpaperSource
import com.animewalls.app.ui.components.StateMessageCard
import com.animewalls.app.ui.theme.AmethystPrimary
import com.animewalls.app.ui.theme.DeepPlum
import com.animewalls.app.ui.theme.GlassBorder
import com.animewalls.app.ui.theme.HeartCrimson
import com.animewalls.app.ui.theme.ObsidianVoid
import com.animewalls.app.ui.theme.OrchidSecondary
import com.animewalls.app.ui.theme.SubtleBorder
import com.animewalls.app.ui.theme.TextPrimary
import com.animewalls.app.ui.theme.TextSecondary
import com.animewalls.app.util.WallpaperTarget
import kotlinx.coroutines.flow.SharedFlow

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PreviewScreen(
    uiState: PreviewUiState,
    messages: SharedFlow<String>,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDownload: () -> Unit,
    onOpenSetSheet: () -> Unit,
    onDismissSetSheet: () -> Unit,
    onApplyTarget: (WallpaperTarget) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showChrome by remember { mutableStateOf(true) }

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        val newScale = (scale * zoomChange).coerceIn(1f, 3.5f)
        scale = newScale
        offset = if (newScale > 1f) {
            offset + panChange
        } else {
            Offset.Zero
        }
    }

    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onDownload()
        }
    }

    fun requestDownload() {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                onDownload()
            } else {
                storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        } else {
            onDownload()
        }
    }

    LaunchedEffect(Unit) {
        messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ObsidianVoid,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DeepPlum,
                    border = BorderStroke(0.9.dp, GlassBorder),
                    shadowElevation = 10.dp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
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
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid)
        ) {
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = OrchidSecondary)
                    }
                }

                uiState.wallpaper == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        StateMessageCard(
                            icon = Icons.Rounded.BrokenImage,
                            title = "Wallpaper Unavailable",
                            message = uiState.error ?: "Unable to load this wallpaper.",
                            actionLabel = "Go Back",
                            onAction = onBack,
                            isError = true
                        )
                    }
                }

                else -> {
                    val wall = uiState.wallpaper
                    val imageModel = remember(wall.id, uiState.effectiveQuality) {
                        if (wall.source == WallpaperSource.CURATED && wall.drawableResName != null) {
                            val resId = context.resources.getIdentifier(
                                wall.drawableResName,
                                "drawable",
                                context.packageName
                            )
                            if (resId != 0) resId else wall.fullUrl
                        } else {
                            if (uiState.effectiveQuality == ImageQuality.ORIGINAL) {
                                wall.fullUrl
                            } else {
                                wall.previewUrl
                            }
                        }
                    }

                    // Interactive zoomable full-screen image
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(imageModel)
                            .crossfade(300)
                            .build(),
                        contentDescription = wall.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y
                            )
                            .transformable(state = transformState)
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onTap = { showChrome = !showChrome },
                                    onDoubleTap = {
                                        if (scale > 1.1f) {
                                            scale = 1f
                                            offset = Offset.Zero
                                        } else {
                                            scale = 2f
                                        }
                                    }
                                )
                            },
                        loading = {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = OrchidSecondary)
                            }
                        },
                        error = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(DeepPlum),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Rounded.BrokenImage,
                                        contentDescription = null,
                                        tint = OrchidSecondary,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Could not load high-res image",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    )

                    // Top bar overlay
                    AnimatedVisibility(
                        visible = showChrome,
                        enter = fadeIn() + slideInVertically { -it / 2 },
                        exit = fadeOut() + slideOutVertically { -it / 2 },
                        modifier = Modifier.align(Alignment.TopCenter)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xB806040D), Color.Transparent)
                                    )
                                )
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0x99120A24),
                                border = BorderStroke(0.8.dp, GlassBorder)
                            ) {
                                IconButton(onClick = onBack, modifier = Modifier.size(42.dp)) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back",
                                        tint = TextPrimary
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0x99120A24),
                                border = BorderStroke(0.8.dp, GlassBorder)
                            ) {
                                Text(
                                    text = "${wall.resolutionLabel}  •  ${uiState.effectiveQuality.label}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = Color(0x99120A24),
                                border = BorderStroke(0.8.dp, GlassBorder)
                            ) {
                                IconButton(
                                    onClick = {
                                        val shareText = buildString {
                                            append("Check out \"${wall.title}\" on AnimeWalls")
                                            if (!wall.sourcePageUrl.isNullOrBlank()) {
                                                append("\n")
                                                append(wall.sourcePageUrl)
                                            }
                                        }
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Share wallpaper"))
                                    },
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = "Share",
                                        tint = TextPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Bottom info + actions glass card
                    AnimatedVisibility(
                        visible = showChrome,
                        enter = fadeIn() + slideInVertically { it / 2 },
                        exit = fadeOut() + slideOutVertically { it / 2 },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 560.dp),
                            shape = RoundedCornerShape(26.dp),
                            color = Color(0xDC110A21),
                            border = BorderStroke(0.9.dp, GlassBorder),
                            shadowElevation = 20.dp
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = wall.title,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = "${wall.category}  •  by ${wall.author}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = OrchidSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Surface(
                                        shape = CircleShape,
                                        color = if (uiState.isFavorite) HeartCrimson.copy(alpha = 0.2f) else Color(0x33FFFFFF),
                                        border = BorderStroke(
                                            0.8.dp,
                                            if (uiState.isFavorite) HeartCrimson.copy(alpha = 0.6f) else SubtleBorder
                                        )
                                    ) {
                                        IconButton(
                                            onClick = onToggleFavorite,
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (uiState.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                contentDescription = if (uiState.isFavorite) "Remove favorite" else "Add favorite",
                                                tint = if (uiState.isFavorite) HeartCrimson else TextPrimary
                                            )
                                        }
                                    }
                                }

                                if (wall.tags.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        wall.tags.take(5).forEach { tag ->
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = Color(0xFF21153E)
                                            ) {
                                                Text(
                                                    text = "#$tag",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable(
                                                enabled = !uiState.isDownloading,
                                                onClick = { requestDownload() }
                                            ),
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color(0xFF251748),
                                        border = BorderStroke(0.8.dp, GlassBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (uiState.isDownloading) {
                                                CircularProgressIndicator(
                                                    color = OrchidSecondary,
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.Download,
                                                    contentDescription = null,
                                                    tint = OrchidSecondary,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (uiState.isDownloading) "Saving..." else "Download",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = TextPrimary
                                            )
                                        }
                                    }

                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable(
                                                enabled = !uiState.isApplying,
                                                onClick = onOpenSetSheet
                                            ),
                                        shape = RoundedCornerShape(16.dp),
                                        color = AmethystPrimary
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (uiState.isApplying) {
                                                CircularProgressIndicator(
                                                    color = Color(0xFF140424),
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.Wallpaper,
                                                    contentDescription = null,
                                                    tint = Color(0xFF140424),
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (uiState.isApplying) "Applying..." else "Set Wallpaper",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF140424)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (uiState.showSetSheet) {
                        ModalBottomSheet(
                            onDismissRequest = onDismissSetSheet,
                            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                            containerColor = DeepPlum,
                            contentColor = TextPrimary
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                                    .padding(bottom = 28.dp)
                            ) {
                                Text(
                                    text = "Apply Wallpaper",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Choose where to apply \"${wall.title}\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                ApplyTargetRow(
                                    icon = Icons.Rounded.Smartphone,
                                    title = "Home Screen",
                                    subtitle = "Set behind your app icons",
                                    onClick = { onApplyTarget(WallpaperTarget.HOME) }
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                ApplyTargetRow(
                                    icon = Icons.Rounded.Lock,
                                    title = "Lock Screen",
                                    subtitle = "Display when your device wakes",
                                    onClick = { onApplyTarget(WallpaperTarget.LOCK) }
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                ApplyTargetRow(
                                    icon = Icons.Rounded.PhoneAndroid,
                                    title = "Home & Lock Screen",
                                    subtitle = "Apply seamlessly everywhere",
                                    onClick = { onApplyTarget(WallpaperTarget.BOTH) }
                                )
                            }
                        }
                    }
                }
            }

            // Suppress unused padding warning
            Spacer(modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()).size(0.dp))
        }
    }
}

@Composable
private fun ApplyTargetRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF1F143B),
        border = BorderStroke(0.8.dp, SubtleBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(AmethystPrimary.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = OrchidSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
    }
}
