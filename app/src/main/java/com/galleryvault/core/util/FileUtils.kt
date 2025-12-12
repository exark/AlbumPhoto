package com.galleryvault.core.util

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

object FileUtils {

    suspend fun copyFile(
        context: Context,
        sourceUri: Uri,
        destinationFolderUri: Uri,
        fileName: String,
        mimeType: String
    ): Uri? = withContext(Dispatchers.IO) {
        try {
            val destinationFolder = DocumentFile.fromTreeUri(context, destinationFolderUri)
                ?: return@withContext null

            val destinationFile = destinationFolder.createFile(mimeType, fileName)
                ?: return@withContext null

            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                context.contentResolver.openOutputStream(destinationFile.uri)?.use { output ->
                    input.copyTo(output)
                }
            }

            destinationFile.uri
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }

    suspend fun deleteFile(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val documentFile = DocumentFile.fromSingleUri(context, uri)
            documentFile?.delete() ?: false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteDocumentFile(context: Context, documentUri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            DocumentsContract.deleteDocument(context.contentResolver, documentUri)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun getFileNameFromUri(context: Context, uri: Uri): String? {
        val documentFile = DocumentFile.fromSingleUri(context, uri)
        return documentFile?.name
    }

    fun getMimeTypeFromUri(context: Context, uri: Uri): String? {
        return context.contentResolver.getType(uri)
    }

    fun getFileSizeFromUri(context: Context, uri: Uri): Long {
        val documentFile = DocumentFile.fromSingleUri(context, uri)
        return documentFile?.length() ?: 0L
    }

    fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> String.format("%.1f KB", bytes / 1024.0)
            bytes < 1024 * 1024 * 1024 -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
            else -> String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
        }
    }

    fun getFileExtension(fileName: String): String {
        return fileName.substringAfterLast('.', "")
    }

    fun getFileNameWithoutExtension(fileName: String): String {
        return fileName.substringBeforeLast('.')
    }

    fun generateUniqueFileName(baseName: String, extension: String, existingNames: Set<String>): String {
        var fileName = "$baseName.$extension"
        var counter = 1
        while (existingNames.contains(fileName)) {
            fileName = "${baseName}_$counter.$extension"
            counter++
        }
        return fileName
    }
}
