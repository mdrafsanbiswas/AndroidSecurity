package com.mdrafsanbiswas.androidsecurity.feature.aes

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
fun AesScreen(
    uiState: StateFlow<AesUiState>,
    onBack: () -> Unit,
    onInputChanged: (String) -> Unit,
    onEncryptClick: () -> Unit,
    onDecryptClick: () -> Unit
) {
    val state by uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AES-256 Encryption") },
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
                text = "Uses Android Keystore + AES/GCM/NoPadding with random IV per encryption.",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = state.inputText,
                onValueChange = onInputChanged,
                label = { Text("Plaintext") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = onEncryptClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.status != UiStatus.Loading
            ) {
                Text("Encrypt")
            }

            Button(
                onClick = onDecryptClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.status != UiStatus.Loading
            ) {
                Text("Decrypt")
            }

            if (state.status == UiStatus.Loading) {
                CircularProgressIndicator()
            }

            if (state.encryptedPayload.isNotBlank()) {
                Text("Encrypted Payload", style = MaterialTheme.typography.titleMedium)
                Text(state.encryptedPayload, style = MaterialTheme.typography.bodySmall)
            }

            if (state.decryptedText.isNotBlank()) {
                Text("Decrypted Output", style = MaterialTheme.typography.titleMedium)
                Text(state.decryptedText)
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
