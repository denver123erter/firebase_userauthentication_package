package com.example.authmodule.data.datasource

import com.example.authmodule.data.model.User
import com.example.authmodule.util.Resource
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.tasks.await
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAuthDataSource @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) {
    private val _currentUserFlow = MutableStateFlow<User?>(null)
    val currentUserFlow: Flow<User?> = _currentUserFlow

    init {
        firebaseAuth.addAuthStateListener { auth ->
            val firebaseUser = auth.currentUser
            _currentUserFlow.value = firebaseUser?.let { mapFirebaseUser(it) }
        }
    }

    suspend fun login(email: String, password: String): Resource<AuthResult> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = firebaseAuth.currentUser
            _currentUserFlow.value = firebaseUser?.let { mapFirebaseUser(it) }
            Resource.Success(result)
        } catch (e: Exception) {
            Resource.Error(e, mapExceptionToMessage(e))
        }
    }

    suspend fun register(email: String, password: String): Resource<AuthResult> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = firebaseAuth.currentUser
            _currentUserFlow.value = firebaseUser?.let { mapFirebaseUser(it) }
            Resource.Success(result)
        } catch (e: Exception) {
            Resource.Error(e, mapExceptionToMessage(e))
        }
    }

    fun logout(): Resource<Unit> {
        return try {
            firebaseAuth.signOut()
            _currentUserFlow.value = null
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e, mapExceptionToMessage(e))
        }
    }

    suspend fun forgotPassword(email: String): Resource<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e, mapExceptionToMessage(e))
        }
    }

    suspend fun sendVerificationEmail(): Resource<Unit> {
        return try {
            firebaseAuth.currentUser?.sendEmailVerification()?.await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e, mapExceptionToMessage(e))
        }
    }

    suspend fun reloadCurrentUser(): Resource<User?> {
        return try {
            val user = firebaseAuth.currentUser
            user?.reload()?.await()
            val updatedUser = firebaseAuth.currentUser?.let { mapFirebaseUser(it) }
            _currentUserFlow.value = updatedUser
            Resource.Success(updatedUser)
        } catch (e: Exception) {
            Resource.Error(e, mapExceptionToMessage(e))
        }
    }

    fun getCurrentUser(): User? {
        val firebaseUser = firebaseAuth.currentUser
        val user = firebaseUser?.let { mapFirebaseUser(it) }
        _currentUserFlow.value = user
        return user
    }

    private fun mapFirebaseUser(firebaseUser: FirebaseUser): User {
        return User(
            uid = firebaseUser.uid,
            name = firebaseUser.displayName ?: "",
            email = firebaseUser.email ?: "",
            phone = firebaseUser.phoneNumber ?: "",
            photoUrl = firebaseUser.photoUrl?.toString() ?: "",
            isEmailVerified = firebaseUser.isEmailVerified
        )
    }

    private fun mapExceptionToMessage(e: Exception): String {
        return when (e) {
            is FirebaseAuthInvalidUserException -> "User not found or disabled."
            is FirebaseAuthInvalidCredentialsException -> "Wrong password or invalid credentials."
            is FirebaseAuthUserCollisionException -> "Email already exists."
            is FirebaseAuthWeakPasswordException -> "Weak password."
            is FirebaseAuthRecentLoginRequiredException -> "Please log in again."
            is FirebaseNetworkException -> "Network error. Please check your internet connection."
            is FirebaseException -> e.localizedMessage ?: "Firebase error occurred."
            is IOException -> "Network/IO connection error."
            else -> e.localizedMessage ?: "Unknown authentication error."
        }
    }
}
