package com.galleryvault.domain.usecase

import com.galleryvault.domain.model.TrashItem
import com.galleryvault.domain.repository.TrashRepository
import javax.inject.Inject

class RestoreFromTrashUseCase @Inject constructor(
    private val trashRepository: TrashRepository
) {
    suspend operator fun invoke(trashItems: List<TrashItem>): Boolean {
        return trashRepository.restoreFromTrash(trashItems)
    }

    suspend fun deletePermanently(trashItems: List<TrashItem>): Boolean {
        return trashRepository.deletePermanently(trashItems)
    }

    suspend fun emptyTrash(): Boolean {
        return trashRepository.emptyTrash()
    }
}
