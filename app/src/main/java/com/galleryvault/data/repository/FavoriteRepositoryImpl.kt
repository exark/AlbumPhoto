package com.galleryvault.data.repository

import com.galleryvault.data.datasource.MediaStoreDataSource
import com.galleryvault.data.local.dao.FavoriteDao
import com.galleryvault.data.local.entity.FavoriteEntity
import com.galleryvault.domain.model.MediaItem
import com.galleryvault.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoriteRepositoryImpl @Inject constructor(
    private val favoriteDao: FavoriteDao,
    private val mediaStoreDataSource: MediaStoreDataSource
) : FavoriteRepository {

    override fun getFavorites(): Flow<List<MediaItem>> {
        return favoriteDao.getAllFavoriteIds().map { favoriteIds ->
            favoriteIds.mapNotNull { id ->
                mediaStoreDataSource.getMediaById(id)?.copy(isFavorite = true)
            }
        }
    }

    override fun isFavorite(mediaId: Long): Flow<Boolean> {
        return favoriteDao.isFavorite(mediaId)
    }

    override suspend fun addToFavorites(mediaId: Long) {
        favoriteDao.insert(FavoriteEntity(mediaId = mediaId))
    }

    override suspend fun removeFromFavorites(mediaId: Long) {
        favoriteDao.delete(mediaId)
    }

    override suspend fun toggleFavorite(mediaId: Long) {
        val isFavorite = favoriteDao.isFavoriteSync(mediaId)
        if (isFavorite) {
            removeFromFavorites(mediaId)
        } else {
            addToFavorites(mediaId)
        }
    }

    override suspend fun getFavoriteIds(): Set<Long> {
        return favoriteDao.getFavoriteIdsSync().toSet()
    }
}
