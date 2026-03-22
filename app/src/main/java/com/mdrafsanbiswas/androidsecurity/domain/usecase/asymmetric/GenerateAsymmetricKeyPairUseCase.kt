package com.mdrafsanbiswas.androidsecurity.domain.usecase.asymmetric

import com.mdrafsanbiswas.androidsecurity.domain.repository.AsymmetricRepository
import javax.inject.Inject

class GenerateAsymmetricKeyPairUseCase @Inject constructor(
    private val repository: AsymmetricRepository
) {
    suspend operator fun invoke(): Result<Unit> = repository.ensureKeyPair()
}
