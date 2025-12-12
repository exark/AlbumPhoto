package com.galleryvault.ui.screens.albumdetail

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.galleryvault.presentation.albumdetail.AlbumDetailViewModel
import com.galleryvault.ui.components.DetailTopBar
import com.galleryvault.ui.components.EmptyState
import com.galleryvault.ui.components.LoadingState
import com.galleryvault.ui.components.MediaThumbnail
import com.galleryvault.ui.components.SelectionTopBar

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AlbumDetailScreen(
    albumId: String,
    albumName: String,
    onNavigateBack: () -> Unit,
    onMediaClick: (Long) -> Unit,
    viewModel: AlbumDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            if (uiState.isSelectionMode) {
                SelectionTopBar(
                    selectedCount = uiState.selectedCount,
                    onClose = viewModel::clearSelection,
                    onSelectAll = viewModel::selectAll,
                    onShare = { },
                    onDelete = viewModel::deleteSelected,
                    onAddToFavorites = {
                        val items = viewModel.getSelectedItems()
                        items.forEach { viewModel.toggleFavorite(it.id) }
                        viewModel.clearSelection()
                    }
                )
            } else {
                DetailTopBar(
                    title = albumName,
                    onNavigateBack = onNavigateBack
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    LoadingState()
                }
                uiState.mediaItems.isEmpty() -> {
                    EmptyState(
                        icon = Icons.Outlined.Photo,
                        title = "Album is empty",
                        subtitle = "No photos or videos in this album"
                    )
                }
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        items(
                            items = uiState.mediaItems,
                            key = { it.id }
                        ) { mediaItem ->
                            MediaThumbnail(
                                mediaItem = mediaItem,
                                isSelected = uiState.selectedItems.contains(mediaItem.id),
                                isSelectionMode = uiState.isSelectionMode,
                                onClick = {
                                    if (uiState.isSelectionMode) {
                                        viewModel.toggleSelection(mediaItem)
                                    } else {
                                        onMediaClick(mediaItem.id)
                                    }
                                },
                                onLongClick = {
                                    viewModel.toggleSelection(mediaItem)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
