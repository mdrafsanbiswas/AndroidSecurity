package com.mdrafsanbiswas.androidsecurity.domain.usecase.asymmetric

import com.mdrafsanbiswas.androidsecurity.domain.repository.AsymmetricRepository
import javax.inject.Inject

class VerifySignatureUseCase @Inject constructor(
    private val repository: AsymmetricRepository
) {
    suspend operator fun invoke(payload: String, signatureBase64: String): Result<Boolean> {
        return repository.verify(payload, signatureBase64)
    }
}
