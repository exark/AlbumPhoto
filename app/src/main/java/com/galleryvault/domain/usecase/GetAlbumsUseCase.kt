package com.galleryvault.domain.usecase

import com.galleryvault.domain.model.Album
import com.galleryvault.domain.repository.MediaRepository
import com.galleryvault.domain.repository.SecurityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetAlbumsUseCase @Inject constructor(
    private val mediaRepository: MediaRepository,
    private val securityRepository: SecurityRepository
) {
    operator fun invoke(): Flow<List<Album>> {
        return combine(
            mediaRepository.getAlbums(),
            securityRepository.getLockedAlbums()
        ) { albums, lockedIds ->
            albums
                .filter { !it.isHidden && it.mediaCount > 0 }
                .map { album ->
                    album.copy(isLocked = lockedIds.contains(album.id))
                }
                .sortedByDescending { it.lastModified }
        }
    }
}
