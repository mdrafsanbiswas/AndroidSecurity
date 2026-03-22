package com.mdrafsanbiswas.androidsecurity.data.asymmetric

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.mdrafsanbiswas.androidsecurity.domain.repository.AsymmetricRepository
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.PrivateKey
import java.security.PublicKey
import java.security.Signature
import java.security.spec.MGF1ParameterSpec
import javax.crypto.Cipher
import javax.crypto.spec.OAEPParameterSpec
import javax.crypto.spec.PSource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AsymmetricRepositoryImpl @Inject constructor() : AsymmetricRepository {

    override suspend fun ensureKeyPair(): Result<Unit> = runCatching {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        if (keyStore.containsAlias(KEY_ALIAS)) return@runCatching

        // RSA key pair is generated inside Android Keystore and private key never leaves TEE/SE-backed storage.
        val keyPairGenerator = KeyPairGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_RSA,
            ANDROID_KEYSTORE
        )
        val keySpec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or
                KeyProperties.PURPOSE_DECRYPT or
                KeyProperties.PURPOSE_SIGN or
                KeyProperties.PURPOSE_VERIFY
        )
            .setKeySize(2048)
            // Include SHA-1 for OAEP MGF1 interoperability on devices that require SHA-1 MGF digest.
            .setDigests(
                KeyProperties.DIGEST_SHA1,
                KeyProperties.DIGEST_SHA256,
                KeyProperties.DIGEST_SHA512
            )
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_RSA_OAEP)
            .setSignaturePaddings(KeyProperties.SIGNATURE_PADDING_RSA_PKCS1)
            .build()

        keyPairGenerator.initialize(keySpec)
        keyPairGenerator.generateKeyPair()
    }

    override suspend fun encrypt(plainText: String): Result<String> = runCatching {
        ensureKeyPair().getOrThrow()
        val plainBytes = plainText.toByteArray(Charsets.UTF_8)
        val publicKey = getPublicKey()

        var lastError: Throwable? = null
        for (variant in oaepVariants()) {
            try {
                val cipher = Cipher.getInstance(RSA_TRANSFORMATION)
                cipher.init(Cipher.ENCRYPT_MODE, publicKey, variant.spec)
                val encryptedBytes = cipher.doFinal(plainBytes)
                val payload = Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)
                return@runCatching "${variant.id}:$payload"
            } catch (error: Throwable) {
                lastError = error
            }
        }

        throw IllegalStateException(
            "RSA OAEP encryption unavailable on this device/provider.",
            lastError
        )
    }

    override suspend fun decrypt(cipherTextBase64: String): Result<String> = runCatching {
        ensureKeyPair().getOrThrow()
        val privateKey = getPrivateKey()

        val (variantId, rawPayload) = parsePayload(cipherTextBase64)
        val payloadBytes = Base64.decode(rawPayload, Base64.NO_WRAP)

        val candidateVariants = if (variantId != null) {
            oaepVariants().filter { it.id == variantId } + oaepVariants().filter { it.id != variantId }
        } else {
            oaepVariants()
        }

        var lastError: Throwable? = null
        for (variant in candidateVariants) {
            try {
                val cipher = Cipher.getInstance(RSA_TRANSFORMATION)
                cipher.init(Cipher.DECRYPT_MODE, privateKey, variant.spec)
                val decryptedBytes = cipher.doFinal(payloadBytes)
                return@runCatching decryptedBytes.toString(Charsets.UTF_8)
            } catch (error: Throwable) {
                lastError = error
            }
        }

        throw IllegalStateException(
            "RSA OAEP decryption failed for all supported variants.",
            lastError
        )
    }

    override suspend fun sign(payload: String): Result<String> = runCatching {
        ensureKeyPair().getOrThrow()
        val signature = Signature.getInstance(SIGNATURE_ALGORITHM)
        signature.initSign(getPrivateKey())
        signature.update(payload.toByteArray(Charsets.UTF_8))
        Base64.encodeToString(signature.sign(), Base64.NO_WRAP)
    }

    override suspend fun verify(payload: String, signatureBase64: String): Result<Boolean> = runCatching {
        ensureKeyPair().getOrThrow()
        val signature = Signature.getInstance(SIGNATURE_ALGORITHM)
        signature.initVerify(getPublicKey())
        signature.update(payload.toByteArray(Charsets.UTF_8))
        signature.verify(Base64.decode(signatureBase64, Base64.NO_WRAP))
    }

    private fun getPublicKey(): PublicKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        return keyStore.getCertificate(KEY_ALIAS).publicKey
    }

    private fun getPrivateKey(): PrivateKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        return keyStore.getKey(KEY_ALIAS, null) as PrivateKey
    }

    private companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "fintech_asymmetric_demo_key_v3"
        private const val RSA_TRANSFORMATION = "RSA/ECB/OAEPPadding"
        private const val SIGNATURE_ALGORITHM = "SHA256withRSA"
    }

    private data class OaepVariant(
        val id: String,
        val spec: OAEPParameterSpec
    )

    private fun oaepVariants(): List<OaepVariant> {
        return listOf(
            OaepVariant(
                id = "oaep256_mgf1sha256",
                spec = OAEPParameterSpec(
                    KeyProperties.DIGEST_SHA256,
                    "MGF1",
                    MGF1ParameterSpec.SHA256,
                    PSource.PSpecified.DEFAULT
                )
            ),
            OaepVariant(
                id = "oaep256_mgf1sha1",
                spec = OAEPParameterSpec(
                    KeyProperties.DIGEST_SHA256,
                    "MGF1",
                    MGF1ParameterSpec.SHA1,
                    PSource.PSpecified.DEFAULT
                )
            ),
            OaepVariant(
                id = "oaep1_mgf1sha1",
                spec = OAEPParameterSpec(
                    KeyProperties.DIGEST_SHA1,
                    "MGF1",
                    MGF1ParameterSpec.SHA1,
                    PSource.PSpecified.DEFAULT
                )
            )
        )
    }

    private fun parsePayload(input: String): Pair<String?, String> {
        val separatorIndex = input.indexOf(':')
        if (separatorIndex <= 0) {
            return null to input
        }
        val variantId = input.substring(0, separatorIndex)
        val payload = input.substring(separatorIndex + 1)
        return if (payload.isBlank()) {
            null to input
        } else {
            variantId to payload
        }
    }
}
