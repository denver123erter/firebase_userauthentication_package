# Reusable Firebase Authentication Module for Android (Kotlin)

A **production-ready, completely independent, and highly reusable Firebase Authentication module** for Android applications. It implements a Clean Architecture MVVM pattern with state management via Kotlin Coroutines and `StateFlow`, styled with Material Design 3.

This module is designed to be fully portable. When building a new Android app, you can simply import this module, drop in your `google-services.json`, configure Firebase, and the authentication flow will work completely out of the box.

---

## 🏗️ Folder Structure

```
firebase-auth-module/

├── data/
│   ├── model/
│   │      User.kt                  # Firestore user profile model
│   ├── datasource/
│   │      FirebaseAuthDataSource.kt # Wrapper for Firebase Auth operations + exception translation
│   │      FirestoreDataSource.kt    # Wrapper for Firestore database operations
│   └── repository/
│          AuthRepository.kt         # Interface for authentication coordinator
│          AuthRepositoryImpl.kt     # Concrete Auth repository implementation
│          UserRepository.kt         # Interface for Firestore profile actions
│          UserRepositoryImpl.kt     # Concrete User repository implementation
│
├── domain/
│   ├── usecase/
│   │      LoginUseCase.kt           # Sign in with email/password
│   │      RegisterUseCase.kt        # User registration + Firestore profile + email verify
│   │      LogoutUseCase.kt          # Sign out
│   │      ForgotPasswordUseCase.kt  # Trigger password reset email
│   │      SendVerificationEmailUseCase.kt # Send email verification
│   │      CurrentUserUseCase.kt     # Observe auth state + session reload
│   └── validation/
│          Validator.kt              # Business input validation logic
│
├── ui/
│   ├── splash/                      # Auto-login and verification check screen
│   ├── login/                       # Sign in screen
│   ├── register/                    # Account creation screen
│   ├── forgotpassword/              # Send reset password screen with Success Dialog
│   ├── verifyemail/                 # Action panel for verification check, resending, or logging out
│   └── home/                        # Welcome home screen showing Firestore profile details
│
├── di/
│      FirebaseModule.kt             # Hilt Dependency Injection module
│
├── navigation/
│      AuthNavigation.kt             # Helper structures / reference maps (graph-isolated)
│
├── util/
│      Resource.kt                   # Sealed class representing Success/Error data wrappers
│      UiState.kt                    # Sealed class tracking Idle/Loading/Success/Error states
│      Constants.kt                  # Firestore collection and field constants
│
└── README.md                        # Module Documentation
```

---

## 🔒 Cloud Firestore Security Rules

To protect users' sensitive data, apply these security rules to your Firebase Cloud Firestore instance:

```javascript
rules_version = '2';

service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read, update, delete: if request.auth != null && request.auth.uid == userId;
      allow create: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

These rules guarantee that:
1. Users must be authenticated (`request.auth != null`).
2. Users can only read, create, update, or delete their **own** profile data (`request.auth.uid == userId`).

---

## ⚡ Features & Architecture Highlights

- **Clean Architecture & MVVM**: Complete separation of concerns. UI is entirely dumb; all state resides in ViewModels, coordinated by clean Use Cases and Repositories.
- **Robust Input Validation (`Validator`)**:
  - **Name**: 3 to 50 characters.
  - **Email**: Valid RFC email format.
  - **Phone**: 10 to 15 digits.
  - **Password**: Minimum 8 characters, at least 1 uppercase letter, 1 lowercase letter, 1 digit, and 1 special character.
  - **Confirm Password**: Strictly matches the entered password.
- **Unified Loading State**: Use of the `UiState` sealed class (Idle, Loading, Success, Error) to easily manage indicators and disable interactions during background processes.
- **Safe ViewBinding & Lifecycles**: Fragments clean up ViewBinding references in `onDestroyView()` to prevent memory leaks.
- **Safe Exception Translation**: Never exposes raw Firebase/GMS exceptions to users. Converts all failures (network error, collision, invalid password, too many requests) into user-friendly localized messages.
- **Isolated Module Navigation**: The module encapsulates its screens inside `nav_graph_auth.xml` using the Android Jetpack Navigation Component.

---

## 🚀 Drop-In Integration Steps

Follow these steps to integrate the Firebase Authentication module into any future project:

### 1. Configure Firebase Project
1. Create a project in the [Firebase Console](https://console.firebase.google.com/).
2. Enable **Email/Password Provider** under Firebase Auth.
3. Enable **Cloud Firestore** and apply the security rules provided above.
4. Add an Android App to the Firebase project using your app's package name (e.g. `com.example.myapp`).
5. Download the `google-services.json` file.

### 2. Copy the Module
1. Copy the `firebase-auth-module` directory into your new project's root folder.
2. Put your downloaded `google-services.json` into your application module's folder (typically `app/`).

### 3. Gradle Setup
In your new project's `settings.gradle`:
```groovy
include ':firebase-auth-module'
```

In your project-level `build.gradle` (ensure GMS Google Services and Hilt plugins are loaded):
```groovy
plugins {
    id 'com.android.application' version '8.4.2' apply false
    id 'com.android.library' version '8.4.2' apply false
    id 'org.jetbrains.kotlin.android' version '1.9.22' apply false
    id 'com.google.dagger.hilt.android' version '2.51.1' apply false
    id 'com.google.gms.google-services' version '4.4.2' apply false
}
```

In your application module's `app/build.gradle`:
```groovy
plugins {
    id 'com.android.application'
    id 'org.jetbrains.kotlin.android'
    id 'kotlin-kapt'
    id 'com.google.dagger.hilt.android'
    id 'com.google.gms.google-services'
}

dependencies {
    implementation project(':firebase-auth-module')

    // Hilt Dependency Injection
    implementation 'com.google.dagger:hilt-android:2.51.1'
    kapt 'com.google.dagger:hilt-compiler:2.51.1'
}
```

### 4. Code Integration
1. Annotate your Application class with `@HiltAndroidApp`:
```kotlin
@HiltAndroidApp
class MyApp : Application()
```

2. Inside your `MainActivity` layout (e.g. `activity_main.xml`), define the isolated navigation graph:
```xml
<androidx.fragment.app.FragmentContainerView
    android:id="@+id/nav_host_fragment"
    android:name="androidx.navigation.fragment.NavHostFragment"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    app:defaultNavHost="true"
    app:navGraph="@navigation/nav_graph_auth" />
```

3. Annotate your `MainActivity` with `@AndroidEntryPoint`:
```kotlin
@AndroidEntryPoint
class MainActivity : AppCompatActivity()
```

Run the application, and everything will function perfectly!

---

## 🛠️ Testing

The library contains comprehensive tests targeting business rules and exception handling:
- **`ValidatorTest`**: Thoroughly asserts constraints on Name, Email, Phone, and complex Password formatting.
- **`LoginUseCaseTest` / `RegisterUseCaseTest`**: Mocks Auth dependencies and asserts correct success outputs and translation error states.

To run the tests, execute:
```bash
./gradlew test
```
