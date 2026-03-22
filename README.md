# Fintech Security Lab (Android)

A single-activity Kotlin Android app for experimenting with defensive security capabilities in a fintech context.

## Stack
- Kotlin
- Jetpack Compose + Material 3
- Clean Architecture (layer-first with `feature` UI layer)
- MVVM + StateFlow
- Navigation Compose
- Hilt DI
- Coroutines + Flow

## Architecture
This project uses a **layer-first** package structure.

```
data/<capability>/               // Android/API implementation details
domain/model/<capability>/       // domain models
domain/repository/               // repository interfaces
domain/usecase/<capability>/     // business use cases
feature/<capability>/            // UI screen + UI state + ViewModel
```

Shared app setup lives in:
- `navigation/` for routes and NavHost
- `di/` for Hilt bindings
- `ui/theme/` for Compose theme
- `core/ui/UiStatus` for reusable loading/success/error semantics

## Screens
1. **AES-256 Encryption**
- Keystore-backed AES key generation (`AES/GCM/NoPadding`)
- Encrypt/decrypt sample text

2. **Asymmetric Encryption**
- Keystore-backed RSA keypair
- OAEP encrypt/decrypt
- SHA256withRSA sign/verify

3. **Biometric Authentication**
- Biometric capability check via `BiometricManager`
- `BiometricPrompt` gate before protected action

4. **Passkey Authentication**
- Credential Manager integration scaffold
- Default mock mode for local/demo use
- Real mode path expects backend challenge + RP config

5. **Secure Storage / Security Check**
- `EncryptedSharedPreferences` demo for local sensitive value storage
- Device/app posture checks (lock screen, debuggable, ADB, developer options)

## Notes
- Implementations are defensive and educational only.
- No bypass/evasion/exploitation behavior is included.
- Security-relevant decisions are annotated in code comments.

## Build
```bash
./gradlew :app:assembleDebug
```
