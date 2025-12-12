package com.galleryvault.ui.screens.settings

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.galleryvault.domain.model.DarkMode
import com.galleryvault.presentation.settings.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateToTrash: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDarkModeDialog by remember { mutableStateOf(false) }
    var showCleanupDaysDialog by remember { mutableStateOf(false) }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let { viewModel.setTrashFolder(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            SettingsSection(title = "Appearance") {
                ListItem(
                    headlineContent = { Text("Theme") },
                    supportingContent = { Text(uiState.settings.darkMode.displayName) },
                    leadingContent = {
                        Icon(Icons.Filled.Palette, contentDescription = null)
                    },
                    trailingContent = {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    },
                    modifier = Modifier.clickable { showDarkModeDialog = true }
                )

                ListItem(
                    headlineContent = { Text("Grid columns: ${uiState.settings.gridColumnCount}") },
                    supportingContent = {
                        Slider(
                            value = uiState.settings.gridColumnCount.toFloat(),
                            onValueChange = { viewModel.updateGridColumnCount(it.toInt()) },
                            valueRange = 2f..5f,
                            steps = 2
                        )
                    }
                )
            }

            HorizontalDivider()

            SettingsSection(title = "Trash") {
                ListItem(
                    headlineContent = { Text("Trash folder") },
                    supportingContent = { 
                        Text(
                            if (uiState.settings.trashFolderUri != null) "Configured" 
                            else "Not set"
                        ) 
                    },
                    leadingContent = {
                        Icon(Icons.Filled.Folder, contentDescription = null)
                    },
                    trailingContent = {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    },
                    modifier = Modifier.clickable { 
                        folderPickerLauncher.launch(null) 
                    }
                )

                ListItem(
                    headlineContent = { Text("View Trash") },
                    leadingContent = {
                        Icon(Icons.Filled.Delete, contentDescription = null)
                    },
                    trailingContent = {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    },
                    modifier = Modifier.clickable { onNavigateToTrash() }
                )

                ListItem(
                    headlineContent = { Text("Auto-cleanup") },
                    supportingContent = { Text("Automatically delete items after ${uiState.settings.trashCleanupDays} days") },
                    trailingContent = {
                        Switch(
                            checked = uiState.settings.trashAutoCleanupEnabled,
                            onCheckedChange = { viewModel.updateTrashAutoCleanup(it) }
                        )
                    }
                )

                if (uiState.settings.trashAutoCleanupEnabled) {
                    ListItem(
                        headlineContent = { Text("Cleanup after ${uiState.settings.trashCleanupDays} days") },
                        modifier = Modifier.clickable { showCleanupDaysDialog = true }
                    )
                }
            }

            HorizontalDivider()

            SettingsSection(title = "Security") {
                ListItem(
                    headlineContent = { Text("PIN Lock") },
                    supportingContent = { 
                        Text(if (uiState.hasPin) "Enabled" else "Disabled") 
                    },
                    leadingContent = {
                        Icon(Icons.Filled.Lock, contentDescription = null)
                    },
                    trailingContent = {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    },
                    modifier = Modifier.clickable {
                        if (uiState.hasPin) {
                            viewModel.showRemovePinDialog()
                        } else {
                            viewModel.showSetPinDialog()
                        }
                    }
                )

                if (uiState.isBiometricAvailable) {
                    ListItem(
                        headlineContent = { Text("Use Biometrics") },
                        supportingContent = { Text("Unlock with fingerprint or face") },
                        leadingContent = {
                            Icon(Icons.Filled.Fingerprint, contentDescription = null)
                        },
                        trailingContent = {
                            Switch(
                                checked = uiState.settings.biometricEnabled,
                                onCheckedChange = { viewModel.updateBiometricEnabled(it) }
                            )
                        }
                    )
                }
            }
        }
    }

    if (showDarkModeDialog) {
        DarkModeDialog(
            currentMode = uiState.settings.darkMode,
            onModeSelected = { 
                viewModel.updateDarkMode(it)
                showDarkModeDialog = false
            },
            onDismiss = { showDarkModeDialog = false }
        )
    }

    if (showCleanupDaysDialog) {
        CleanupDaysDialog(
            currentDays = uiState.settings.trashCleanupDays,
            onDaysSelected = { 
                viewModel.updateTrashCleanupDays(it)
                showCleanupDaysDialog = false
            },
            onDismiss = { showCleanupDaysDialog = false }
        )
    }

    if (uiState.showSetPinDialog) {
        SetPinDialog(
            onPinSet = { pin ->
                viewModel.setPin(pin)
                viewModel.hideSetPinDialog()
            },
            onDismiss = { viewModel.hideSetPinDialog() }
        )
    }

    if (uiState.showRemovePinDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.hideRemovePinDialog() },
            title = { Text("Remove PIN") },
            text = { Text("Are you sure you want to remove the PIN lock?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removePin()
                    viewModel.hideRemovePinDialog()
                }) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.hideRemovePinDialog() }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        content()
    }
}

@Composable
fun DarkModeDialog(
    currentMode: DarkMode,
    onModeSelected: (DarkMode) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Theme") },
        text = {
            Column {
                DarkMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onModeSelected(mode) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.material3.RadioButton(
                            selected = mode == currentMode,
                            onClick = { onModeSelected(mode) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(mode.displayName)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CleanupDaysDialog(
    currentDays: Int,
    onDaysSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val options = listOf(7, 14, 30, 60, 90)
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Auto-cleanup period") },
        text = {
            Column {
                options.forEach { days ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDaysSelected(days) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.material3.RadioButton(
                            selected = days == currentDays,
                            onClick = { onDaysSelected(days) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("$days days")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun SetPinDialog(
    onPinSet: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set PIN") },
        text = {
            Column {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4) pin = it },
                    label = { Text("Enter PIN (4 digits)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { if (it.length <= 4) confirmPin = it },
                    label = { Text("Confirm PIN") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                when {
                    pin.length != 4 -> error = "PIN must be 4 digits"
                    pin != confirmPin -> error = "PINs don't match"
                    else -> onPinSet(pin)
                }
            }) {
                Text("Set")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

val DarkMode.displayName: String
    get() = when (this) {
        DarkMode.LIGHT -> "Light"
        DarkMode.DARK -> "Dark"
        DarkMode.SYSTEM -> "System default"
    }
