package com.galleryvault.ui.navigation

import kotlinx.serialization.Serializable

sealed interface NavRoute {
    @Serializable
    data object Timeline : NavRoute
    
    @Serializable
    data object Albums : NavRoute
    
    @Serializable
    data object Favorites : NavRoute
    
    @Serializable
    data object Settings : NavRoute
    
    @Serializable
    data object Trash : NavRoute
    
    @Serializable
    data class AlbumDetail(
        val albumId: String,
        val albumName: String
    ) : NavRoute
    
    @Serializable
    data class Viewer(
        val mediaId: Long,
        val albumId: String? = null
    ) : NavRoute
    
    @Serializable
    data class Lock(
        val albumId: String,
        val albumName: String
    ) : NavRoute
}
