package com.galleryvault.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galleryvault.domain.model.MediaItem
import com.galleryvault.domain.usecase.DeleteMediaUseCase
import com.galleryvault.domain.usecase.GetFavoritesUseCase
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
class FavoritesViewModel @Inject constructor(
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val deleteMediaUseCase: DeleteMediaUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        loadFavorites()
    }

    fun loadFavorites() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            getFavoritesUseCase()
                .catch { e ->
                    _uiState.update { 
                        it.copy(isLoading = false, error = e.message ?: "Failed to load favorites") 
                    }
                }
                .collect { favorites ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            favorites = favorites,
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
            val allIds = state.favorites.map { it.id }.toSet()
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

    fun removeFromFavorites(mediaId: Long) {
        viewModelScope.launch {
            toggleFavoriteUseCase.removeFromFavorites(mediaId)
        }
    }

    fun removeSelectedFromFavorites() {
        viewModelScope.launch {
            val selectedIds = _uiState.value.selectedItems.toList()
            toggleFavoriteUseCase.removeMultipleFromFavorites(selectedIds)
            clearSelection()
        }
    }

    fun deleteSelected() {
        viewModelScope.launch {
            val selectedIds = _uiState.value.selectedItems
            val itemsToDelete = _uiState.value.favorites.filter { selectedIds.contains(it.id) }
            
            if (itemsToDelete.isNotEmpty()) {
                _uiState.update { it.copy(isLoading = true) }
                deleteMediaUseCase(itemsToDelete)
                clearSelection()
            }
        }
    }

    fun getSelectedItems(): List<MediaItem> {
        val selectedIds = _uiState.value.selectedItems
        return _uiState.value.favorites.filter { selectedIds.contains(it.id) }
    }
}

data class FavoritesUiState(
    val isLoading: Boolean = false,
    val favorites: List<MediaItem> = emptyList(),
    val selectedItems: Set<Long> = emptySet(),
    val isSelectionMode: Boolean = false,
    val error: String? = null
) {
    val selectedCount: Int
        get() = selectedItems.size
}
