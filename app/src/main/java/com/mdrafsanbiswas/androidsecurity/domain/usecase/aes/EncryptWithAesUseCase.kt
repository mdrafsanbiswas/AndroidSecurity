package com.mdrafsanbiswas.androidsecurity.domain.usecase.aes

import com.mdrafsanbiswas.androidsecurity.domain.model.aes.AesCipherBundle
import com.mdrafsanbiswas.androidsecurity.domain.repository.AesRepository
import javax.inject.Inject

class EncryptWithAesUseCase @Inject constructor(
    private val repository: AesRepository
) {
    suspend operator fun invoke(plainText: String): Result<AesCipherBundle> = repository.encrypt(plainText)
}
