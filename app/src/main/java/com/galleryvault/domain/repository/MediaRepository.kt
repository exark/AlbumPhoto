package com.galleryvault.domain.repository

import android.net.Uri
import com.galleryvault.domain.model.Album
import com.galleryvault.domain.model.MediaItem
import kotlinx.coroutines.flow.Flow

interface MediaRepository {
    fun getTimelineMedia(): Flow<List<MediaItem>>
    
    fun getAlbums(): Flow<List<Album>>
    
    fun getMediaByAlbum(albumId: String): Flow<List<MediaItem>>
    
    suspend fun getMediaById(mediaId: Long): MediaItem?
    
    suspend fun deleteMedia(mediaItems: List<MediaItem>): Boolean
    
    suspend fun renameMedia(mediaItem: MediaItem, newName: String): Boolean
    
    suspend fun moveMedia(mediaItems: List<MediaItem>, destinationUri: Uri): Boolean
    
    suspend fun shareMedia(mediaItems: List<MediaItem>): Boolean
    
    fun refreshMedia()
}
