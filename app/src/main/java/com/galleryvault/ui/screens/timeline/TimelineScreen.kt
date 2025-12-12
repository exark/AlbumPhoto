package com.galleryvault.ui.screens.timeline

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.galleryvault.presentation.timeline.TimelineViewModel
import com.galleryvault.ui.components.EmptyState
import com.galleryvault.ui.components.LoadingState
import com.galleryvault.ui.components.MediaGrid
import com.galleryvault.ui.components.SelectionTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimelineScreen(
    onMediaClick: (Long) -> Unit,
    viewModel: TimelineViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            if (uiState.isSelectionMode) {
                SelectionTopBar(
                    selectedCount = uiState.selectedCount,
                    onClose = viewModel::clearSelection,
                    onSelectAll = viewModel::selectAll,
                    onShare = {
                        // Share functionality handled via intent
                    },
                    onDelete = viewModel::deleteSelected,
                    onAddToFavorites = {
                        val items = viewModel.getSelectedItems()
                        items.forEach { viewModel.toggleFavorite(it.id) }
                        viewModel.clearSelection()
                    }
                )
            } else {
                TopAppBar(
                    title = { Text("Timeline") }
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
                uiState.mediaGroups.isEmpty() -> {
                    EmptyState(
                        icon = Icons.Outlined.Photo,
                        title = "No media found",
                        subtitle = "Photos and videos will appear here"
                    )
                }
                else -> {
                    MediaGrid(
                        mediaGroups = uiState.mediaGroups,
                        selectedItems = uiState.selectedItems,
                        isSelectionMode = uiState.isSelectionMode,
                        onMediaClick = { mediaItem ->
                            if (uiState.isSelectionMode) {
                                viewModel.toggleSelection(mediaItem)
                            } else {
                                onMediaClick(mediaItem.id)
                            }
                        },
                        onMediaLongClick = { mediaItem ->
                            viewModel.toggleSelection(mediaItem)
                        }
                    )
                }
            }
        }
    }
}
