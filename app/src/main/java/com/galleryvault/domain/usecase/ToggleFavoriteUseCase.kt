package com.galleryvault.domain.usecase

import com.galleryvault.domain.repository.FavoriteRepository
import javax.inject.Inject

class ToggleFavoriteUseCase @Inject constructor(
    private val favoriteRepository: FavoriteRepository
) {
    suspend operator fun invoke(mediaId: Long) {
        favoriteRepository.toggleFavorite(mediaId)
    }

    suspend fun addToFavorites(mediaId: Long) {
        favoriteRepository.addToFavorites(mediaId)
    }

    suspend fun removeFromFavorites(mediaId: Long) {
        favoriteRepository.removeFromFavorites(mediaId)
    }

    suspend fun addMultipleToFavorites(mediaIds: List<Long>) {
        mediaIds.forEach { favoriteRepository.addToFavorites(it) }
    }

    suspend fun removeMultipleFromFavorites(mediaIds: List<Long>) {
        mediaIds.forEach { favoriteRepository.removeFromFavorites(it) }
    }
}
