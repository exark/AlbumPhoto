package com.galleryvault.domain.usecase

import com.galleryvault.domain.model.MediaItem
import com.galleryvault.domain.repository.TrashRepository
import javax.inject.Inject

class AddToTrashUseCase @Inject constructor(
    private val trashRepository: TrashRepository
) {
    suspend operator fun invoke(mediaItems: List<MediaItem>): Boolean {
        if (!trashRepository.hasTrashFolder()) {
            return false
        }
        return trashRepository.moveToTrash(mediaItems)
    }

    fun hasTrashFolder(): Boolean {
        return trashRepository.hasTrashFolder()
    }
}
