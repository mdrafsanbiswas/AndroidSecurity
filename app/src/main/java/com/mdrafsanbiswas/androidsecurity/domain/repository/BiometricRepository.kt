package com.mdrafsanbiswas.androidsecurity.domain.repository

import com.mdrafsanbiswas.androidsecurity.domain.model.biometric.BiometricAvailability

interface BiometricRepository {
    suspend fun getAvailability(): BiometricAvailability
}
