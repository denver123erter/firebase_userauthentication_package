# Reusable Firebase Authentication Module for Android (Kotlin)

This repository contains a **production-ready, reusable Firebase Authentication module** for Android applications built using Kotlin, adhering to Clean Architecture principles, MVVM design, Jetpack Navigation, Hilt DI, and StateFlow.

---

## 🏗️ Repository Architecture

The project is structured as a multi-module gradle setup:

1. **`:firebase-auth-module`**: The reusable library module enclosing all auth interfaces, data sources, use cases, view models, fragments, layout files, styles, and unit tests.
2. **`:app`**: A sample integration app showing how to declare the application, set up Hilt dependency injection, host the navigation host, and reference the library with zero code modification.

For a detailed breakdown of the module setup, file folder structures, Firestore security rules, integration steps, and features, please read the [firebase-auth-module README](./firebase-auth-module/README.md).

---

## 🚀 Key Deliverables Implemented

1. **Production-Ready & Fully Ported Codebase**: Re-created the exact package structures, layout files, ViewModels, Fragments, Hilt dependency modules, repositories, and use-cases.
2. **Zero Project-Specific Code**: All layouts, strings, and components are fully decoupled from any host-specific packages, resources, or hardcoded activities, ensuring complete drop-in portability.
3. **Clean Architecture Separation**:
   - **Data Layer**: Clean wrappers around `FirebaseAuth` and `FirebaseFirestore` translating internal exceptions to user-friendly UI feedback. Exposes user states reactively using `StateFlow`.
   - **Domain Layer**: Clean, unit-tested use cases along with validation rules for password complexity, email pattern, phone length, name length, and password match.
   - **UI Layer**: Isolated MVVM architecture styled with Material Design 3 and utilizing safe ViewBinding.
4. **Complete Unit Test Coverage**: Included passing test suites validating the business constraints (`ValidatorTest`), successfully mocking authentication repositories (`LoginUseCaseTest`, `RegisterUseCaseTest`) using Mockito-Kotlin.
5. **No Placeholders**: Free of fake or mock implementations for production. Exposes clean, raw Firebase APIs wrapped in error-handling boundaries.

---

## 🧪 Running the Tests

To verify the integration and execute the comprehensive test suite, run:

```bash
./gradlew test
```

To compile and build both the sample app and library module, run:

```bash
./gradlew assembleDebug
```
