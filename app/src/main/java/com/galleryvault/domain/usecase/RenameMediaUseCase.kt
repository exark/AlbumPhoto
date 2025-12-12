package com.galleryvault.domain.usecase

import com.galleryvault.domain.model.MediaItem
import com.galleryvault.domain.repository.MediaRepository
import javax.inject.Inject

class RenameMediaUseCase @Inject constructor(
    private val mediaRepository: MediaRepository
) {
    suspend operator fun invoke(mediaItem: MediaItem, newName: String): Boolean {
        if (newName.isBlank()) return false
        return mediaRepository.renameMedia(mediaItem, newName)
    }
}
