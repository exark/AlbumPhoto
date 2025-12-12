package com.galleryvault.domain.usecase

import com.galleryvault.domain.model.MediaGroup
import com.galleryvault.domain.model.MediaItem
import com.galleryvault.domain.repository.FavoriteRepository
import com.galleryvault.domain.repository.MediaRepository
import com.galleryvault.core.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetTimelineMediaUseCase @Inject constructor(
    private val mediaRepository: MediaRepository,
    private val favoriteRepository: FavoriteRepository
) {
    operator fun invoke(): Flow<List<MediaItem>> {
        return combine(
            mediaRepository.getTimelineMedia(),
            favoriteRepository.getFavorites()
        ) { media, favorites ->
            val favoriteIds = favorites.map { it.id }.toSet()
            media.map { item ->
                item.copy(isFavorite = favoriteIds.contains(item.id))
            }
        }
    }

    fun invokeGrouped(): Flow<List<MediaGroup>> {
        return combine(
            mediaRepository.getTimelineMedia(),
            favoriteRepository.getFavorites()
        ) { media, favorites ->
            val favoriteIds = favorites.map { it.id }.toSet()
            val mediaWithFavorites = media.map { item ->
                item.copy(isFavorite = favoriteIds.contains(item.id))
            }
            groupMediaByDate(mediaWithFavorites)
        }
    }

    private fun groupMediaByDate(media: List<MediaItem>): List<MediaGroup> {
        return media
            .groupBy { DateUtils.getStartOfDay(it.displayDate) }
            .map { (timestamp, items) ->
                MediaGroup(
                    dateLabel = DateUtils.formatDate(timestamp),
                    timestamp = timestamp,
                    items = items.sortedByDescending { it.displayDate }
                )
            }
            .sortedByDescending { it.timestamp }
    }
}
