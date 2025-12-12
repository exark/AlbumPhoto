package com.galleryvault.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.galleryvault.data.local.dao.FavoriteDao
import com.galleryvault.data.local.dao.TrashDao
import com.galleryvault.data.local.entity.FavoriteEntity
import com.galleryvault.data.local.entity.TrashEntity

@Database(
    entities = [
        FavoriteEntity::class,
        TrashEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class GalleryDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun trashDao(): TrashDao

    companion object {
        const val DATABASE_NAME = "gallery_vault_database"
    }
}
