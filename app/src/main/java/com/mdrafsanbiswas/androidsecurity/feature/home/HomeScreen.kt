package com.mdrafsanbiswas.androidsecurity.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun HomeScreen(
    onAesClick: () -> Unit,
    onAsymmetricClick: () -> Unit,
    onBiometricClick: () -> Unit,
    onPasskeyClick: () -> Unit,
    onSecureStorageClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fintech Security Lab") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Experiment with secure, defensive Android patterns for common fintech capabilities.",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            HomeNavButton("1. AES-256 Encryption", onAesClick)
            HomeNavButton("2. Asymmetric Encryption", onAsymmetricClick)
            HomeNavButton("3. Biometric Authentication", onBiometricClick)
            HomeNavButton("4. Passkey Authentication", onPasskeyClick)
            HomeNavButton("5. Secure Storage / Security Check", onSecureStorageClick)
        }
    }
}

@Composable
private fun HomeNavButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = 14.dp)
    ) {
        Text(text = label)
    }
}
