package com.mdrafsanbiswas.androidsecurity.domain.usecase.securestorage

import com.mdrafsanbiswas.androidsecurity.domain.repository.SecureStorageRepository
import javax.inject.Inject

class ReadSensitiveValueUseCase @Inject constructor(
    private val repository: SecureStorageRepository
) {
    suspend operator fun invoke(): Result<String> = repository.readSensitiveValue()
}
