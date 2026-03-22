package com.mdrafsanbiswas.androidsecurity.domain.usecase.securestorage

import com.mdrafsanbiswas.androidsecurity.domain.model.securestorage.SecurityReport
import com.mdrafsanbiswas.androidsecurity.domain.repository.SecureStorageRepository
import javax.inject.Inject

class RunSecurityChecksUseCase @Inject constructor(
    private val repository: SecureStorageRepository
) {
    suspend operator fun invoke(): Result<SecurityReport> = repository.runSecurityChecks()
}
