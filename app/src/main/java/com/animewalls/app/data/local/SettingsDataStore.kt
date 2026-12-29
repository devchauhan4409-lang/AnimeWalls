package com.animewalls.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.animewalls.app.domain.model.AppSettings
import com.animewalls.app.domain.model.DataSourceMode
import com.animewalls.app.domain.model.GridColumnsMode
import com.animewalls.app.domain.model.ImageQuality
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "animewalls_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val DATA_SOURCE = stringPreferencesKey("data_source_mode")
        val IMAGE_QUALITY = stringPreferencesKey("image_quality")
        val GRID_COLUMNS = stringPreferencesKey("grid_columns_mode")
        val HIGH_CONTRAST_CARDS = booleanPreferencesKey("high_contrast_cards")
        val WIFI_ONLY_FULL_RES = booleanPreferencesKey("wifi_only_full_res")
        val DOWNLOAD_COUNT = intPreferencesKey("download_count")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            dataSourceMode = prefs[Keys.DATA_SOURCE]
                ?.let { raw -> runCatching { DataSourceMode.valueOf(raw) }.getOrNull() }
                ?: DataSourceMode.ALL,
            imageQuality = prefs[Keys.IMAGE_QUALITY]
                ?.let { raw -> runCatching { ImageQuality.valueOf(raw) }.getOrNull() }
                ?: ImageQuality.ORIGINAL,
            gridColumnsMode = prefs[Keys.GRID_COLUMNS]
                ?.let { raw -> runCatching { GridColumnsMode.valueOf(raw) }.getOrNull() }
                ?: GridColumnsMode.AUTO,
            highContrastCards = prefs[Keys.HIGH_CONTRAST_CARDS] ?: false,
            wifiOnlyFullRes = prefs[Keys.WIFI_ONLY_FULL_RES] ?: false,
            downloadCount = prefs[Keys.DOWNLOAD_COUNT] ?: 0
        )
    }

    suspend fun setDataSourceMode(mode: DataSourceMode) {
        context.settingsDataStore.edit { it[Keys.DATA_SOURCE] = mode.name }
    }

    suspend fun setImageQuality(quality: ImageQuality) {
        context.settingsDataStore.edit { it[Keys.IMAGE_QUALITY] = quality.name }
    }

    suspend fun setGridColumnsMode(mode: GridColumnsMode) {
        context.settingsDataStore.edit { it[Keys.GRID_COLUMNS] = mode.name }
    }

    suspend fun setHighContrastCards(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.HIGH_CONTRAST_CARDS] = enabled }
    }

    suspend fun setWifiOnlyFullRes(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.WIFI_ONLY_FULL_RES] = enabled }
    }

    suspend fun incrementDownloadCount() {
        context.settingsDataStore.edit { prefs ->
            val current = prefs[Keys.DOWNLOAD_COUNT] ?: 0
            prefs[Keys.DOWNLOAD_COUNT] = current + 1
        }
    }
}
