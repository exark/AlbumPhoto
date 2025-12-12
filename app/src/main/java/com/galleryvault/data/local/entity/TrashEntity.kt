package com.galleryvault.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.galleryvault.domain.model.TrashItem

@Entity(tableName = "trash")
data class TrashEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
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
    fun toTrashItem(): TrashItem {
        return TrashItem(
            id = id,
            originalUri = originalUri,
            trashUri = trashUri,
            originalPath = originalPath,
            name = name,
            mimeType = mimeType,
            size = size,
            dateDeleted = dateDeleted,
            dateTaken = dateTaken,
            width = width,
            height = height,
            duration = duration
        )
    }

    companion object {
        fun fromTrashItem(item: TrashItem): TrashEntity {
            return TrashEntity(
                id = item.id,
                originalUri = item.originalUri,
                trashUri = item.trashUri,
                originalPath = item.originalPath,
                name = item.name,
                mimeType = item.mimeType,
                size = item.size,
                dateDeleted = item.dateDeleted,
                dateTaken = item.dateTaken,
                width = item.width,
                height = item.height,
                duration = item.duration
            )
        }
    }
}
