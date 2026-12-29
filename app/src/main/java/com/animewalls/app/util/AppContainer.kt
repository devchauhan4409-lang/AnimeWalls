package com.animewalls.app.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.animewalls.app.data.local.AnimeWallsDatabase
import com.animewalls.app.data.local.SettingsDataStore
import com.animewalls.app.data.remote.SafebooruApi
import com.animewalls.app.data.repository.DefaultWallpaperRepository
import com.animewalls.app.data.repository.WallpaperRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.io.File
import java.util.concurrent.TimeUnit

class AppContainer(private val context: Context) {

    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", "AnimeWalls-Android/1.0")
                    .build()
                chain.proceed(req)
            }
            .build()
    }

    val imageLoader: ImageLoader by lazy {
        ImageLoader.Builder(context)
            .okHttpClient(okHttpClient)
            .memoryCache {
                MemoryCache.Builder(context)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(File(context.cacheDir, "wallpaper_cache"))
                    .maxSizeBytes(128L * 1024L * 1024L)
                    .build()
            }
            .crossfade(true)
            .respectCacheHeaders(false)
            .build()
    }

    private val database: AnimeWallsDatabase by lazy {
        AnimeWallsDatabase.getInstance(context)
    }

    private val settingsDataStore: SettingsDataStore by lazy {
        SettingsDataStore(context)
    }

    private val safebooruApi: SafebooruApi by lazy {
        Retrofit.Builder()
            .baseUrl(SafebooruApi.BASE_URL)
            .client(okHttpClient)
            .build()
            .create(SafebooruApi::class.java)
    }

    val wallpaperRepository: WallpaperRepository by lazy {
        DefaultWallpaperRepository(
            packageName = context.packageName,
            api = safebooruApi,
            favoriteDao = database.favoriteDao(),
            settingsDataStore = settingsDataStore
        )
    }

    val wallpaperDownloader: WallpaperDownloader by lazy {
        WallpaperDownloader(context, okHttpClient)
    }

    val wallpaperSetter: WallpaperSetter by lazy {
        WallpaperSetter(context, wallpaperDownloader)
    }

    fun isOnUnmeteredWifi(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
    }

    @OptIn(coil.annotation.ExperimentalCoilApi::class)
    suspend fun getCacheSizeBytes(): Long = withContext(Dispatchers.IO) {
        val diskBytes = imageLoader.diskCache?.size ?: 0L
        val folderBytes = directorySize(File(context.cacheDir, "wallpaper_cache"))
        maxOf(diskBytes, folderBytes)
    }

    @OptIn(coil.annotation.ExperimentalCoilApi::class)
    suspend fun clearImageCache(): Long = withContext(Dispatchers.IO) {
        imageLoader.memoryCache?.clear()
        imageLoader.diskCache?.clear()
        getCacheSizeBytes()
    }

    private fun directorySize(dir: File): Long {
        if (!dir.exists()) return 0L
        var sum = 0L
        dir.walkTopDown().forEach { file ->
            if (file.isFile) sum += file.length()
        }
        return sum
    }

    @Suppress("unused")
    val json: Json = Json { ignoreUnknownKeys = true }
}
