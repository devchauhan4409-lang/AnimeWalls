package com.animewalls.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.animewalls.app.data.repository.WallpaperRepository
import com.animewalls.app.domain.model.AppSettings
import com.animewalls.app.domain.model.DataSourceMode
import com.animewalls.app.domain.model.GridColumnsMode
import com.animewalls.app.domain.model.ImageQuality
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val cacheSizeBytes: Long = 0L,
    val favoritesCount: Int = 0,
    val isClearingCache: Boolean = false,
    val showResetFavoritesDialog: Boolean = false
)

class SettingsViewModel(
    private val repository: WallpaperRepository,
    private val getCacheSizeBytes: suspend () -> Long,
    private val clearCache: suspend () -> Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.settingsFlow.collect { s ->
                _uiState.update { it.copy(settings = s) }
            }
        }
        viewModelScope.launch {
            repository.observeFavoriteIds().collect { ids ->
                _uiState.update { it.copy(favoritesCount = ids.size) }
            }
        }
        refreshCacheSize()
    }

    fun refreshCacheSize() {
        viewModelScope.launch {
            val size = getCacheSizeBytes()
            _uiState.update { it.copy(cacheSizeBytes = size) }
        }
    }

    fun setDataSourceMode(mode: DataSourceMode) {
        viewModelScope.launch {
            repository.setDataSourceMode(mode)
            _messages.emit("Source set to ${mode.label}")
        }
    }

    fun setImageQuality(quality: ImageQuality) {
        viewModelScope.launch {
            repository.setImageQuality(quality)
            _messages.emit("Image quality: ${quality.label}")
        }
    }

    fun setGridColumnsMode(mode: GridColumnsMode) {
        viewModelScope.launch {
            repository.setGridColumnsMode(mode)
        }
    }

    fun setHighContrastCards(enabled: Boolean) {
        viewModelScope.launch { repository.setHighContrastCards(enabled) }
    }

    fun setWifiOnlyFullRes(enabled: Boolean) {
        viewModelScope.launch { repository.setWifiOnlyFullRes(enabled) }
    }

    fun clearImageCache() {
        if (_uiState.value.isClearingCache) return
        viewModelScope.launch {
            _uiState.update { it.copy(isClearingCache = true) }
            val remaining = clearCache()
            _uiState.update { it.copy(cacheSizeBytes = remaining, isClearingCache = false) }
            _messages.emit("Image cache cleared")
        }
    }

    fun openResetFavoritesDialog() {
        _uiState.update { it.copy(showResetFavoritesDialog = true) }
    }

    fun dismissResetFavoritesDialog() {
        _uiState.update { it.copy(showResetFavoritesDialog = false) }
    }

    fun confirmResetFavorites() {
        viewModelScope.launch {
            repository.clearFavorites()
            _uiState.update { it.copy(showResetFavoritesDialog = false) }
            _messages.emit("Favorites cleared")
        }
    }

    companion object {
        fun factory(
            repository: WallpaperRepository,
            getCacheSizeBytes: suspend () -> Long,
            clearCache: suspend () -> Long
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SettingsViewModel(repository, getCacheSizeBytes, clearCache) as T
        }
    }
}
