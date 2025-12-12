package com.galleryvault.domain.usecase

import com.galleryvault.domain.repository.SecurityRepository
import javax.inject.Inject

class LockAlbumUseCase @Inject constructor(
    private val securityRepository: SecurityRepository
) {
    suspend operator fun invoke(albumId: String, lock: Boolean) {
        if (lock) {
            securityRepository.lockAlbum(albumId)
        } else {
            securityRepository.unlockAlbum(albumId)
        }
    }

    suspend fun isLocked(albumId: String): Boolean {
        return securityRepository.isAlbumLocked(albumId)
    }
}
