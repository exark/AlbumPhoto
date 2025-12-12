package com.galleryvault.domain.usecase

import com.galleryvault.domain.model.MediaItem
import com.galleryvault.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFavoritesUseCase @Inject constructor(
    private val favoriteRepository: FavoriteRepository
) {
    operator fun invoke(): Flow<List<MediaItem>> {
        return favoriteRepository.getFavorites()
    }
}
