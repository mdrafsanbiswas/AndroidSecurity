package com.mdrafsanbiswas.androidsecurity.domain.usecase.asymmetric

import com.mdrafsanbiswas.androidsecurity.domain.repository.AsymmetricRepository
import javax.inject.Inject

class SignPayloadUseCase @Inject constructor(
    private val repository: AsymmetricRepository
) {
    suspend operator fun invoke(payload: String): Result<String> = repository.sign(payload)
}
