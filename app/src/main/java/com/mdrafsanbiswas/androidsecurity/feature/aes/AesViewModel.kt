package com.mdrafsanbiswas.androidsecurity.feature.aes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mdrafsanbiswas.androidsecurity.core.ui.UiStatus
import com.mdrafsanbiswas.androidsecurity.domain.model.aes.AesCipherBundle
import com.mdrafsanbiswas.androidsecurity.domain.usecase.aes.DecryptWithAesUseCase
import com.mdrafsanbiswas.androidsecurity.domain.usecase.aes.EncryptWithAesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AesViewModel @Inject constructor(
    private val encryptWithAesUseCase: EncryptWithAesUseCase,
    private val decryptWithAesUseCase: DecryptWithAesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AesUiState())
    val uiState: StateFlow<AesUiState> = _uiState.asStateFlow()

    private var lastCipherBundle: AesCipherBundle? = null

    fun onInputChanged(newValue: String) {
        _uiState.update { it.copy(inputText = newValue, status = UiStatus.Idle, message = null) }
    }

    fun encrypt() {
        viewModelScope.launch {
            _uiState.update { it.copy(status = UiStatus.Loading, message = null) }
            encryptWithAesUseCase(_uiState.value.inputText)
                .onSuccess { bundle ->
                    lastCipherBundle = bundle
                    _uiState.update {
                        it.copy(
                            encryptedPayload = "iv=${bundle.ivBase64}\ncipher=${bundle.cipherTextBase64}",
                            decryptedText = "",
                            status = UiStatus.Success,
                            message = "Encryption completed with AES-256/GCM."
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            status = UiStatus.Error,
                            message = throwable.message ?: "Failed to encrypt text."
                        )
                    }
                }
        }
    }

    fun decrypt() {
        val bundle = lastCipherBundle
        if (bundle == null) {
            _uiState.update {
                it.copy(
                    status = UiStatus.Error,
                    message = "Encrypt first to produce a ciphertext payload."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(status = UiStatus.Loading, message = null) }
            decryptWithAesUseCase(bundle)
                .onSuccess { plainText ->
                    _uiState.update {
                        it.copy(
                            decryptedText = plainText,
                            status = UiStatus.Success,
                            message = "Decryption completed successfully."
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            status = UiStatus.Error,
                            message = throwable.message ?: "Failed to decrypt text."
                        )
                    }
                }
        }
    }
}
