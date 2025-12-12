package com.galleryvault.domain.repository

import android.net.Uri
import com.galleryvault.domain.model.MediaItem
import com.galleryvault.domain.model.TrashItem
import kotlinx.coroutines.flow.Flow

interface TrashRepository {
    fun getTrashItems(): Flow<List<TrashItem>>
    
    suspend fun moveToTrash(mediaItems: List<MediaItem>): Boolean
    
    suspend fun restoreFromTrash(trashItems: List<TrashItem>): Boolean
    
    suspend fun deletePermanently(trashItems: List<TrashItem>): Boolean
    
    suspend fun emptyTrash(): Boolean
    
    suspend fun cleanupExpiredItems(daysOld: Int): Int
    
    suspend fun setTrashFolderUri(uri: Uri)
    
    fun getTrashFolderUri(): Uri?
    
    fun hasTrashFolder(): Boolean
}
