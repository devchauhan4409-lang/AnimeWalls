package com.animewalls.app.ui.screens.preview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.animewalls.app.data.repository.WallpaperRepository
import com.animewalls.app.domain.model.AppSettings
import com.animewalls.app.domain.model.ImageQuality
import com.animewalls.app.domain.model.Wallpaper
import com.animewalls.app.util.DownloadResult
import com.animewalls.app.util.WallpaperDownloader
import com.animewalls.app.util.WallpaperSetter
import com.animewalls.app.util.WallpaperTarget
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PreviewUiState(
    val wallpaper: Wallpaper? = null,
    val isLoading: Boolean = true,
    val isFavorite: Boolean = false,
    val isDownloading: Boolean = false,
    val isApplying: Boolean = false,
    val showSetSheet: Boolean = false,
    val effectiveQuality: ImageQuality = ImageQuality.ORIGINAL,
    val error: String? = null
)

class PreviewViewModel(
    private val wallpaperId: String,
    private val repository: WallpaperRepository,
    private val downloader: WallpaperDownloader,
    private val setter: WallpaperSetter,
    private val isOnUnmeteredWifi: () -> Boolean
) : ViewModel() {

    private val _uiState = MutableStateFlow(PreviewUiState())
    val uiState: StateFlow<PreviewUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        loadWallpaper()
        viewModelScope.launch {
            repository.observeFavoriteIds().collect { ids ->
                _uiState.update { it.copy(isFavorite = wallpaperId in ids) }
            }
        }
        viewModelScope.launch {
            repository.settingsFlow.collect { settings ->
                _uiState.update {
                    it.copy(effectiveQuality = resolveEffectiveQuality(settings))
                }
            }
        }
    }

    private fun resolveEffectiveQuality(settings: AppSettings): ImageQuality {
        return if (settings.wifiOnlyFullRes && !isOnUnmeteredWifi()) {
            ImageQuality.OPTIMIZED
        } else {
            settings.imageQuality
        }
    }

    private fun loadWallpaper() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val wallpaper = repository.getWallpaperById(wallpaperId)
            val settings = repository.settingsFlow.first()
            if (wallpaper != null) {
                _uiState.update {
                    it.copy(
                        wallpaper = wallpaper,
                        isLoading = false,
                        effectiveQuality = resolveEffectiveQuality(settings)
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Wallpaper not found. Please return and select another artwork."
                    )
                }
            }
        }
    }

    fun toggleFavorite() {
        val wallpaper = _uiState.value.wallpaper ?: return
        viewModelScope.launch {
            val saved = repository.toggleFavorite(wallpaper)
            _messages.emit(if (saved) "Saved to Favorites" else "Removed from Favorites")
        }
    }

    fun downloadWallpaper() {
        val wallpaper = _uiState.value.wallpaper ?: return
        if (_uiState.value.isDownloading) return
        val quality = _uiState.value.effectiveQuality
        viewModelScope.launch {
            _uiState.update { it.copy(isDownloading = true) }
            when (val result = downloader.download(wallpaper, quality)) {
                is DownloadResult.Success -> {
                    repository.incrementDownloadCount()
                    _messages.emit("Saved to ${result.displayPath}")
                }
                is DownloadResult.Error -> {
                    _messages.emit(result.message)
                }
            }
            _uiState.update { it.copy(isDownloading = false) }
        }
    }

    fun openSetSheet() {
        _uiState.update { it.copy(showSetSheet = true) }
    }

    fun dismissSetSheet() {
        _uiState.update { it.copy(showSetSheet = false) }
    }

    fun applyAsWallpaper(target: WallpaperTarget) {
        val wallpaper = _uiState.value.wallpaper ?: return
        if (_uiState.value.isApplying) return
        val quality = _uiState.value.effectiveQuality
        _uiState.update { it.copy(showSetSheet = false, isApplying = true) }
        viewModelScope.launch {
            val outcome = setter.applyWallpaper(wallpaper, target, quality)
            outcome
                .onSuccess { msg -> _messages.emit(msg) }
                .onFailure { err -> _messages.emit(err.localizedMessage ?: "Unable to set wallpaper.") }
            _uiState.update { it.copy(isApplying = false) }
        }
    }

    companion object {
        fun factory(
            wallpaperId: String,
            repository: WallpaperRepository,
            downloader: WallpaperDownloader,
            setter: WallpaperSetter,
            isOnUnmeteredWifi: () -> Boolean
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                PreviewViewModel(wallpaperId, repository, downloader, setter, isOnUnmeteredWifi) as T
        }
    }
}
