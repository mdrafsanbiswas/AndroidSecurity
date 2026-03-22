package com.mdrafsanbiswas.androidsecurity.feature.passkey

import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.mdrafsanbiswas.androidsecurity.core.ui.UiStatus
import kotlinx.coroutines.flow.StateFlow

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun PasskeyScreen(
    uiState: StateFlow<PasskeyUiState>,
    onBack: () -> Unit,
    onUseMockChanged: (Boolean) -> Unit,
    onAuthenticateClick: (ComponentActivity?) -> Unit
) {
    val state by uiState.collectAsState()
    val activity = LocalContext.current.findActivity()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Passkey Authentication") },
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
                text = "Credential Manager passkey sign-in requires backend-generated WebAuthn challenge. " +
                    "Use mock mode for local architecture testing.",
                style = MaterialTheme.typography.bodyMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Use mock flow")
                Switch(checked = state.useMock, onCheckedChange = onUseMockChanged)
            }

            Button(
                onClick = { onAuthenticateClick(activity) },
                modifier = Modifier.fillMaxWidth(),
                enabled = state.status != UiStatus.Loading
            ) {
                Text("Start Passkey Authentication")
            }

            if (state.status == UiStatus.Loading) {
                CircularProgressIndicator()
            }

            if (state.responsePreview.isNotBlank()) {
                Text("Response", style = MaterialTheme.typography.titleMedium)
                Text(state.responsePreview, style = MaterialTheme.typography.bodySmall)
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

private fun Context.findActivity(): ComponentActivity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is ComponentActivity) return current
        current = current.baseContext
    }
    return null
}
