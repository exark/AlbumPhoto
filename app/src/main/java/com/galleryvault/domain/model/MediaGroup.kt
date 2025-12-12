package com.galleryvault.domain.model

data class MediaGroup(
    val dateLabel: String,
    val timestamp: Long,
    val items: List<MediaItem>
)
