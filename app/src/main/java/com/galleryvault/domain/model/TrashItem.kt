package com.galleryvault.domain.model

import android.net.Uri

data class TrashItem(
    val id: Long,
    val originalUri: String,
    val trashUri: String,
    val originalPath: String,
    val name: String,
    val mimeType: String,
    val size: Long,
    val dateDeleted: Long,
    val dateTaken: Long,
    val width: Int,
    val height: Int,
    val duration: Long = 0
) {
    val isVideo: Boolean
        get() = mimeType.startsWith("video/")

    val isImage: Boolean
        get() = mimeType.startsWith("image/")

    val trashUriParsed: Uri
        get() = Uri.parse(trashUri)

    val daysUntilDeletion: Int
        get() {
            val now = System.currentTimeMillis()
            val elapsed = now - dateDeleted
            val daysElapsed = (elapsed / (1000 * 60 * 60 * 24)).toInt()
            return maxOf(0, 30 - daysElapsed)
        }
}
