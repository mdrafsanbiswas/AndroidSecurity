package com.mdrafsanbiswas.androidsecurity.domain.repository

import com.mdrafsanbiswas.androidsecurity.domain.model.securestorage.SecurityReport

interface SecureStorageRepository {
    suspend fun saveSensitiveValue(value: String): Result<Unit>
    suspend fun readSensitiveValue(): Result<String>
    suspend fun runSecurityChecks(): Result<SecurityReport>
}
