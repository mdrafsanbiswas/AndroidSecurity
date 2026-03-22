package com.mdrafsanbiswas.androidsecurity.feature.biometric

import com.mdrafsanbiswas.androidsecurity.core.ui.UiStatus
import com.mdrafsanbiswas.androidsecurity.domain.model.biometric.BiometricAvailability

data class BiometricUiState(
    val availability: BiometricAvailability = BiometricAvailability.Unknown,
    val status: UiStatus = UiStatus.Loading,
    val protectedResult: String = "",
    val message: String? = null
)

sealed interface BiometricUiEvent {
    data object RequestPrompt : BiometricUiEvent
}
