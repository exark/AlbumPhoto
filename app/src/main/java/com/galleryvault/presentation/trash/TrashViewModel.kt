package com.galleryvault.presentation.trash

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galleryvault.domain.model.TrashItem
import com.galleryvault.domain.repository.TrashRepository
import com.galleryvault.domain.usecase.GetTrashItemsUseCase
import com.galleryvault.domain.usecase.RestoreFromTrashUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TrashViewModel @Inject constructor(
    private val getTrashItemsUseCase: GetTrashItemsUseCase,
    private val restoreFromTrashUseCase: RestoreFromTrashUseCase,
    private val trashRepository: TrashRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrashUiState())
    val uiState: StateFlow<TrashUiState> = _uiState.asStateFlow()

    init {
        checkTrashFolder()
        loadTrash()
    }

    private fun checkTrashFolder() {
        _uiState.update { 
            it.copy(hasTrashFolder = getTrashItemsUseCase.hasTrashFolder()) 
        }
    }

    fun loadTrash() {
        if (!_uiState.value.hasTrashFolder) return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            getTrashItemsUseCase()
                .catch { e ->
                    _uiState.update { 
                        it.copy(isLoading = false, error = e.message ?: "Failed to load trash") 
                    }
                }
                .collect { items ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            trashItems = items,
                            error = null
                        ) 
                    }
                }
        }
    }

    fun toggleSelection(trashItem: TrashItem) {
        _uiState.update { state ->
            val currentSelection = state.selectedItems.toMutableSet()
            if (currentSelection.contains(trashItem.id)) {
                currentSelection.remove(trashItem.id)
            } else {
                currentSelection.add(trashItem.id)
            }
            state.copy(
                selectedItems = currentSelection,
                isSelectionMode = currentSelection.isNotEmpty()
            )
        }
    }

    fun selectAll() {
        _uiState.update { state ->
            val allIds = state.trashItems.map { it.id }.toSet()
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

    fun restoreSelected() {
        viewModelScope.launch {
            val selectedIds = _uiState.value.selectedItems
            val itemsToRestore = _uiState.value.trashItems.filter { selectedIds.contains(it.id) }
            
            if (itemsToRestore.isNotEmpty()) {
                _uiState.update { it.copy(isLoading = true) }
                restoreFromTrashUseCase(itemsToRestore)
                clearSelection()
            }
        }
    }

    fun deleteSelectedPermanently() {
        viewModelScope.launch {
            val selectedIds = _uiState.value.selectedItems
            val itemsToDelete = _uiState.value.trashItems.filter { selectedIds.contains(it.id) }
            
            if (itemsToDelete.isNotEmpty()) {
                _uiState.update { it.copy(isLoading = true) }
                restoreFromTrashUseCase.deletePermanently(itemsToDelete)
                clearSelection()
            }
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            restoreFromTrashUseCase.emptyTrash()
        }
    }

    fun setTrashFolder(uri: Uri) {
        viewModelScope.launch {
            trashRepository.setTrashFolderUri(uri)
            checkTrashFolder()
            loadTrash()
        }
    }

    fun getSelectedItems(): List<TrashItem> {
        val selectedIds = _uiState.value.selectedItems
        return _uiState.value.trashItems.filter { selectedIds.contains(it.id) }
    }
}

data class TrashUiState(
    val isLoading: Boolean = false,
    val trashItems: List<TrashItem> = emptyList(),
    val selectedItems: Set<Long> = emptySet(),
    val isSelectionMode: Boolean = false,
    val hasTrashFolder: Boolean = false,
    val error: String? = null
) {
    val selectedCount: Int
        get() = selectedItems.size
}
