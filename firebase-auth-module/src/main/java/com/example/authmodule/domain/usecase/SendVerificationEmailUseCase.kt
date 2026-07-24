package com.example.authmodule.domain.usecase

import com.example.authmodule.data.repository.AuthRepository
import com.example.authmodule.util.Resource
import javax.inject.Inject

class SendVerificationEmailUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Resource<Unit> {
        return authRepository.sendVerificationEmail()
    }
}
