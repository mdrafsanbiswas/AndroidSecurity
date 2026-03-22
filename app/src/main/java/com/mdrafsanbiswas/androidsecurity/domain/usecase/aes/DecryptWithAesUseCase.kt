package com.mdrafsanbiswas.androidsecurity.domain.usecase.aes

import com.mdrafsanbiswas.androidsecurity.domain.model.aes.AesCipherBundle
import com.mdrafsanbiswas.androidsecurity.domain.repository.AesRepository
import javax.inject.Inject

class DecryptWithAesUseCase @Inject constructor(
    private val repository: AesRepository
) {
    suspend operator fun invoke(bundle: AesCipherBundle): Result<String> = repository.decrypt(bundle)
}
