package com.example.authmodule.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.authmodule.domain.usecase.CurrentUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val currentUserUseCase: CurrentUserUseCase
) : ViewModel() {

    private val _navigationEvent = MutableSharedFlow<SplashNavigationEvent>()
    val navigationEvent: SharedFlow<SplashNavigationEvent> = _navigationEvent

    init {
        checkUserSession()
    }

    fun checkUserSession() {
        viewModelScope.launch {
            val user = currentUserUseCase.get()
            if (user == null) {
                _navigationEvent.emit(SplashNavigationEvent.NavigateToLogin)
            } else {
                if (user.isEmailVerified) {
                    _navigationEvent.emit(SplashNavigationEvent.NavigateToHome)
                } else {
                    _navigationEvent.emit(SplashNavigationEvent.NavigateToVerifyEmail)
                }
            }
        }
    }
}

sealed class SplashNavigationEvent {
    object NavigateToLogin : SplashNavigationEvent()
    object NavigateToVerifyEmail : SplashNavigationEvent()
    object NavigateToHome : SplashNavigationEvent()
}
