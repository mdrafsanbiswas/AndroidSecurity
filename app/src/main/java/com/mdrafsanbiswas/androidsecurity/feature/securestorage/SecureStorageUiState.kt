package com.mdrafsanbiswas.androidsecurity.feature.securestorage

import com.mdrafsanbiswas.androidsecurity.core.ui.UiStatus

data class SecureStorageUiState(
    val inputValue: String = "token_demo_12345",
    val storedValue: String = "",
    val securityReport: String = "",
    val status: UiStatus = UiStatus.Idle,
    val message: String? = null
)
