package com.galleryvault.presentation.viewer

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galleryvault.domain.model.MediaItem
import com.galleryvault.domain.repository.MediaRepository
import com.galleryvault.domain.usecase.DeleteMediaUseCase
import com.galleryvault.domain.usecase.RenameMediaUseCase
import com.galleryvault.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ViewerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val mediaRepository: MediaRepository,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val deleteMediaUseCase: DeleteMediaUseCase,
    private val renameMediaUseCase: RenameMediaUseCase
) : ViewModel() {

    private val mediaId: Long = savedStateHandle.get<Long>("mediaId") ?: -1L

    private val _uiState = MutableStateFlow(ViewerUiState())
    val uiState: StateFlow<ViewerUiState> = _uiState.asStateFlow()

    init {
        if (mediaId != -1L) {
            loadMedia()
        }
    }

    fun loadMedia() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            val media = mediaRepository.getMediaById(mediaId)
            _uiState.update { 
                it.copy(
                    isLoading = false,
                    mediaItem = media,
                    error = if (media == null) "Media not found" else null
                ) 
            }
        }
    }

    fun toggleFavorite() {
        val media = _uiState.value.mediaItem ?: return
        viewModelScope.launch {
            toggleFavoriteUseCase(media.id)
            _uiState.update { 
                it.copy(mediaItem = media.copy(isFavorite = !media.isFavorite)) 
            }
        }
    }

    fun delete() {
        val media = _uiState.value.mediaItem ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val success = deleteMediaUseCase(listOf(media))
            _uiState.update { 
                it.copy(
                    isLoading = false,
                    isDeleted = success
                ) 
            }
        }
    }

    fun rename(newName: String) {
        val media = _uiState.value.mediaItem ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val success = renameMediaUseCase(media, newName)
            if (success) {
                loadMedia()
            } else {
                _uiState.update { 
                    it.copy(isLoading = false, error = "Failed to rename") 
                }
            }
        }
    }

    fun share() {
        val media = _uiState.value.mediaItem ?: return
        viewModelScope.launch {
            mediaRepository.shareMedia(listOf(media))
        }
    }

    fun showInfo() {
        _uiState.update { it.copy(showInfo = true) }
    }

    fun hideInfo() {
        _uiState.update { it.copy(showInfo = false) }
    }

    fun showRenameDialog() {
        _uiState.update { it.copy(showRenameDialog = true) }
    }

    fun hideRenameDialog() {
        _uiState.update { it.copy(showRenameDialog = false) }
    }

    fun showDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = true) }
    }

    fun hideDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = false) }
    }
}

data class ViewerUiState(
    val isLoading: Boolean = false,
    val mediaItem: MediaItem? = null,
    val showInfo: Boolean = false,
    val showRenameDialog: Boolean = false,
    val showDeleteDialog: Boolean = false,
    val isDeleted: Boolean = false,
    val error: String? = null
)
