package com.galleryvault.domain.usecase

import com.galleryvault.domain.model.MediaItem
import com.galleryvault.domain.repository.FavoriteRepository
import com.galleryvault.domain.repository.MediaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetMediaByAlbumUseCase @Inject constructor(
    private val mediaRepository: MediaRepository,
    private val favoriteRepository: FavoriteRepository
) {
    operator fun invoke(albumId: String): Flow<List<MediaItem>> {
        return combine(
            mediaRepository.getMediaByAlbum(albumId),
            favoriteRepository.getFavorites()
        ) { media, favorites ->
            val favoriteIds = favorites.map { it.id }.toSet()
            media.map { item ->
                item.copy(isFavorite = favoriteIds.contains(item.id))
            }.sortedByDescending { it.displayDate }
        }
    }
}
