package com.animewalls.app.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.animewalls.app.domain.model.ImageQuality
import com.animewalls.app.domain.model.Wallpaper
import com.animewalls.app.domain.model.WallpaperSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.Locale

sealed interface DownloadResult {
    data class Success(val displayPath: String, val uri: Uri?) : DownloadResult
    data class Error(val message: String) : DownloadResult
}

class WallpaperDownloader(
    private val context: Context,
    private val okHttpClient: OkHttpClient
) {

    suspend fun download(
        wallpaper: Wallpaper,
        quality: ImageQuality
    ): DownloadResult = withContext(Dispatchers.IO) {
        try {
            val safeName = wallpaper.title
                .lowercase(Locale.ROOT)
                .replace(Regex("[^a-z0-9]+"), "_")
                .trim('_')
                .ifBlank { "wallpaper" }
                .take(40)

            val urlToFetch = when (quality) {
                ImageQuality.ORIGINAL -> wallpaper.fullUrl
                ImageQuality.OPTIMIZED -> wallpaper.previewUrl
            }

            val extension = when {
                wallpaper.source == WallpaperSource.CURATED -> "jpg"
                urlToFetch.lowercase(Locale.ROOT).endsWith(".png") -> "png"
                urlToFetch.lowercase(Locale.ROOT).endsWith(".webp") -> "webp"
                else -> "jpg"
            }

            val mimeType = when (extension) {
                "png" -> "image/png"
                "webp" -> "image/webp"
                else -> "image/jpeg"
            }

            val fileName = "AnimeWalls_${safeName}_${wallpaper.id}.$extension"

            if (wallpaper.source == WallpaperSource.CURATED && wallpaper.drawableResName != null) {
                val resId = context.resources.getIdentifier(
                    wallpaper.drawableResName,
                    "drawable",
                    context.packageName
                )
                if (resId == 0) {
                    return@withContext DownloadResult.Error("Bundled artwork resource not found.")
                }
                context.resources.openRawResource(resId).use { input ->
                    saveStreamToGallery(input, fileName, mimeType)
                }
            } else {
                val request = Request.Builder()
                    .url(urlToFetch)
                    .header("User-Agent", "AnimeWalls-Android/1.0")
                    .build()
                okHttpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext DownloadResult.Error("Download failed (HTTP ${response.code}).")
                    }
                    val body = response.body
                        ?: return@withContext DownloadResult.Error("Empty response from image server.")
                    body.byteStream().use { input ->
                        saveStreamToGallery(input, fileName, mimeType)
                    }
                }
            }
        } catch (t: Throwable) {
            DownloadResult.Error(t.localizedMessage ?: "Failed to save wallpaper.")
        }
    }

    suspend fun loadBitmapForSetting(
        wallpaper: Wallpaper,
        quality: ImageQuality
    ): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            if (wallpaper.source == WallpaperSource.CURATED && wallpaper.drawableResName != null) {
                val resId = context.resources.getIdentifier(
                    wallpaper.drawableResName,
                    "drawable",
                    context.packageName
                )
                if (resId == 0) return@runCatching null
                BitmapFactory.decodeResource(context.resources, resId)
            } else {
                val urlToFetch = if (quality == ImageQuality.ORIGINAL) wallpaper.fullUrl else wallpaper.previewUrl
                val request = Request.Builder()
                    .url(urlToFetch)
                    .header("User-Agent", "AnimeWalls-Android/1.0")
                    .build()
                okHttpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use null
                    val bytes = response.body?.bytes() ?: return@use null
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                }
            }
        }.getOrNull()
    }

    private fun saveStreamToGallery(
        input: InputStream,
        fileName: String,
        mimeType: String
    ): DownloadResult {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, mimeType)
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/AnimeWalls")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return DownloadResult.Error("Could not create MediaStore entry.")

            try {
                resolver.openOutputStream(uri)?.use { out ->
                    input.copyTo(out)
                } ?: return DownloadResult.Error("Could not open output stream.")

                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                DownloadResult.Success("Pictures/AnimeWalls/$fileName", uri)
            } catch (t: Throwable) {
                resolver.delete(uri, null, null)
                DownloadResult.Error(t.localizedMessage ?: "Failed writing image file.")
            }
        } else {
            @Suppress("DEPRECATION")
            val dir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                "AnimeWalls"
            )
            if (!dir.exists() && !dir.mkdirs()) {
                return DownloadResult.Error("Unable to create Pictures/AnimeWalls folder.")
            }
            val target = File(dir, fileName)
            FileOutputStream(target).use { out ->
                input.copyTo(out)
            }
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, mimeType)
                @Suppress("DEPRECATION")
                put(MediaStore.Images.Media.DATA, target.absolutePath)
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            DownloadResult.Success("Pictures/AnimeWalls/$fileName", uri)
        }
    }
}
