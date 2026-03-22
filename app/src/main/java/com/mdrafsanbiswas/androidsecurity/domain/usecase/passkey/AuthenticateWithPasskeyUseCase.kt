package com.mdrafsanbiswas.androidsecurity.domain.usecase.passkey

import androidx.activity.ComponentActivity
import com.mdrafsanbiswas.androidsecurity.domain.model.passkey.PasskeyAuthResult
import com.mdrafsanbiswas.androidsecurity.domain.repository.PasskeyRepository
import javax.inject.Inject

class AuthenticateWithPasskeyUseCase @Inject constructor(
    private val repository: PasskeyRepository
) {
    suspend operator fun invoke(activity: ComponentActivity?, useMock: Boolean): PasskeyAuthResult {
        return repository.authenticate(activity, useMock)
    }
}
