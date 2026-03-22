package com.mdrafsanbiswas.androidsecurity.feature.securestorage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mdrafsanbiswas.androidsecurity.core.ui.UiStatus
import kotlinx.coroutines.flow.StateFlow

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun SecureStorageScreen(
    uiState: StateFlow<SecureStorageUiState>,
    onBack: () -> Unit,
    onInputChanged: (String) -> Unit,
    onSaveClick: () -> Unit,
    onReadClick: () -> Unit,
    onRunChecksClick: () -> Unit
) {
    val state by uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Secure Storage / Checks") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Store sensitive value using encrypted preferences and run app/device security posture checks.",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = state.inputValue,
                onValueChange = onInputChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Sensitive value") }
            )

            Button(
                onClick = onSaveClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.status != UiStatus.Loading
            ) {
                Text("Save Securely")
            }

            Button(
                onClick = onReadClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.status != UiStatus.Loading
            ) {
                Text("Read Secure Value")
            }

            Button(
                onClick = onRunChecksClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.status != UiStatus.Loading
            ) {
                Text("Run Security Checks")
            }

            if (state.status == UiStatus.Loading) {
                CircularProgressIndicator()
            }

            if (state.storedValue.isNotBlank()) {
                Text("Stored Value", style = MaterialTheme.typography.titleMedium)
                Text(state.storedValue)
            }

            if (state.securityReport.isNotBlank()) {
                Text("Security Report", style = MaterialTheme.typography.titleMedium)
                Text(state.securityReport, style = MaterialTheme.typography.bodySmall)
            }

            state.message?.let { message ->
                val color = if (state.status == UiStatus.Error) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }
                Text(text = message, color = color)
            }
        }
    }
}
