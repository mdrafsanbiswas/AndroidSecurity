package com.mdrafsanbiswas.androidsecurity.feature.biometric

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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.mdrafsanbiswas.androidsecurity.core.ui.UiStatus
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun BiometricScreen(
    uiState: StateFlow<BiometricUiState>,
    events: SharedFlow<BiometricUiEvent>,
    onBack: () -> Unit,
    onAuthenticateClick: () -> Unit,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onAuthFailed: () -> Unit
) {
    val state by uiState.collectAsState()
    val context = LocalContext.current
    val activity = context.findFragmentActivity()

    LaunchedEffect(events, activity) {
        events.collect { event ->
            when (event) {
                BiometricUiEvent.RequestPrompt -> {
                    if (activity == null) {
                        onAuthError("Unable to launch biometric prompt in current context.")
                    } else {
                        launchBiometricPrompt(
                            activity = activity,
                            onSuccess = onAuthSuccess,
                            onError = onAuthError,
                            onFailure = onAuthFailed
                        )
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Biometric Authentication") },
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
                text = "Authenticate via Android BiometricPrompt before revealing protected output.",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Availability: ${state.availability}",
                style = MaterialTheme.typography.bodyLarge
            )

            Button(
                onClick = onAuthenticateClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.status != UiStatus.Loading
            ) {
                Text("Authenticate Before Protected Action")
            }

            if (state.status == UiStatus.Loading) {
                CircularProgressIndicator()
            }

            if (state.protectedResult.isNotBlank()) {
                Text("Protected Output", style = MaterialTheme.typography.titleMedium)
                Text(state.protectedResult)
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
