package com.galleryvault.domain.usecase

import android.net.Uri
import com.galleryvault.domain.model.MediaItem
import com.galleryvault.domain.repository.MediaRepository
import javax.inject.Inject

class MoveMediaUseCase @Inject constructor(
    private val mediaRepository: MediaRepository
) {
    suspend operator fun invoke(mediaItems: List<MediaItem>, destinationUri: Uri): Boolean {
        return mediaRepository.moveMedia(mediaItems, destinationUri)
    }
}
