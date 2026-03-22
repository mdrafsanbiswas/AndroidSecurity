package com.mdrafsanbiswas.androidsecurity.feature.asymmetric

import com.mdrafsanbiswas.androidsecurity.core.ui.UiStatus

data class AsymmetricUiState(
    val inputText: String = "Approve transfer TX-2048 for 980 USD",
    val keysGenerated: Boolean = false,
    val cipherText: String = "",
    val decryptedText: String = "",
    val signature: String = "",
    val signatureVerified: Boolean? = null,
    val status: UiStatus = UiStatus.Idle,
    val message: String? = null
)
