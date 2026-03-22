package com.mdrafsanbiswas.androidsecurity.data.passkey

import androidx.activity.ComponentActivity
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPublicKeyCredentialOption
import androidx.credentials.PublicKeyCredential
import androidx.credentials.exceptions.GetCredentialException
import com.mdrafsanbiswas.androidsecurity.domain.model.passkey.PasskeyAuthResult
import com.mdrafsanbiswas.androidsecurity.domain.repository.PasskeyRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay
import android.content.Context

@Singleton
class PasskeyRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : PasskeyRepository {

    private val credentialManager: CredentialManager by lazy {
        CredentialManager.create(context)
    }

    override suspend fun authenticate(
        activity: ComponentActivity?,
        useMock: Boolean
    ): PasskeyAuthResult {
        if (useMock) {
            delay(900)
            return PasskeyAuthResult.Success(
                source = "Mock",
                responsePreview = "Mock passkey assertion received for demo-user@fintech.example"
            )
        }

        if (activity == null) {
            return PasskeyAuthResult.Error("Credential Manager requires an Activity context.")
        }

        val request = GetCredentialRequest(
            credentialOptions = listOf(
                // Real passkey auth requires backend-provided challenge and rpId.
                GetPublicKeyCredentialOption(getRequestJson())
            )
        )

        return try {
            val result = credentialManager.getCredential(
                context = activity,
                request = request
            )

            val credential = result.credential
            if (credential is PublicKeyCredential) {
                PasskeyAuthResult.Success(
                    source = "CredentialManager",
                    responsePreview = credential.authenticationResponseJson.take(220)
                )
            } else {
                PasskeyAuthResult.Error("Unsupported credential type returned: ${credential.type}")
            }
        } catch (error: GetCredentialException) {
            PasskeyAuthResult.Error(
                error.errorMessage?.toString() ?: (error.message ?: "Passkey authentication failed.")
            )
        } catch (error: Exception) {
            PasskeyAuthResult.Error(error.message ?: "Unexpected passkey flow error.")
        }
    }

    private fun getRequestJson(): String {
        return """
            {
              "challenge": "ZmFrZS1jaGFsbGVuZ2UtZm9yLWRlbW8",
              "rpId": "example.com",
              "timeout": 180000,
              "userVerification": "preferred",
              "allowCredentials": []
            }
        """.trimIndent()
    }
}
