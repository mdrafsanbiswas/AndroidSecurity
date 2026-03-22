package com.mdrafsanbiswas.androidsecurity.domain.model.aes

data class AesCipherBundle(
    val ivBase64: String,
    val cipherTextBase64: String
)
