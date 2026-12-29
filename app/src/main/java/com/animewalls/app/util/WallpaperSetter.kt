package com.animewalls.app.util

import android.app.WallpaperManager
import android.content.Context
import com.animewalls.app.domain.model.ImageQuality
import com.animewalls.app.domain.model.Wallpaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class WallpaperTarget(val label: String, val flag: Int) {
    HOME("Home Screen", WallpaperManager.FLAG_SYSTEM),
    LOCK("Lock Screen", WallpaperManager.FLAG_LOCK),
    BOTH("Home & Lock Screen", WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK)
}

class WallpaperSetter(
    private val context: Context,
    private val downloader: WallpaperDownloader
) {
    suspend fun applyWallpaper(
        wallpaper: Wallpaper,
        target: WallpaperTarget,
        quality: ImageQuality
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = downloader.loadBitmapForSetting(wallpaper, quality)
                ?: error("Could not load image to apply as wallpaper.")
            val manager = WallpaperManager.getInstance(context)
            try {
                manager.setBitmap(bitmap, null, true, target.flag)
            } finally {
                bitmap.recycle()
            }
            "Applied to ${target.label}"
        }
    }
}
