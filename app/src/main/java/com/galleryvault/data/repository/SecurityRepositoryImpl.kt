package com.galleryvault.data.repository

import com.galleryvault.core.security.BiometricHelper
import com.galleryvault.core.security.SecurityHelper
import com.galleryvault.domain.repository.SecurityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecurityRepositoryImpl @Inject constructor(
    private val securityHelper: SecurityHelper,
    private val biometricHelper: BiometricHelper
) : SecurityRepository {

    private val _lockedAlbums = MutableStateFlow(securityHelper.getLockedAlbums())

    override fun hasPin(): Boolean {
        return securityHelper.hasPin()
    }

    override suspend fun setPin(pin: String): Boolean {
        return securityHelper.setPin(pin)
    }

    override suspend fun verifyPin(pin: String): Boolean {
        return securityHelper.verifyPin(pin)
    }

    override suspend fun removePin(): Boolean {
        return securityHelper.removePin()
    }

    override fun getLockedAlbums(): Flow<Set<String>> {
        return _lockedAlbums.asStateFlow()
    }

    override suspend fun lockAlbum(albumId: String) {
        securityHelper.lockAlbum(albumId)
        _lockedAlbums.value = securityHelper.getLockedAlbums()
    }

    override suspend fun unlockAlbum(albumId: String) {
        securityHelper.unlockAlbum(albumId)
        _lockedAlbums.value = securityHelper.getLockedAlbums()
    }

    override suspend fun isAlbumLocked(albumId: String): Boolean {
        return securityHelper.isAlbumLocked(albumId)
    }

    override fun isBiometricAvailable(): Boolean {
        return biometricHelper.isBiometricAvailable()
    }
}
