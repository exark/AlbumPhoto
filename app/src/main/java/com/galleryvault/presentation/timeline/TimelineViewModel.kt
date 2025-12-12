package com.galleryvault.presentation.timeline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galleryvault.domain.model.MediaGroup
import com.galleryvault.domain.model.MediaItem
import com.galleryvault.domain.usecase.DeleteMediaUseCase
import com.galleryvault.domain.usecase.GetTimelineMediaUseCase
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
class TimelineViewModel @Inject constructor(
    private val getTimelineMediaUseCase: GetTimelineMediaUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val deleteMediaUseCase: DeleteMediaUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimelineUiState())
    val uiState: StateFlow<TimelineUiState> = _uiState.asStateFlow()

    init {
        loadMedia()
    }

    fun loadMedia() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            getTimelineMediaUseCase.invokeGrouped()
                .catch { e ->
                    _uiState.update { 
                        it.copy(isLoading = false, error = e.message ?: "Failed to load media") 
                    }
                }
                .collect { groups ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            mediaGroups = groups,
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
            val allIds = state.mediaGroups.flatMap { group -> 
                group.items.map { it.id } 
            }.toSet()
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
            val itemsToDelete = _uiState.value.mediaGroups
                .flatMap { it.items }
                .filter { selectedIds.contains(it.id) }
            
            if (itemsToDelete.isNotEmpty()) {
                _uiState.update { it.copy(isLoading = true) }
                deleteMediaUseCase(itemsToDelete)
                clearSelection()
            }
        }
    }

    fun getSelectedItems(): List<MediaItem> {
        val selectedIds = _uiState.value.selectedItems
        return _uiState.value.mediaGroups
            .flatMap { it.items }
            .filter { selectedIds.contains(it.id) }
    }
}

data class TimelineUiState(
    val isLoading: Boolean = false,
    val mediaGroups: List<MediaGroup> = emptyList(),
    val selectedItems: Set<Long> = emptySet(),
    val isSelectionMode: Boolean = false,
    val error: String? = null
) {
    val totalMediaCount: Int
        get() = mediaGroups.sumOf { it.items.size }
    
    val selectedCount: Int
        get() = selectedItems.size
}
