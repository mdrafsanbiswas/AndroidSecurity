package com.mdrafsanbiswas.androidsecurity.domain.repository

import com.mdrafsanbiswas.androidsecurity.domain.model.aes.AesCipherBundle

interface AesRepository {
    suspend fun encrypt(plainText: String): Result<AesCipherBundle>
    suspend fun decrypt(bundle: AesCipherBundle): Result<String>
}
