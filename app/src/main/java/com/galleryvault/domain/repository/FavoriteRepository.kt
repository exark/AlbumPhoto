package com.galleryvault.domain.repository

import com.galleryvault.domain.model.MediaItem
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {
    fun getFavorites(): Flow<List<MediaItem>>
    
    fun isFavorite(mediaId: Long): Flow<Boolean>
    
    suspend fun addToFavorites(mediaId: Long)
    
    suspend fun removeFromFavorites(mediaId: Long)
    
    suspend fun toggleFavorite(mediaId: Long)
    
    suspend fun getFavoriteIds(): Set<Long>
}
