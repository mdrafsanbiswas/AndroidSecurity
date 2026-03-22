package com.mdrafsanbiswas.androidsecurity.data.securestorage

import android.app.KeyguardManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.provider.Settings
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.mdrafsanbiswas.androidsecurity.domain.model.securestorage.SecurityReport
import com.mdrafsanbiswas.androidsecurity.domain.repository.SecureStorageRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureStorageRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : SecureStorageRepository {

    private val masterKey by lazy {
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
    }

    private val securePrefs by lazy {
        // EncryptedSharedPreferences protects both key names and values at rest.
        EncryptedSharedPreferences.create(
            context,
            PREFERENCES_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    override suspend fun saveSensitiveValue(value: String): Result<Unit> = runCatching {
        securePrefs.edit().putString(SENSITIVE_KEY, value).apply()
    }

    override suspend fun readSensitiveValue(): Result<String> = runCatching {
        securePrefs.getString(SENSITIVE_KEY, null)
            ?: throw IllegalStateException("No secure value found. Save one first.")
    }

    override suspend fun runSecurityChecks(): Result<SecurityReport> = runCatching {
        val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        val isAppDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val isAdbEnabled = Settings.Global.getInt(
            context.contentResolver,
            Settings.Global.ADB_ENABLED,
            0
        ) == 1
        val isDeveloperOptionsEnabled = Settings.Global.getInt(
            context.contentResolver,
            Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
            0
        ) == 1

        SecurityReport(
            isDeviceSecure = keyguardManager.isDeviceSecure,
            isAppDebuggable = isAppDebuggable,
            isAdbEnabled = isAdbEnabled,
            isDeveloperOptionsEnabled = isDeveloperOptionsEnabled
        )
    }

    private companion object {
        private const val PREFERENCES_NAME = "secure_demo_preferences"
        private const val SENSITIVE_KEY = "fintech_access_token"
    }
}
