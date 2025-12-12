package com.galleryvault.domain.usecase

import com.galleryvault.domain.repository.SecurityRepository
import javax.inject.Inject

class VerifyPinUseCase @Inject constructor(
    private val securityRepository: SecurityRepository
) {
    suspend operator fun invoke(pin: String): Boolean {
        return securityRepository.verifyPin(pin)
    }

    fun hasPin(): Boolean {
        return securityRepository.hasPin()
    }

    suspend fun setPin(pin: String): Boolean {
        return securityRepository.setPin(pin)
    }

    suspend fun removePin(): Boolean {
        return securityRepository.removePin()
    }

    fun isBiometricAvailable(): Boolean {
        return securityRepository.isBiometricAvailable()
    }
}
