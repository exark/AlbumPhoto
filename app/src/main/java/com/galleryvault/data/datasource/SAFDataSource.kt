package com.galleryvault.data.datasource

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.galleryvault.domain.model.MediaItem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SAFDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    suspend fun copyFile(
        sourceUri: Uri,
        destinationFolderUri: Uri,
        fileName: String,
        mimeType: String
    ): Uri? = withContext(Dispatchers.IO) {
        try {
            val destinationFolder = DocumentFile.fromTreeUri(context, destinationFolderUri)
                ?: return@withContext null

            val sanitizedFileName = sanitizeFileName(fileName)
            val existingFile = destinationFolder.findFile(sanitizedFileName)
            existingFile?.delete()

            val destinationFile = destinationFolder.createFile(mimeType, sanitizedFileName)
                ?: return@withContext null

            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                context.contentResolver.openOutputStream(destinationFile.uri)?.use { output ->
                    input.copyTo(output, bufferSize = 8192)
                }
            }

            destinationFile.uri
        } catch (e: IOException) {
            e.printStackTrace()
            null
        } catch (e: SecurityException) {
            e.printStackTrace()
            null
        }
    }

    suspend fun copyMediaToFolder(
        mediaItem: MediaItem,
        destinationFolderUri: Uri
    ): Uri? = withContext(Dispatchers.IO) {
        copyFile(
            sourceUri = mediaItem.uri,
            destinationFolderUri = destinationFolderUri,
            fileName = mediaItem.name,
            mimeType = mediaItem.mimeType
        )
    }

    suspend fun deleteFile(documentUri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val documentFile = DocumentFile.fromSingleUri(context, documentUri)
            documentFile?.delete() ?: false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteTreeFile(documentUri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val documentFile = DocumentFile.fromTreeUri(context, documentUri)
            documentFile?.delete() ?: false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun folderExists(folderUri: Uri): Boolean {
        return try {
            val folder = DocumentFile.fromTreeUri(context, folderUri)
            folder?.exists() == true && folder.isDirectory
        } catch (e: Exception) {
            false
        }
    }

    fun getFileName(fileUri: Uri): String? {
        return try {
            val file = DocumentFile.fromSingleUri(context, fileUri)
            file?.name
        } catch (e: Exception) {
            null
        }
    }

    fun getFileSize(fileUri: Uri): Long {
        return try {
            val file = DocumentFile.fromSingleUri(context, fileUri)
            file?.length() ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

    fun getMimeType(fileUri: Uri): String? {
        return try {
            val file = DocumentFile.fromSingleUri(context, fileUri)
            file?.type
        } catch (e: Exception) {
            context.contentResolver.getType(fileUri)
        }
    }

    fun listFiles(folderUri: Uri): List<DocumentFile> {
        return try {
            val folder = DocumentFile.fromTreeUri(context, folderUri)
            folder?.listFiles()?.toList() ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun sanitizeFileName(fileName: String): String {
        return fileName
            .replace(Regex("[\\\\/:*?\"<>|]"), "_")
            .take(255)
    }

    suspend fun persistPermission(uri: Uri) {
        try {
            val takeFlags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, takeFlags)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun hasPermission(uri: Uri): Boolean {
        return try {
            val persistedUris = context.contentResolver.persistedUriPermissions
            persistedUris.any { it.uri == uri && it.isReadPermission && it.isWritePermission }
        } catch (e: Exception) {
            false
        }
    }
}
