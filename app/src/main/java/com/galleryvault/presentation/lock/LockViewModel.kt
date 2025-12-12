package com.galleryvault.presentation.lock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galleryvault.domain.usecase.VerifyPinUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LockViewModel @Inject constructor(
    private val verifyPinUseCase: VerifyPinUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LockUiState())
    val uiState: StateFlow<LockUiState> = _uiState.asStateFlow()

    init {
        checkBiometric()
    }

    private fun checkBiometric() {
        _uiState.update { 
            it.copy(
                isBiometricAvailable = verifyPinUseCase.isBiometricAvailable(),
                hasPin = verifyPinUseCase.hasPin()
            ) 
        }
    }

    fun verifyPin(pin: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            val isValid = verifyPinUseCase(pin)
            
            _uiState.update { 
                it.copy(
                    isLoading = false,
                    isUnlocked = isValid,
                    error = if (!isValid) "Incorrect PIN" else null,
                    attempts = if (!isValid) it.attempts + 1 else 0
                ) 
            }
        }
    }

    fun onBiometricSuccess() {
        _uiState.update { it.copy(isUnlocked = true) }
    }

    fun onBiometricError(message: String) {
        _uiState.update { it.copy(error = message, showPinInput = true) }
    }

    fun showPinInput() {
        _uiState.update { it.copy(showPinInput = true) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun updatePin(pin: String) {
        _uiState.update { it.copy(enteredPin = pin) }
    }

    fun clearPin() {
        _uiState.update { it.copy(enteredPin = "") }
    }
}

data class LockUiState(
    val isLoading: Boolean = false,
    val isUnlocked: Boolean = false,
    val isBiometricAvailable: Boolean = false,
    val hasPin: Boolean = false,
    val showPinInput: Boolean = false,
    val enteredPin: String = "",
    val attempts: Int = 0,
    val error: String? = null
) {
    val isLocked: Boolean
        get() = attempts >= MAX_ATTEMPTS

    companion object {
        const val MAX_ATTEMPTS = 5
        const val PIN_LENGTH = 4
    }
}
