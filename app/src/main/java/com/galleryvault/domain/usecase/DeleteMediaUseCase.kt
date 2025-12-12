package com.galleryvault.domain.usecase

import com.galleryvault.domain.model.MediaItem
import com.galleryvault.domain.repository.MediaRepository
import com.galleryvault.domain.repository.TrashRepository
import javax.inject.Inject

class DeleteMediaUseCase @Inject constructor(
    private val mediaRepository: MediaRepository,
    private val trashRepository: TrashRepository
) {
    suspend operator fun invoke(mediaItems: List<MediaItem>, moveToTrash: Boolean = true): Boolean {
        return if (moveToTrash && trashRepository.hasTrashFolder()) {
            trashRepository.moveToTrash(mediaItems)
        } else {
            mediaRepository.deleteMedia(mediaItems)
        }
    }

    suspend fun deletePermanently(mediaItems: List<MediaItem>): Boolean {
        return mediaRepository.deleteMedia(mediaItems)
    }
}
