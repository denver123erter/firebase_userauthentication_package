package com.example.authmodule.domain.usecase

import com.example.authmodule.data.model.User
import com.example.authmodule.data.repository.AuthRepository
import com.example.authmodule.util.Resource
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(user: User, password: String): Resource<User> {
        return authRepository.register(user, password)
    }
}
