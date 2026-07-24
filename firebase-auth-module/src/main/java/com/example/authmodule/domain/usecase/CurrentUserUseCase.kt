package com.example.authmodule.domain.usecase

import com.example.authmodule.data.model.User
import com.example.authmodule.data.repository.AuthRepository
import com.example.authmodule.util.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CurrentUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    fun getFlow(): Flow<User?> {
        return authRepository.getCurrentUserFlow()
    }

    suspend fun get(): User? {
        return authRepository.getCurrentUser()
    }

    suspend fun reload(): Resource<User?> {
        return authRepository.reloadCurrentUser()
    }
}
