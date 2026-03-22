package com.mdrafsanbiswas.androidsecurity.di

import com.mdrafsanbiswas.androidsecurity.data.aes.AesRepositoryImpl
import com.mdrafsanbiswas.androidsecurity.domain.repository.AesRepository
import com.mdrafsanbiswas.androidsecurity.data.asymmetric.AsymmetricRepositoryImpl
import com.mdrafsanbiswas.androidsecurity.domain.repository.AsymmetricRepository
import com.mdrafsanbiswas.androidsecurity.data.biometric.BiometricRepositoryImpl
import com.mdrafsanbiswas.androidsecurity.domain.repository.BiometricRepository
import com.mdrafsanbiswas.androidsecurity.data.passkey.PasskeyRepositoryImpl
import com.mdrafsanbiswas.androidsecurity.domain.repository.PasskeyRepository
import com.mdrafsanbiswas.androidsecurity.data.securestorage.SecureStorageRepositoryImpl
import com.mdrafsanbiswas.androidsecurity.domain.repository.SecureStorageRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAesRepository(impl: AesRepositoryImpl): AesRepository

    @Binds
    @Singleton
    abstract fun bindAsymmetricRepository(impl: AsymmetricRepositoryImpl): AsymmetricRepository

    @Binds
    @Singleton
    abstract fun bindBiometricRepository(impl: BiometricRepositoryImpl): BiometricRepository

    @Binds
    @Singleton
    abstract fun bindPasskeyRepository(impl: PasskeyRepositoryImpl): PasskeyRepository

    @Binds
    @Singleton
    abstract fun bindSecureStorageRepository(impl: SecureStorageRepositoryImpl): SecureStorageRepository
}
