package com.galleryvault.ui.screens.albums

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.galleryvault.domain.model.Album
import com.galleryvault.presentation.albums.AlbumsViewModel
import com.galleryvault.ui.components.AlbumGrid
import com.galleryvault.ui.components.EmptyState
import com.galleryvault.ui.components.LoadingState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumsScreen(
    onAlbumClick: (Album) -> Unit,
    viewModel: AlbumsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Albums") }
            )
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
                uiState.albums.isEmpty() -> {
                    EmptyState(
                        icon = Icons.Outlined.Folder,
                        title = "No albums found",
                        subtitle = "Albums will appear here when you have media"
                    )
                }
                else -> {
                    AlbumGrid(
                        albums = uiState.albums,
                        onAlbumClick = onAlbumClick
                    )
                }
            }
        }
    }
}
