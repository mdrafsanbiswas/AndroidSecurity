package com.mdrafsanbiswas.androidsecurity.feature.passkey

import com.mdrafsanbiswas.androidsecurity.core.ui.UiStatus

data class PasskeyUiState(
    val useMock: Boolean = true,
    val status: UiStatus = UiStatus.Idle,
    val responsePreview: String = "",
    val message: String? = "Mock mode is enabled by default for local experimentation."
)
