package com.mdrafsanbiswas.androidsecurity.domain.usecase.biometric

import com.mdrafsanbiswas.androidsecurity.domain.model.biometric.BiometricAvailability
import com.mdrafsanbiswas.androidsecurity.domain.repository.BiometricRepository
import javax.inject.Inject

class GetBiometricAvailabilityUseCase @Inject constructor(
    private val repository: BiometricRepository
) {
    suspend operator fun invoke(): BiometricAvailability = repository.getAvailability()
}
