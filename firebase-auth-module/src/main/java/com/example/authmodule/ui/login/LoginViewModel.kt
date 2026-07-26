package com.example.authmodule.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.authmodule.data.model.User
import com.example.authmodule.domain.usecase.LoginUseCase
import com.example.authmodule.domain.validation.Validator
import com.example.authmodule.util.Resource
import com.example.authmodule.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _loginState = MutableStateFlow<UiState<User>>(UiState.Idle)
    val loginState: StateFlow<UiState<User>> = _loginState

    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError

    private val _passwordError = MutableStateFlow<String?>(null)
    val passwordError: StateFlow<String?> = _passwordError

    private val _navigationEvent = MutableSharedFlow<LoginNavigationEvent>()
    val navigationEvent: SharedFlow<LoginNavigationEvent> = _navigationEvent

    fun login(email: String, password: String) {
        val emailValidation = Validator.validateEmail(email)
        val passwordValidation = Validator.validatePassword(password)

        _emailError.value = emailValidation.errorMessage
        _passwordError.value = passwordValidation.errorMessage

        if (!emailValidation.isValid || !passwordValidation.isValid) {
            return
        }

        viewModelScope.launch {
            _loginState.value = UiState.Loading
            when (val result = loginUseCase(email.trim(), password)) {
                is Resource.Success -> {
                    _loginState.value = UiState.Success(result.data)
                    if (result.data.isEmailVerified) {
                        _navigationEvent.emit(LoginNavigationEvent.NavigateToHome)
                    } else {
                        _navigationEvent.emit(LoginNavigationEvent.NavigateToVerifyEmail)
                    }
                }
                is Resource.Error -> {
                    _loginState.value = UiState.Error(result.message)
                }
            }
        }
    }
}

sealed class LoginNavigationEvent {
    object NavigateToHome : LoginNavigationEvent()
    object NavigateToVerifyEmail : LoginNavigationEvent()
}
