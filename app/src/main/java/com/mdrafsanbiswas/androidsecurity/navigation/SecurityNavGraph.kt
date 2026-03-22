package com.mdrafsanbiswas.androidsecurity.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mdrafsanbiswas.androidsecurity.feature.aes.AesScreen
import com.mdrafsanbiswas.androidsecurity.feature.aes.AesViewModel
import com.mdrafsanbiswas.androidsecurity.feature.asymmetric.AsymmetricScreen
import com.mdrafsanbiswas.androidsecurity.feature.asymmetric.AsymmetricViewModel
import com.mdrafsanbiswas.androidsecurity.feature.biometric.BiometricScreen
import com.mdrafsanbiswas.androidsecurity.feature.biometric.BiometricViewModel
import com.mdrafsanbiswas.androidsecurity.feature.home.HomeScreen
import com.mdrafsanbiswas.androidsecurity.feature.passkey.PasskeyScreen
import com.mdrafsanbiswas.androidsecurity.feature.passkey.PasskeyViewModel
import com.mdrafsanbiswas.androidsecurity.feature.securestorage.SecureStorageScreen
import com.mdrafsanbiswas.androidsecurity.feature.securestorage.SecureStorageViewModel

@Composable
fun SecurityNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = SecurityDestination.Home.route
    ) {
        composable(SecurityDestination.Home.route) {
            HomeScreen(
                onAesClick = { navController.navigate(SecurityDestination.Aes.route) },
                onAsymmetricClick = { navController.navigate(SecurityDestination.Asymmetric.route) },
                onBiometricClick = { navController.navigate(SecurityDestination.Biometric.route) },
                onPasskeyClick = { navController.navigate(SecurityDestination.Passkey.route) },
                onSecureStorageClick = { navController.navigate(SecurityDestination.SecureStorage.route) }
            )
        }

        composable(SecurityDestination.Aes.route) {
            val viewModel: AesViewModel = hiltViewModel()
            AesScreen(
                uiState = viewModel.uiState,
                onBack = { navController.popBackStack() },
                onInputChanged = viewModel::onInputChanged,
                onEncryptClick = viewModel::encrypt,
                onDecryptClick = viewModel::decrypt
            )
        }

        composable(SecurityDestination.Asymmetric.route) {
            val viewModel: AsymmetricViewModel = hiltViewModel()
            AsymmetricScreen(
                uiState = viewModel.uiState,
                onBack = { navController.popBackStack() },
                onInputChanged = viewModel::onInputChanged,
                onGenerateKeysClick = viewModel::generateKeyPair,
                onEncryptDecryptClick = viewModel::encryptAndDecrypt,
                onSignVerifyClick = viewModel::signAndVerify
            )
        }

        composable(SecurityDestination.Biometric.route) {
            val viewModel: BiometricViewModel = hiltViewModel()
            BiometricScreen(
                uiState = viewModel.uiState,
                events = viewModel.events,
                onBack = { navController.popBackStack() },
                onAuthenticateClick = viewModel::requestAuthentication,
                onAuthSuccess = viewModel::onAuthenticationSuccess,
                onAuthError = viewModel::onAuthenticationError,
                onAuthFailed = viewModel::onAuthenticationFailed
            )
        }

        composable(SecurityDestination.Passkey.route) {
            val viewModel: PasskeyViewModel = hiltViewModel()
            PasskeyScreen(
                uiState = viewModel.uiState,
                onBack = { navController.popBackStack() },
                onUseMockChanged = viewModel::onUseMockChanged,
                onAuthenticateClick = viewModel::authenticate
            )
        }

        composable(SecurityDestination.SecureStorage.route) {
            val viewModel: SecureStorageViewModel = hiltViewModel()
            SecureStorageScreen(
                uiState = viewModel.uiState,
                onBack = { navController.popBackStack() },
                onInputChanged = viewModel::onInputChanged,
                onSaveClick = viewModel::saveValue,
                onReadClick = viewModel::readValue,
                onRunChecksClick = viewModel::runChecks
            )
        }
    }
}
