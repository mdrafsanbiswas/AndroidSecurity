package com.mdrafsanbiswas.androidsecurity.domain.repository

import androidx.activity.ComponentActivity
import com.mdrafsanbiswas.androidsecurity.domain.model.passkey.PasskeyAuthResult

interface PasskeyRepository {
    suspend fun authenticate(activity: ComponentActivity?, useMock: Boolean): PasskeyAuthResult
}
