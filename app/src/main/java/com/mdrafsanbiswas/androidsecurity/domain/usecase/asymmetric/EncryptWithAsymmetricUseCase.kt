package com.mdrafsanbiswas.androidsecurity.domain.usecase.asymmetric

import com.mdrafsanbiswas.androidsecurity.domain.repository.AsymmetricRepository
import javax.inject.Inject

class EncryptWithAsymmetricUseCase @Inject constructor(
    private val repository: AsymmetricRepository
) {
    suspend operator fun invoke(plainText: String): Result<String> = repository.encrypt(plainText)
}
