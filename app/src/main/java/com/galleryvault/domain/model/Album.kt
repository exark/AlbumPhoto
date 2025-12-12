package com.galleryvault.domain.model

import android.net.Uri

data class Album(
    val id: String,
    val name: String,
    val coverUri: Uri?,
    val mediaCount: Int,
    val lastModified: Long,
    val isLocked: Boolean = false,
    val path: String = ""
) {
    val isHidden: Boolean
        get() = name.startsWith(".")

    companion object {
        val EMPTY = Album(
            id = "",
            name = "",
            coverUri = null,
            mediaCount = 0,
            lastModified = 0
        )
    }
}
