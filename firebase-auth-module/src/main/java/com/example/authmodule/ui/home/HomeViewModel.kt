package com.example.authmodule.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.authmodule.data.model.User
import com.example.authmodule.domain.usecase.CurrentUserUseCase
import com.example.authmodule.domain.usecase.LogoutUseCase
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
class HomeViewModel @Inject constructor(
    private val currentUserUseCase: CurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _homeState = MutableStateFlow<UiState<User>>(UiState.Idle)
    val homeState: StateFlow<UiState<User>> = _homeState

    private val _navigationEvent = MutableSharedFlow<HomeNavigationEvent>()
    val navigationEvent: SharedFlow<HomeNavigationEvent> = _navigationEvent

    init {
        loadUserProfile()
    }

    fun loadUserProfile() {
        viewModelScope.launch {
            _homeState.value = UiState.Loading
            val user = currentUserUseCase.get()
            if (user != null) {
                _homeState.value = UiState.Success(user)
            } else {
                _homeState.value = UiState.Error("Profile not found.")
                _navigationEvent.emit(HomeNavigationEvent.NavigateToLogin)
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _homeState.value = UiState.Loading
            when (val result = logoutUseCase()) {
                is Resource.Success -> {
                    _homeState.value = UiState.Idle
                    _navigationEvent.emit(HomeNavigationEvent.NavigateToLogin)
                }
                is Resource.Error -> {
                    _homeState.value = UiState.Error(result.message)
                }
            }
        }
    }
}

sealed class HomeNavigationEvent {
    object NavigateToLogin : HomeNavigationEvent()
}
