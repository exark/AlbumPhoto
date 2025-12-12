package com.galleryvault.data.repository

import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import com.galleryvault.data.datasource.SAFDataSource
import com.galleryvault.data.local.dao.TrashDao
import com.galleryvault.data.local.datastore.SettingsDataStore
import com.galleryvault.data.local.entity.TrashEntity
import com.galleryvault.domain.model.MediaItem
import com.galleryvault.domain.model.TrashItem
import com.galleryvault.domain.repository.TrashRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TrashRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val trashDao: TrashDao,
    private val safDataSource: SAFDataSource,
    private val settingsDataStore: SettingsDataStore
) : TrashRepository {

    override fun getTrashItems(): Flow<List<TrashItem>> {
        return trashDao.getAllTrash().map { entities ->
            entities.map { it.toTrashItem() }
        }
    }

    override suspend fun moveToTrash(mediaItems: List<MediaItem>): Boolean = withContext(Dispatchers.IO) {
        val trashFolderUri = getTrashFolderUri() ?: return@withContext false
        
        var success = true
        
        for (mediaItem in mediaItems) {
            try {
                val copiedUri = safDataSource.copyMediaToFolder(mediaItem, trashFolderUri)
                
                if (copiedUri != null) {
                    val trashEntity = TrashEntity(
                        originalUri = mediaItem.uri.toString(),
                        trashUri = copiedUri.toString(),
                        originalPath = mediaItem.path,
                        name = mediaItem.name,
                        mimeType = mediaItem.mimeType,
                        size = mediaItem.size,
                        dateDeleted = System.currentTimeMillis(),
                        dateTaken = mediaItem.dateTaken,
                        width = mediaItem.width,
                        height = mediaItem.height,
                        duration = mediaItem.duration
                    )
                    
                    trashDao.insert(trashEntity)
                    
                    try {
                        val deleteRequest = MediaStore.createDeleteRequest(
                            context.contentResolver,
                            listOf(mediaItem.uri)
                        )
                        deleteRequest.intentSender
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                } else {
                    success = false
                }
            } catch (e: Exception) {
                e.printStackTrace()
                success = false
            }
        }
        
        success
    }

    override suspend fun restoreFromTrash(trashItems: List<TrashItem>): Boolean = withContext(Dispatchers.IO) {
        var success = true
        
        for (trashItem in trashItems) {
            try {
                trashDao.deleteById(trashItem.id)
                success = true
            } catch (e: Exception) {
                e.printStackTrace()
                success = false
            }
        }
        
        success
    }

    override suspend fun deletePermanently(trashItems: List<TrashItem>): Boolean = withContext(Dispatchers.IO) {
        var success = true
        
        for (trashItem in trashItems) {
            try {
                val deleted = safDataSource.deleteFile(Uri.parse(trashItem.trashUri))
                if (deleted) {
                    trashDao.deleteById(trashItem.id)
                } else {
                    trashDao.deleteById(trashItem.id)
                    success = false
                }
            } catch (e: Exception) {
                e.printStackTrace()
                trashDao.deleteById(trashItem.id)
                success = false
            }
        }
        
        success
    }

    override suspend fun emptyTrash(): Boolean = withContext(Dispatchers.IO) {
        try {
            val allTrash = trashDao.getAllTrash().first()
            
            for (entity in allTrash) {
                try {
                    safDataSource.deleteFile(Uri.parse(entity.trashUri))
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            
            trashDao.deleteAll()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun cleanupExpiredItems(daysOld: Int): Int = withContext(Dispatchers.IO) {
        try {
            val cutoffTime = System.currentTimeMillis() - (daysOld * 24 * 60 * 60 * 1000L)
            val expiredItems = trashDao.getTrashOlderThan(cutoffTime)
            
            var deletedCount = 0
            
            for (entity in expiredItems) {
                try {
                    safDataSource.deleteFile(Uri.parse(entity.trashUri))
                    trashDao.delete(entity)
                    deletedCount++
                } catch (e: Exception) {
                    e.printStackTrace()
                    trashDao.delete(entity)
                }
            }
            
            deletedCount
        } catch (e: Exception) {
            e.printStackTrace()
            0
        }
    }

    override suspend fun setTrashFolderUri(uri: Uri) {
        safDataSource.persistPermission(uri)
        settingsDataStore.updateTrashFolderUri(uri.toString())
    }

    override fun getTrashFolderUri(): Uri? {
        return try {
            val uriString = kotlinx.coroutines.runBlocking {
                settingsDataStore.getTrashFolderUri().first()
            }
            uriString?.let { Uri.parse(it) }
        } catch (e: Exception) {
            null
        }
    }

    override fun hasTrashFolder(): Boolean {
        val uri = getTrashFolderUri() ?: return false
        return safDataSource.folderExists(uri) && safDataSource.hasPermission(uri)
    }
}
