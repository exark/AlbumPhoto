package com.galleryvault.presentation.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galleryvault.domain.model.DarkMode
import com.galleryvault.domain.model.Settings
import com.galleryvault.domain.repository.SettingsRepository
import com.galleryvault.domain.repository.TrashRepository
import com.galleryvault.domain.usecase.VerifyPinUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val trashRepository: TrashRepository,
    private val verifyPinUseCase: VerifyPinUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            settingsRepository.getSettings().collect { settings ->
                _uiState.update { 
                    it.copy(
                        settings = settings,
                        hasPin = verifyPinUseCase.hasPin(),
                        isBiometricAvailable = verifyPinUseCase.isBiometricAvailable()
                    ) 
                }
            }
        }
    }

    fun setTrashFolder(uri: Uri) {
        viewModelScope.launch {
            trashRepository.setTrashFolderUri(uri)
            settingsRepository.updateTrashFolderUri(uri.toString())
        }
    }

    fun updateTrashAutoCleanup(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateTrashAutoCleanup(enabled)
        }
    }

    fun updateTrashCleanupDays(days: Int) {
        viewModelScope.launch {
            settingsRepository.updateTrashCleanupDays(days)
        }
    }

    fun updateGridColumnCount(count: Int) {
        viewModelScope.launch {
            settingsRepository.updateGridColumnCount(count)
        }
    }

    fun updateDarkMode(mode: DarkMode) {
        viewModelScope.launch {
            settingsRepository.updateDarkMode(mode)
        }
    }

    fun updateBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateBiometricEnabled(enabled)
        }
    }

    fun setPin(pin: String) {
        viewModelScope.launch {
            val success = verifyPinUseCase.setPin(pin)
            if (success) {
                _uiState.update { it.copy(hasPin = true) }
            }
        }
    }

    fun removePin() {
        viewModelScope.launch {
            val success = verifyPinUseCase.removePin()
            if (success) {
                _uiState.update { it.copy(hasPin = false) }
            }
        }
    }

    fun showSetPinDialog() {
        _uiState.update { it.copy(showSetPinDialog = true) }
    }

    fun hideSetPinDialog() {
        _uiState.update { it.copy(showSetPinDialog = false) }
    }

    fun showRemovePinDialog() {
        _uiState.update { it.copy(showRemovePinDialog = true) }
    }

    fun hideRemovePinDialog() {
        _uiState.update { it.copy(showRemovePinDialog = false) }
    }
}

data class SettingsUiState(
    val settings: Settings = Settings(),
    val hasPin: Boolean = false,
    val isBiometricAvailable: Boolean = false,
    val showSetPinDialog: Boolean = false,
    val showRemovePinDialog: Boolean = false
)
