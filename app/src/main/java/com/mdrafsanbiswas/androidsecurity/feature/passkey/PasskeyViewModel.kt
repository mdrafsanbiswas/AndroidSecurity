package com.mdrafsanbiswas.androidsecurity.feature.passkey

import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mdrafsanbiswas.androidsecurity.core.ui.UiStatus
import com.mdrafsanbiswas.androidsecurity.domain.model.passkey.PasskeyAuthResult
import com.mdrafsanbiswas.androidsecurity.domain.usecase.passkey.AuthenticateWithPasskeyUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class PasskeyViewModel @Inject constructor(
    private val authenticateWithPasskeyUseCase: AuthenticateWithPasskeyUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PasskeyUiState())
    val uiState: StateFlow<PasskeyUiState> = _uiState.asStateFlow()

    fun onUseMockChanged(enabled: Boolean) {
        _uiState.update {
            it.copy(
                useMock = enabled,
                status = UiStatus.Idle,
                message = if (enabled) {
                    "Mock mode: no backend required."
                } else {
                    "Real mode: uses Credential Manager and requires valid server challenge."
                }
            )
        }
    }

    fun authenticate(activity: ComponentActivity?) {
        viewModelScope.launch {
            _uiState.update { it.copy(status = UiStatus.Loading, message = "Starting passkey flow...") }

            when (val result = authenticateWithPasskeyUseCase(activity, _uiState.value.useMock)) {
                is PasskeyAuthResult.Success -> {
                    _uiState.update {
                        it.copy(
                            status = UiStatus.Success,
                            responsePreview = "Source: ${result.source}\n${result.responsePreview}",
                            message = "Passkey authentication completed."
                        )
                    }
                }

                is PasskeyAuthResult.Error -> {
                    _uiState.update {
                        it.copy(
                            status = UiStatus.Error,
                            message = result.reason
                        )
                    }
                }
            }
        }
    }
}
