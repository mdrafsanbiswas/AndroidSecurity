package com.mdrafsanbiswas.androidsecurity.feature.biometric

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mdrafsanbiswas.androidsecurity.core.ui.UiStatus
import com.mdrafsanbiswas.androidsecurity.domain.model.biometric.BiometricAvailability
import com.mdrafsanbiswas.androidsecurity.domain.usecase.biometric.GetBiometricAvailabilityUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class BiometricViewModel @Inject constructor(
    private val getBiometricAvailabilityUseCase: GetBiometricAvailabilityUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(BiometricUiState())
    val uiState: StateFlow<BiometricUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<BiometricUiEvent>()
    val events: SharedFlow<BiometricUiEvent> = _events.asSharedFlow()

    init {
        refreshAvailability()
    }

    fun requestAuthentication() {
        if (_uiState.value.availability != BiometricAvailability.Available) {
            _uiState.update {
                it.copy(
                    status = UiStatus.Error,
                    message = "Biometric auth unavailable. Enroll biometrics in device settings."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    status = UiStatus.Loading,
                    message = "Awaiting biometric verification..."
                )
            }
            _events.emit(BiometricUiEvent.RequestPrompt)
        }
    }

    fun onAuthenticationSuccess() {
        _uiState.update {
            it.copy(
                status = UiStatus.Success,
                protectedResult = "Protected fintech action unlocked at ${System.currentTimeMillis()}.",
                message = "Biometric authentication successful."
            )
        }
    }

    fun onAuthenticationError(errorMessage: String) {
        _uiState.update {
            it.copy(
                status = UiStatus.Error,
                message = errorMessage
            )
        }
    }

    fun onAuthenticationFailed() {
        _uiState.update {
            it.copy(
                status = UiStatus.Error,
                message = "Biometric not recognized. Try again."
            )
        }
    }

    private fun refreshAvailability() {
        viewModelScope.launch {
            val availability = getBiometricAvailabilityUseCase()
            _uiState.update {
                it.copy(
                    availability = availability,
                    status = UiStatus.Idle,
                    message = when (availability) {
                        BiometricAvailability.Available -> "Biometric hardware and enrollment are ready."
                        BiometricAvailability.NoHardware -> "No biometric hardware found on this device."
                        BiometricAvailability.HardwareUnavailable -> "Biometric hardware is temporarily unavailable."
                        BiometricAvailability.NoneEnrolled -> "No biometric identity enrolled."
                        BiometricAvailability.Unknown -> "Biometric capability state is unknown."
                    }
                )
            }
        }
    }
}
