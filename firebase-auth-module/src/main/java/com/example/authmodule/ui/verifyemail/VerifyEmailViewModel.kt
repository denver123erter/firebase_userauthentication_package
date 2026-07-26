package com.example.authmodule.ui.verifyemail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.authmodule.domain.usecase.CurrentUserUseCase
import com.example.authmodule.domain.usecase.LogoutUseCase
import com.example.authmodule.domain.usecase.SendVerificationEmailUseCase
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
class VerifyEmailViewModel @Inject constructor(
    private val currentUserUseCase: CurrentUserUseCase,
    private val sendVerificationEmailUseCase: SendVerificationEmailUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _verifyEmailState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val verifyEmailState: StateFlow<UiState<Unit>> = _verifyEmailState

    private val _navigationEvent = MutableSharedFlow<VerifyEmailNavigationEvent>()
    val navigationEvent: SharedFlow<VerifyEmailNavigationEvent> = _navigationEvent

    fun checkEmailVerification() {
        viewModelScope.launch {
            _verifyEmailState.value = UiState.Loading
            when (val result = currentUserUseCase.reload()) {
                is Resource.Success -> {
                    val user = result.data
                    if (user != null && user.isEmailVerified) {
                        _verifyEmailState.value = UiState.Success(Unit)
                        _navigationEvent.emit(VerifyEmailNavigationEvent.NavigateToHome)
                    } else {
                        _verifyEmailState.value = UiState.Error("Email is not verified yet. Please check your inbox.")
                    }
                }
                is Resource.Error -> {
                    _verifyEmailState.value = UiState.Error(result.message)
                }
            }
        }
    }

    fun resendVerificationEmail() {
        viewModelScope.launch {
            _verifyEmailState.value = UiState.Loading
            when (val result = sendVerificationEmailUseCase()) {
                is Resource.Success -> {
                    _verifyEmailState.value = UiState.Success(Unit)
                }
                is Resource.Error -> {
                    _verifyEmailState.value = UiState.Error(result.message)
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _verifyEmailState.value = UiState.Loading
            when (val result = logoutUseCase()) {
                is Resource.Success -> {
                    _verifyEmailState.value = UiState.Idle
                    _navigationEvent.emit(VerifyEmailNavigationEvent.NavigateToLogin)
                }
                is Resource.Error -> {
                    _verifyEmailState.value = UiState.Error(result.message)
                }
            }
        }
    }
}

sealed class VerifyEmailNavigationEvent {
    object NavigateToHome : VerifyEmailNavigationEvent()
    object NavigateToLogin : VerifyEmailNavigationEvent()
}
