package com.galleryvault.domain.repository

import kotlinx.coroutines.flow.Flow

interface SecurityRepository {
    fun hasPin(): Boolean
    
    suspend fun setPin(pin: String): Boolean
    
    suspend fun verifyPin(pin: String): Boolean
    
    suspend fun removePin(): Boolean
    
    fun getLockedAlbums(): Flow<Set<String>>
    
    suspend fun lockAlbum(albumId: String)
    
    suspend fun unlockAlbum(albumId: String)
    
    suspend fun isAlbumLocked(albumId: String): Boolean
    
    fun isBiometricAvailable(): Boolean
}
