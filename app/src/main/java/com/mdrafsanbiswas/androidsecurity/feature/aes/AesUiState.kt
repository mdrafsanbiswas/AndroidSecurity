package com.mdrafsanbiswas.androidsecurity.feature.aes

import com.mdrafsanbiswas.androidsecurity.core.ui.UiStatus

data class AesUiState(
    val inputText: String = "Transfer amount: 1250 USD",
    val encryptedPayload: String = "",
    val decryptedText: String = "",
    val status: UiStatus = UiStatus.Idle,
    val message: String? = null
)
