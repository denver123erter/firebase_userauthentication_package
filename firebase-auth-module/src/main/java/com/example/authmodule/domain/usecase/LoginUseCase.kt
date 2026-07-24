package com.example.authmodule.domain.usecase

import com.example.authmodule.data.model.User
import com.example.authmodule.data.repository.AuthRepository
import com.example.authmodule.util.Resource
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Resource<User> {
        return authRepository.login(email, password)
    }
}
