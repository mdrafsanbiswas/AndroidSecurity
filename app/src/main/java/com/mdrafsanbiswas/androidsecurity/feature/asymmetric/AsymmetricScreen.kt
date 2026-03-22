package com.mdrafsanbiswas.androidsecurity.feature.asymmetric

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
fun AsymmetricScreen(
    uiState: StateFlow<AsymmetricUiState>,
    onBack: () -> Unit,
    onInputChanged: (String) -> Unit,
    onGenerateKeysClick: () -> Unit,
    onEncryptDecryptClick: () -> Unit,
    onSignVerifyClick: () -> Unit
) {
    val state by uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Asymmetric Encryption") },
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
                text = "Demonstrates RSA key generation, OAEP encryption/decryption, and SHA256withRSA signatures.",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = state.inputText,
                onValueChange = onInputChanged,
                label = { Text("Payload") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = onGenerateKeysClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.status != UiStatus.Loading
            ) {
                Text("Generate / Ensure Key Pair")
            }

            Button(
                onClick = onEncryptDecryptClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.status != UiStatus.Loading
            ) {
                Text("Encrypt + Decrypt")
            }

            Button(
                onClick = onSignVerifyClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.status != UiStatus.Loading
            ) {
                Text("Sign + Verify")
            }

            if (state.status == UiStatus.Loading) {
                CircularProgressIndicator()
            }

            Text(
                text = if (state.keysGenerated) "Key pair status: Ready" else "Key pair status: Not initialized",
                style = MaterialTheme.typography.bodyMedium
            )

            if (state.cipherText.isNotBlank()) {
                Text("Ciphertext (Base64)", style = MaterialTheme.typography.titleMedium)
                Text(state.cipherText, style = MaterialTheme.typography.bodySmall)
            }

            if (state.decryptedText.isNotBlank()) {
                Text("Decrypted Text", style = MaterialTheme.typography.titleMedium)
                Text(state.decryptedText)
            }

            if (state.signature.isNotBlank()) {
                Text("Signature (Base64)", style = MaterialTheme.typography.titleMedium)
                Text(state.signature, style = MaterialTheme.typography.bodySmall)
            }

            state.signatureVerified?.let {
                Text(
                    text = if (it) "Signature verified" else "Signature verification failed",
                    color = if (it) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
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
