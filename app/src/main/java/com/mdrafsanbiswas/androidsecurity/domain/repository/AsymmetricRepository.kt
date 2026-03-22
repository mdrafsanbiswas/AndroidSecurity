package com.mdrafsanbiswas.androidsecurity.domain.repository

interface AsymmetricRepository {
    suspend fun ensureKeyPair(): Result<Unit>
    suspend fun encrypt(plainText: String): Result<String>
    suspend fun decrypt(cipherTextBase64: String): Result<String>
    suspend fun sign(payload: String): Result<String>
    suspend fun verify(payload: String, signatureBase64: String): Result<Boolean>
}
