package com.mdrafsanbiswas.androidsecurity.feature.asymmetric

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mdrafsanbiswas.androidsecurity.core.ui.UiStatus
import com.mdrafsanbiswas.androidsecurity.domain.usecase.asymmetric.DecryptWithAsymmetricUseCase
import com.mdrafsanbiswas.androidsecurity.domain.usecase.asymmetric.EncryptWithAsymmetricUseCase
import com.mdrafsanbiswas.androidsecurity.domain.usecase.asymmetric.GenerateAsymmetricKeyPairUseCase
import com.mdrafsanbiswas.androidsecurity.domain.usecase.asymmetric.SignPayloadUseCase
import com.mdrafsanbiswas.androidsecurity.domain.usecase.asymmetric.VerifySignatureUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AsymmetricViewModel @Inject constructor(
    private val generateAsymmetricKeyPairUseCase: GenerateAsymmetricKeyPairUseCase,
    private val encryptWithAsymmetricUseCase: EncryptWithAsymmetricUseCase,
    private val decryptWithAsymmetricUseCase: DecryptWithAsymmetricUseCase,
    private val signPayloadUseCase: SignPayloadUseCase,
    private val verifySignatureUseCase: VerifySignatureUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AsymmetricUiState())
    val uiState: StateFlow<AsymmetricUiState> = _uiState.asStateFlow()

    fun onInputChanged(newValue: String) {
        _uiState.update {
            it.copy(
                inputText = newValue,
                status = UiStatus.Idle,
                message = null,
                signatureVerified = null
            )
        }
    }

    fun generateKeyPair() {
        viewModelScope.launch {
            _uiState.update { it.copy(status = UiStatus.Loading, message = null) }
            generateAsymmetricKeyPairUseCase()
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            keysGenerated = true,
                            status = UiStatus.Success,
                            message = "RSA key pair is ready in Android Keystore."
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            status = UiStatus.Error,
                            message = throwable.message ?: "Key generation failed."
                        )
                    }
                }
        }
    }

    fun encryptAndDecrypt() {
        viewModelScope.launch {
            _uiState.update { it.copy(status = UiStatus.Loading, message = null) }

            val text = _uiState.value.inputText
            val cipherText = encryptWithAsymmetricUseCase(text).getOrElse { error ->
                _uiState.update {
                    it.copy(
                        status = UiStatus.Error,
                        message = error.message ?: "Encryption failed."
                    )
                }
                return@launch
            }

            val plainText = decryptWithAsymmetricUseCase(cipherText).getOrElse { error ->
                _uiState.update {
                    it.copy(
                        status = UiStatus.Error,
                        message = error.message ?: "Decryption failed."
                    )
                }
                return@launch
            }

            _uiState.update {
                it.copy(
                    keysGenerated = true,
                    cipherText = cipherText,
                    decryptedText = plainText,
                    status = UiStatus.Success,
                    message = "Asymmetric encrypt/decrypt demo completed."
                )
            }
        }
    }

    fun signAndVerify() {
        viewModelScope.launch {
            _uiState.update { it.copy(status = UiStatus.Loading, message = null) }

            val payload = _uiState.value.inputText
            val signature = signPayloadUseCase(payload).getOrElse { error ->
                _uiState.update {
                    it.copy(
                        status = UiStatus.Error,
                        message = error.message ?: "Signing failed."
                    )
                }
                return@launch
            }

            val verified = verifySignatureUseCase(payload, signature).getOrElse { error ->
                _uiState.update {
                    it.copy(
                        status = UiStatus.Error,
                        message = error.message ?: "Verification failed."
                    )
                }
                return@launch
            }

            _uiState.update {
                it.copy(
                    keysGenerated = true,
                    signature = signature,
                    signatureVerified = verified,
                    status = UiStatus.Success,
                    message = if (verified) {
                        "Signature validated with the public key."
                    } else {
                        "Signature validation failed."
                    }
                )
            }
        }
    }
}
