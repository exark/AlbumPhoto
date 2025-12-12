package com.galleryvault.ui.screens.lock

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.galleryvault.core.security.BiometricHelper
import com.galleryvault.presentation.lock.LockUiState
import com.galleryvault.presentation.lock.LockViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LockScreen(
    albumId: String,
    albumName: String,
    onUnlockSuccess: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: LockViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val biometricHelper = BiometricHelper(context)

    LaunchedEffect(uiState.isUnlocked) {
        if (uiState.isUnlocked) {
            onUnlockSuccess()
        }
    }

    LaunchedEffect(Unit) {
        if (uiState.isBiometricAvailable && !uiState.showPinInput) {
            showBiometricPrompt(
                activity = context as FragmentActivity,
                biometricHelper = biometricHelper,
                onSuccess = { viewModel.onBiometricSuccess() },
                onError = { message -> viewModel.onBiometricError(message) },
                onNegativeButtonClicked = { viewModel.showPinInput() }
            )
        }
    }

    LaunchedEffect(uiState.enteredPin) {
        if (uiState.enteredPin.length == LockUiState.PIN_LENGTH) {
            viewModel.verifyPin(uiState.enteredPin)
            viewModel.clearPin()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(albumName) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Enter PIN to unlock",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.error != null) {
                Text(
                    text = uiState.error!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            PinDots(
                enteredLength = uiState.enteredPin.length,
                totalLength = LockUiState.PIN_LENGTH
            )

            Spacer(modifier = Modifier.height(32.dp))

            PinKeypad(
                onNumberClick = { number ->
                    if (uiState.enteredPin.length < LockUiState.PIN_LENGTH) {
                        viewModel.updatePin(uiState.enteredPin + number)
                    }
                },
                onBackspaceClick = {
                    if (uiState.enteredPin.isNotEmpty()) {
                        viewModel.updatePin(uiState.enteredPin.dropLast(1))
                    }
                },
                onBiometricClick = if (uiState.isBiometricAvailable) {
                    {
                        showBiometricPrompt(
                            activity = context as FragmentActivity,
                            biometricHelper = biometricHelper,
                            onSuccess = { viewModel.onBiometricSuccess() },
                            onError = { message -> viewModel.onBiometricError(message) },
                            onNegativeButtonClicked = { viewModel.showPinInput() }
                        )
                    }
                } else null
            )

            if (uiState.isLocked) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Too many attempts. Try again later.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun PinDots(
    enteredLength: Int,
    totalLength: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        repeat(totalLength) { index ->
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(
                        if (index < enteredLength) MaterialTheme.colorScheme.primary
                        else Color.Transparent
                    )
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape
                    )
            )
        }
    }
}

@Composable
fun PinKeypad(
    onNumberClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    onBiometricClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9")
        ).forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                row.forEach { number ->
                    KeypadButton(
                        content = { Text(number, style = MaterialTheme.typography.headlineMedium) },
                        onClick = { onNumberClick(number) }
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            if (onBiometricClick != null) {
                KeypadButton(
                    content = {
                        Icon(
                            imageVector = Icons.Filled.Fingerprint,
                            contentDescription = "Biometric",
                            modifier = Modifier.size(32.dp)
                        )
                    },
                    onClick = onBiometricClick
                )
            } else {
                Spacer(modifier = Modifier.size(72.dp))
            }

            KeypadButton(
                content = { Text("0", style = MaterialTheme.typography.headlineMedium) },
                onClick = { onNumberClick("0") }
            )

            KeypadButton(
                content = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = "Backspace",
                        modifier = Modifier.size(28.dp)
                    )
                },
                onClick = onBackspaceClick
            )
        }
    }
}

@Composable
fun KeypadButton(
    content: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

private fun showBiometricPrompt(
    activity: FragmentActivity,
    biometricHelper: BiometricHelper,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    onNegativeButtonClicked: () -> Unit
) {
    biometricHelper.showBiometricPrompt(
        activity = activity,
        title = "Unlock Album",
        subtitle = "Use your fingerprint or face to unlock",
        negativeButtonText = "Use PIN",
        onSuccess = onSuccess,
        onError = { _, message -> onError(message) },
        onFailed = { },
        onNegativeButtonClicked = onNegativeButtonClicked
    )
}
