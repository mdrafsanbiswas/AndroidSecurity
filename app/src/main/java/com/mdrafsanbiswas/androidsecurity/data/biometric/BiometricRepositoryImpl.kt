package com.mdrafsanbiswas.androidsecurity.data.biometric

import android.content.Context
import androidx.biometric.BiometricManager
import com.mdrafsanbiswas.androidsecurity.domain.model.biometric.BiometricAvailability
import com.mdrafsanbiswas.androidsecurity.domain.repository.BiometricRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BiometricRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : BiometricRepository {

    override suspend fun getAvailability(): BiometricAvailability {
        val manager = BiometricManager.from(context)
        return when (manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.Available
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> BiometricAvailability.NoHardware
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> BiometricAvailability.HardwareUnavailable
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricAvailability.NoneEnrolled
            else -> BiometricAvailability.Unknown
        }
    }
}
