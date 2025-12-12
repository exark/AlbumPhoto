package com.galleryvault.presentation.albumdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galleryvault.domain.model.MediaItem
import com.galleryvault.domain.usecase.DeleteMediaUseCase
import com.galleryvault.domain.usecase.GetMediaByAlbumUseCase
import com.galleryvault.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AlbumDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getMediaByAlbumUseCase: GetMediaByAlbumUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val deleteMediaUseCase: DeleteMediaUseCase
) : ViewModel() {

    private val albumId: String = savedStateHandle.get<String>("albumId") ?: ""
    private val albumName: String = savedStateHandle.get<String>("albumName") ?: ""

    private val _uiState = MutableStateFlow(AlbumDetailUiState(albumName = albumName))
    val uiState: StateFlow<AlbumDetailUiState> = _uiState.asStateFlow()

    init {
        if (albumId.isNotEmpty()) {
            loadMedia()
        }
    }

    fun loadMedia() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            getMediaByAlbumUseCase(albumId)
                .catch { e ->
                    _uiState.update { 
                        it.copy(isLoading = false, error = e.message ?: "Failed to load media") 
                    }
                }
                .collect { media ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            mediaItems = media,
                            error = null
                        ) 
                    }
                }
        }
    }

    fun toggleSelection(mediaItem: MediaItem) {
        _uiState.update { state ->
            val currentSelection = state.selectedItems.toMutableSet()
            if (currentSelection.contains(mediaItem.id)) {
                currentSelection.remove(mediaItem.id)
            } else {
                currentSelection.add(mediaItem.id)
            }
            state.copy(
                selectedItems = currentSelection,
                isSelectionMode = currentSelection.isNotEmpty()
            )
        }
    }

    fun selectAll() {
        _uiState.update { state ->
            val allIds = state.mediaItems.map { it.id }.toSet()
            state.copy(
                selectedItems = allIds,
                isSelectionMode = allIds.isNotEmpty()
            )
        }
    }

    fun clearSelection() {
        _uiState.update { 
            it.copy(selectedItems = emptySet(), isSelectionMode = false) 
        }
    }

    fun toggleFavorite(mediaId: Long) {
        viewModelScope.launch {
            toggleFavoriteUseCase(mediaId)
        }
    }

    fun deleteSelected() {
        viewModelScope.launch {
            val selectedIds = _uiState.value.selectedItems
            val itemsToDelete = _uiState.value.mediaItems.filter { selectedIds.contains(it.id) }
            
            if (itemsToDelete.isNotEmpty()) {
                _uiState.update { it.copy(isLoading = true) }
                deleteMediaUseCase(itemsToDelete)
                clearSelection()
            }
        }
    }

    fun getSelectedItems(): List<MediaItem> {
        val selectedIds = _uiState.value.selectedItems
        return _uiState.value.mediaItems.filter { selectedIds.contains(it.id) }
    }
}

data class AlbumDetailUiState(
    val albumName: String = "",
    val isLoading: Boolean = false,
    val mediaItems: List<MediaItem> = emptyList(),
    val selectedItems: Set<Long> = emptySet(),
    val isSelectionMode: Boolean = false,
    val error: String? = null
) {
    val selectedCount: Int
        get() = selectedItems.size
}
