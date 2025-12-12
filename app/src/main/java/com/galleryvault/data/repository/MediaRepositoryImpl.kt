package com.galleryvault.data.repository

import android.app.Activity
import android.app.RecoverableSecurityException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.galleryvault.data.datasource.MediaStoreDataSource
import com.galleryvault.data.datasource.SAFDataSource
import com.galleryvault.domain.model.Album
import com.galleryvault.domain.model.MediaItem
import com.galleryvault.domain.repository.MediaRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val mediaStoreDataSource: MediaStoreDataSource,
    private val safDataSource: SAFDataSource
) : MediaRepository {

    private val refreshTrigger = MutableStateFlow(0L)

    override fun getTimelineMedia(): Flow<List<MediaItem>> {
        return refreshTrigger.flatMapLatest {
            flow {
                emit(mediaStoreDataSource.getAllMedia())
            }
        }
    }

    override fun getAlbums(): Flow<List<Album>> {
        return refreshTrigger.flatMapLatest {
            flow {
                emit(mediaStoreDataSource.getAlbums())
            }
        }
    }

    override fun getMediaByAlbum(albumId: String): Flow<List<MediaItem>> {
        return refreshTrigger.flatMapLatest {
            flow {
                emit(mediaStoreDataSource.getMediaByBucket(albumId))
            }
        }
    }

    override suspend fun getMediaById(mediaId: Long): MediaItem? {
        return mediaStoreDataSource.getMediaById(mediaId)
    }

    override suspend fun deleteMedia(mediaItems: List<MediaItem>): Boolean = withContext(Dispatchers.IO) {
        try {
            val uris = mediaItems.map { it.uri }
            val pendingIntent = MediaStore.createDeleteRequest(context.contentResolver, uris)
            
            pendingIntent.intentSender
            
            refreshMedia()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun renameMedia(mediaItem: MediaItem, newName: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, newName)
            }

            val uri = mediaItem.uri
            
            try {
                val rowsUpdated = context.contentResolver.update(uri, contentValues, null, null)
                if (rowsUpdated > 0) {
                    refreshMedia()
                    return@withContext true
                }
            } catch (securityException: SecurityException) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val recoverableSecurityException = securityException as? RecoverableSecurityException
                    recoverableSecurityException?.let {
                        return@withContext false
                    }
                }
            }
            
            false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun moveMedia(mediaItems: List<MediaItem>, destinationUri: Uri): Boolean = withContext(Dispatchers.IO) {
        var success = true
        
        for (mediaItem in mediaItems) {
            val copiedUri = safDataSource.copyMediaToFolder(mediaItem, destinationUri)
            if (copiedUri != null) {
                try {
                    val deleteIntent = MediaStore.createDeleteRequest(
                        context.contentResolver,
                        listOf(mediaItem.uri)
                    )
                    deleteIntent.intentSender
                } catch (e: Exception) {
                    e.printStackTrace()
                    success = false
                }
            } else {
                success = false
            }
        }
        
        if (success) {
            refreshMedia()
        }
        
        success
    }

    override suspend fun shareMedia(mediaItems: List<MediaItem>): Boolean {
        return try {
            val uris = ArrayList(mediaItems.map { it.uri })
            
            val shareIntent = if (uris.size == 1) {
                Intent(Intent.ACTION_SEND).apply {
                    type = mediaItems.first().mimeType
                    putExtra(Intent.EXTRA_STREAM, uris.first())
                }
            } else {
                Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                    type = "*/*"
                    putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                }
            }
            
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            
            val chooser = Intent.createChooser(shareIntent, "Share via")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
            
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override fun refreshMedia() {
        refreshTrigger.value = System.currentTimeMillis()
    }
}
