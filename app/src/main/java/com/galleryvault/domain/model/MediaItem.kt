package com.galleryvault.domain.model

import android.net.Uri

data class MediaItem(
    val id: Long,
    val uri: Uri,
    val name: String,
    val mimeType: String,
    val size: Long,
    val dateAdded: Long,
    val dateModified: Long,
    val dateTaken: Long,
    val width: Int,
    val height: Int,
    val duration: Long = 0,
    val bucketId: String,
    val bucketName: String,
    val path: String,
    val isFavorite: Boolean = false,
    val isSelected: Boolean = false
) {
    val isVideo: Boolean
        get() = mimeType.startsWith("video/")

    val isImage: Boolean
        get() = mimeType.startsWith("image/")

    val aspectRatio: Float
        get() = if (height > 0) width.toFloat() / height.toFloat() else 1f

    val displayDate: Long
        get() = if (dateTaken > 0) dateTaken else dateAdded

    companion object {
        val EMPTY = MediaItem(
            id = -1,
            uri = Uri.EMPTY,
            name = "",
            mimeType = "",
            size = 0,
            dateAdded = 0,
            dateModified = 0,
            dateTaken = 0,
            width = 0,
            height = 0,
            duration = 0,
            bucketId = "",
            bucketName = "",
            path = ""
        )
    }
}
