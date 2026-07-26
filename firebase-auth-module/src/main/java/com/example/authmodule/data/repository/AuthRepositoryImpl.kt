package com.example.authmodule.data.repository

import com.example.authmodule.data.datasource.FirebaseAuthDataSource
import com.example.authmodule.data.datasource.FirestoreDataSource
import com.example.authmodule.data.model.User
import com.example.authmodule.util.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authDataSource: FirebaseAuthDataSource,
    private val firestoreDataSource: FirestoreDataSource
) : AuthRepository {

    override fun getCurrentUserFlow(): Flow<User?> {
        return authDataSource.currentUserFlow
    }

    override suspend fun getCurrentUser(): User? {
        val authUser = authDataSource.getCurrentUser() ?: return null
        return when (val result = firestoreDataSource.getUserProfile(authUser.uid)) {
            is Resource.Success -> {
                result.data?.copy(isEmailVerified = authUser.isEmailVerified) ?: authUser
            }
            is Resource.Error -> authUser
        }
    }

    override suspend fun login(email: String, password: String): Resource<User> {
        return when (val authResult = authDataSource.login(email, password)) {
            is Resource.Success -> {
                val firebaseUser = authResult.data.user
                if (firebaseUser != null) {
                    val authUser = User(
                        uid = firebaseUser.uid,
                        name = firebaseUser.displayName ?: "",
                        email = firebaseUser.email ?: "",
                        phone = firebaseUser.phoneNumber ?: "",
                        photoUrl = firebaseUser.photoUrl?.toString() ?: "",
                        isEmailVerified = firebaseUser.isEmailVerified
                    )
                    when (val profileResult = firestoreDataSource.getUserProfile(authUser.uid)) {
                        is Resource.Success -> {
                            val userProfile = profileResult.data
                            if (userProfile != null) {
                                val updatedUser = userProfile.copy(
                                    lastLogin = System.currentTimeMillis(),
                                    isEmailVerified = authUser.isEmailVerified
                                )
                                firestoreDataSource.updateUserProfile(updatedUser)
                                Resource.Success(updatedUser)
                            } else {
                                val newUserProfile = authUser.copy(
                                    createdAt = System.currentTimeMillis(),
                                    lastLogin = System.currentTimeMillis()
                                )
                                firestoreDataSource.createUserProfile(newUserProfile)
                                Resource.Success(newUserProfile)
                            }
                        }
                        is Resource.Error -> {
                            Resource.Success(authUser)
                        }
                    }
                } else {
                    Resource.Error(Exception("User not found after successful login."))
                }
            }
            is Resource.Error -> Resource.Error(authResult.exception, authResult.message)
        }
    }

    override suspend fun register(user: User, password: String): Resource<User> {
        return when (val authResult = authDataSource.register(user.email, password)) {
            is Resource.Success -> {
                val firebaseUser = authResult.data.user
                if (firebaseUser != null) {
                    val newUser = user.copy(
                        uid = firebaseUser.uid,
                        createdAt = System.currentTimeMillis(),
                        lastLogin = System.currentTimeMillis(),
                        isEmailVerified = firebaseUser.isEmailVerified
                    )
                    when (val profileResult = firestoreDataSource.createUserProfile(newUser)) {
                        is Resource.Success -> {
                            authDataSource.sendVerificationEmail()
                            Resource.Success(newUser)
                        }
                        is Resource.Error -> {
                            Resource.Error(profileResult.exception, profileResult.message)
                        }
                    }
                } else {
                    Resource.Error(Exception("Failed to retrieve Firebase user during registration."))
                }
            }
            is Resource.Error -> Resource.Error(authResult.exception, authResult.message)
        }
    }

    override suspend fun logout(): Resource<Unit> {
        return authDataSource.logout()
    }

    override suspend fun forgotPassword(email: String): Resource<Unit> {
        return authDataSource.forgotPassword(email)
    }

    override suspend fun sendVerificationEmail(): Resource<Unit> {
        return authDataSource.sendVerificationEmail()
    }

    override suspend fun reloadCurrentUser(): Resource<User?> {
        return when (val reloadResult = authDataSource.reloadCurrentUser()) {
            is Resource.Success -> {
                val authUser = reloadResult.data
                if (authUser != null) {
                    when (val profileResult = firestoreDataSource.getUserProfile(authUser.uid)) {
                        is Resource.Success -> {
                            val userWithVerify = profileResult.data?.copy(isEmailVerified = authUser.isEmailVerified) ?: authUser
                            Resource.Success(userWithVerify)
                        }
                        is Resource.Error -> {
                            Resource.Success(authUser)
                        }
                    }
                } else {
                    Resource.Success(null)
                }
            }
            is Resource.Error -> Resource.Error(reloadResult.exception, reloadResult.message)
        }
    }
}
