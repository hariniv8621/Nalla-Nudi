# Nalla-Nudi

Nalla-Nudi is a Kotlin Android Studio project for Kannada-medium students transitioning to English technical education. It includes Jetpack Compose, MVVM, Room, DataStore, Firebase Authentication, Firestore, Firebase Cloud Messaging, Material Design 3, text-to-speech pronunciation, flashcards and Gemini API integration.

## Build

1. Open this folder in Android Studio.
2. Replace `app/google-services.json` with your Firebase project file.
3. Add your Gemini key to `~/.gradle/gradle.properties` or project `gradle.properties`:

```properties
GEMINI_API_KEY=your_key_here
```

4. Sync Gradle and run the `app` configuration.

## Stack

- Kotlin
- Jetpack Compose
- MVVM with StateFlow and Coroutines
- Room offline database
- Firebase Auth, Firestore and FCM
- Gemini REST API via Retrofit
- Hilt dependency injection
- Material Design 3
- Min SDK 26, Target SDK 36, Compile SDK Android 16 API 36.1
