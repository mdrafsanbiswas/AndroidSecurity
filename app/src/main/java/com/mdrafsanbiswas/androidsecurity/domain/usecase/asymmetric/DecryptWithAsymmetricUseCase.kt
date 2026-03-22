package com.mdrafsanbiswas.androidsecurity.domain.usecase.asymmetric

import com.mdrafsanbiswas.androidsecurity.domain.repository.AsymmetricRepository
import javax.inject.Inject

class DecryptWithAsymmetricUseCase @Inject constructor(
    private val repository: AsymmetricRepository
) {
    suspend operator fun invoke(cipherTextBase64: String): Result<String> = repository.decrypt(cipherTextBase64)
}
