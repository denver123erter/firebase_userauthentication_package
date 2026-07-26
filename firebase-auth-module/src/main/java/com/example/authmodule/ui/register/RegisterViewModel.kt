package com.example.authmodule.ui.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.authmodule.data.model.User
import com.example.authmodule.domain.usecase.RegisterUseCase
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
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _registerState = MutableStateFlow<UiState<User>>(UiState.Idle)
    val registerState: StateFlow<UiState<User>> = _registerState

    private val _nameError = MutableStateFlow<String?>(null)
    val nameError: StateFlow<String?> = _nameError

    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError

    private val _phoneError = MutableStateFlow<String?>(null)
    val phoneError: StateFlow<String?> = _phoneError

    private val _passwordError = MutableStateFlow<String?>(null)
    val passwordError: StateFlow<String?> = _passwordError

    private val _confirmPasswordError = MutableStateFlow<String?>(null)
    val confirmPasswordError: StateFlow<String?> = _confirmPasswordError

    private val _navigationEvent = MutableSharedFlow<RegisterNavigationEvent>()
    val navigationEvent: SharedFlow<RegisterNavigationEvent> = _navigationEvent

    fun register(
        name: String,
        email: String,
        phone: String,
        password: String,
        confirmPass: String
    ) {
        val nameVal = Validator.validateName(name)
        val emailVal = Validator.validateEmail(email)
        val phoneVal = Validator.validatePhone(phone)
        val passVal = Validator.validatePassword(password)
        val confirmVal = Validator.validateConfirmPassword(password, confirmPass)

        _nameError.value = nameVal.errorMessage
        _emailError.value = emailVal.errorMessage
        _phoneError.value = phoneVal.errorMessage
        _passwordError.value = passVal.errorMessage
        _confirmPasswordError.value = confirmVal.errorMessage

        if (!nameVal.isValid || !emailVal.isValid || !phoneVal.isValid || !passVal.isValid || !confirmVal.isValid) {
            return
        }

        viewModelScope.launch {
            _registerState.value = UiState.Loading
            val newUser = User(
                name = name.trim(),
                email = email.trim(),
                phone = phone.trim()
            )
            when (val result = registerUseCase(newUser, password)) {
                is Resource.Success -> {
                    _registerState.value = UiState.Success(result.data)
                    _navigationEvent.emit(RegisterNavigationEvent.NavigateToVerifyEmail)
                }
                is Resource.Error -> {
                    _registerState.value = UiState.Error(result.message)
                }
            }
        }
    }
}

sealed class RegisterNavigationEvent {
    object NavigateToVerifyEmail : RegisterNavigationEvent()
}
