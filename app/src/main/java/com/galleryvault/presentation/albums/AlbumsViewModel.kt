package com.galleryvault.presentation.albums

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galleryvault.domain.model.Album
import com.galleryvault.domain.usecase.GetAlbumsUseCase
import com.galleryvault.domain.usecase.LockAlbumUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AlbumsViewModel @Inject constructor(
    private val getAlbumsUseCase: GetAlbumsUseCase,
    private val lockAlbumUseCase: LockAlbumUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AlbumsUiState())
    val uiState: StateFlow<AlbumsUiState> = _uiState.asStateFlow()

    init {
        loadAlbums()
    }

    fun loadAlbums() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            getAlbumsUseCase()
                .catch { e ->
                    _uiState.update { 
                        it.copy(isLoading = false, error = e.message ?: "Failed to load albums") 
                    }
                }
                .collect { albums ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            albums = albums,
                            error = null
                        ) 
                    }
                }
        }
    }

    fun toggleAlbumLock(album: Album) {
        viewModelScope.launch {
            lockAlbumUseCase(album.id, !album.isLocked)
        }
    }

    fun requestUnlock(album: Album) {
        _uiState.update { 
            it.copy(albumPendingUnlock = album) 
        }
    }

    fun onUnlockSuccess() {
        _uiState.update { 
            it.copy(albumPendingUnlock = null, unlockedAlbumId = it.albumPendingUnlock?.id) 
        }
    }

    fun onUnlockDismissed() {
        _uiState.update { 
            it.copy(albumPendingUnlock = null) 
        }
    }

    fun clearUnlockedAlbum() {
        _uiState.update { 
            it.copy(unlockedAlbumId = null) 
        }
    }
}

data class AlbumsUiState(
    val isLoading: Boolean = false,
    val albums: List<Album> = emptyList(),
    val error: String? = null,
    val albumPendingUnlock: Album? = null,
    val unlockedAlbumId: String? = null
)
