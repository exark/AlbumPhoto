package com.galleryvault.domain.usecase

import com.galleryvault.domain.model.TrashItem
import com.galleryvault.domain.repository.TrashRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTrashItemsUseCase @Inject constructor(
    private val trashRepository: TrashRepository
) {
    operator fun invoke(): Flow<List<TrashItem>> {
        return trashRepository.getTrashItems()
    }

    fun hasTrashFolder(): Boolean {
        return trashRepository.hasTrashFolder()
    }
}
