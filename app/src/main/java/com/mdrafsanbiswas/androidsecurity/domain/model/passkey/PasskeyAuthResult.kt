package com.mdrafsanbiswas.androidsecurity.domain.model.passkey

sealed interface PasskeyAuthResult {
    data class Success(
        val source: String,
        val responsePreview: String
    ) : PasskeyAuthResult

    data class Error(val reason: String) : PasskeyAuthResult
}
