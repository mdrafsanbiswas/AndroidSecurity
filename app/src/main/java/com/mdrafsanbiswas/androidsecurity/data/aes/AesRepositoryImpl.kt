package com.mdrafsanbiswas.androidsecurity.data.aes

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.mdrafsanbiswas.androidsecurity.domain.model.aes.AesCipherBundle
import com.mdrafsanbiswas.androidsecurity.domain.repository.AesRepository
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AesRepositoryImpl @Inject constructor() : AesRepository {

    override suspend fun encrypt(plainText: String): Result<AesCipherBundle> = runCatching {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())

        val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))

        AesCipherBundle(
            ivBase64 = Base64.encodeToString(cipher.iv, Base64.NO_WRAP),
            cipherTextBase64 = Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)
        )
    }

    override suspend fun decrypt(bundle: AesCipherBundle): Result<String> = runCatching {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val ivBytes = Base64.decode(bundle.ivBase64, Base64.NO_WRAP)
        val encryptedBytes = Base64.decode(bundle.cipherTextBase64, Base64.NO_WRAP)

        val gcmParameterSpec = GCMParameterSpec(GCM_TAG_LENGTH, ivBytes)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), gcmParameterSpec)

        val plainBytes = cipher.doFinal(encryptedBytes)
        plainBytes.toString(Charsets.UTF_8)
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existingKey = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existingKey != null) return existingKey

        // Generate key in Android Keystore so raw key material is non-exportable.
        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val keySpec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setKeySize(256)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setUserAuthenticationRequired(false)
            .build()

        keyGenerator.init(keySpec)
        return keyGenerator.generateKey()
    }

    private companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "fintech_aes_demo_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_LENGTH = 128
    }
}
