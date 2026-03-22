package com.mdrafsanbiswas.androidsecurity.navigation

sealed class SecurityDestination(val route: String, val title: String) {
    data object Home : SecurityDestination("home", "Security Experiments")
    data object Aes : SecurityDestination("aes", "AES-256 Encryption")
    data object Asymmetric : SecurityDestination("asymmetric", "Asymmetric Encryption")
    data object Biometric : SecurityDestination("biometric", "Biometric Authentication")
    data object Passkey : SecurityDestination("passkey", "Passkey Authentication")
    data object SecureStorage : SecurityDestination("secure_storage", "Secure Storage & Checks")
}
