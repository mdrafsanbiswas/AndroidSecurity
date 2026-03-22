package com.mdrafsanbiswas.androidsecurity.domain.usecase.securestorage

import com.mdrafsanbiswas.androidsecurity.domain.repository.SecureStorageRepository
import javax.inject.Inject

class SaveSensitiveValueUseCase @Inject constructor(
    private val repository: SecureStorageRepository
) {
    suspend operator fun invoke(value: String): Result<Unit> = repository.saveSensitiveValue(value)
}
