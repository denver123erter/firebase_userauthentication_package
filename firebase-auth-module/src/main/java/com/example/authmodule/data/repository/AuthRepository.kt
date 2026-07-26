package com.example.authmodule.data.repository

import com.example.authmodule.data.model.User
import com.example.authmodule.util.Resource
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun getCurrentUserFlow(): Flow<User?>
    suspend fun getCurrentUser(): User?
    suspend fun login(email: String, password: String): Resource<User>
    suspend fun register(user: User, password: String): Resource<User>
    suspend fun logout(): Resource<Unit>
    suspend fun forgotPassword(email: String): Resource<Unit>
    suspend fun sendVerificationEmail(): Resource<Unit>
    suspend fun reloadCurrentUser(): Resource<User?>
}
