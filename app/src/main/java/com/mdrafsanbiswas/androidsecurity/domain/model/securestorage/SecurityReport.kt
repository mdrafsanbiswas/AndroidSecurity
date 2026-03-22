package com.mdrafsanbiswas.androidsecurity.domain.model.securestorage

data class SecurityReport(
    val isDeviceSecure: Boolean,
    val isAppDebuggable: Boolean,
    val isAdbEnabled: Boolean,
    val isDeveloperOptionsEnabled: Boolean
) {
    fun toDisplayText(): String {
        return buildString {
            appendLine("Device lock screen enabled: $isDeviceSecure")
            appendLine("App debuggable build: $isAppDebuggable")
            appendLine("ADB enabled: $isAdbEnabled")
            appendLine("Developer options enabled: $isDeveloperOptionsEnabled")
        }.trim()
    }
}
