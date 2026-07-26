package com.example.authmodule.ui.forgotpassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.authmodule.domain.usecase.ForgotPasswordUseCase
import com.example.authmodule.domain.validation.Validator
import com.example.authmodule.util.Resource
import com.example.authmodule.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val forgotPasswordUseCase: ForgotPasswordUseCase
) : ViewModel() {

    private val _forgotPasswordState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val forgotPasswordState: StateFlow<UiState<Unit>> = _forgotPasswordState

    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError

    fun sendPasswordReset(email: String) {
        val emailValidation = Validator.validateEmail(email)
        _emailError.value = emailValidation.errorMessage

        if (!emailValidation.isValid) {
            return
        }

        viewModelScope.launch {
            _forgotPasswordState.value = UiState.Loading
            when (val result = forgotPasswordUseCase(email.trim())) {
                is Resource.Success -> {
                    _forgotPasswordState.value = UiState.Success(Unit)
                }
                is Resource.Error -> {
                    _forgotPasswordState.value = UiState.Error(result.message)
                }
            }
        }
    }
}
