package com.example.authmodule.domain.usecase

import com.example.authmodule.data.repository.AuthRepository
import com.example.authmodule.util.Resource
import javax.inject.Inject

class ForgotPasswordUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String): Resource<Unit> {
        return authRepository.forgotPassword(email)
    }
}
