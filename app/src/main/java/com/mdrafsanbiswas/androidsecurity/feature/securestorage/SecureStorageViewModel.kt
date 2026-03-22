package com.mdrafsanbiswas.androidsecurity.feature.securestorage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mdrafsanbiswas.androidsecurity.core.ui.UiStatus
import com.mdrafsanbiswas.androidsecurity.domain.usecase.securestorage.ReadSensitiveValueUseCase
import com.mdrafsanbiswas.androidsecurity.domain.usecase.securestorage.RunSecurityChecksUseCase
import com.mdrafsanbiswas.androidsecurity.domain.usecase.securestorage.SaveSensitiveValueUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SecureStorageViewModel @Inject constructor(
    private val saveSensitiveValueUseCase: SaveSensitiveValueUseCase,
    private val readSensitiveValueUseCase: ReadSensitiveValueUseCase,
    private val runSecurityChecksUseCase: RunSecurityChecksUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SecureStorageUiState())
    val uiState: StateFlow<SecureStorageUiState> = _uiState.asStateFlow()

    fun onInputChanged(value: String) {
        _uiState.update { it.copy(inputValue = value, status = UiStatus.Idle, message = null) }
    }

    fun saveValue() {
        viewModelScope.launch {
            _uiState.update { it.copy(status = UiStatus.Loading, message = null) }
            saveSensitiveValueUseCase(_uiState.value.inputValue)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            status = UiStatus.Success,
                            message = "Value stored with encrypted local storage."
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            status = UiStatus.Error,
                            message = error.message ?: "Failed to save secure value."
                        )
                    }
                }
        }
    }

    fun readValue() {
        viewModelScope.launch {
            _uiState.update { it.copy(status = UiStatus.Loading, message = null) }
            readSensitiveValueUseCase()
                .onSuccess { value ->
                    _uiState.update {
                        it.copy(
                            storedValue = value,
                            status = UiStatus.Success,
                            message = "Secure value loaded."
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            status = UiStatus.Error,
                            message = error.message ?: "Failed to read secure value."
                        )
                    }
                }
        }
    }

    fun runChecks() {
        viewModelScope.launch {
            _uiState.update { it.copy(status = UiStatus.Loading, message = null) }
            runSecurityChecksUseCase()
                .onSuccess { report ->
                    _uiState.update {
                        it.copy(
                            securityReport = report.toDisplayText(),
                            status = UiStatus.Success,
                            message = "Security checks completed."
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            status = UiStatus.Error,
                            message = error.message ?: "Failed to run security checks."
                        )
                    }
                }
        }
    }
}
