package com.example.noteshare.presentation.screens.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteshare.core.network.ApiErrorMapper
import com.example.noteshare.domain.usecase.auth.LoginUseCase
import com.example.noteshare.presentation.screens.auth.AuthEvent
import com.example.noteshare.presentation.screens.auth.FormFieldState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val email: FormFieldState = FormFieldState(),
    val password: FormFieldState = FormFieldState(),
    val isLoading: Boolean = false
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val errorMapper: ApiErrorMapper
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    private val _events = Channel<AuthEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onEmailChange(v: String) { _state.update { it.copy(email = FormFieldState(v)) } }
    fun onPasswordChange(v: String) { _state.update { it.copy(password = FormFieldState(v)) } }

    fun submit() {
        val s = _state.value
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            loginUseCase(s.email.value, s.password.value)
                .onSuccess { _events.send(AuthEvent.Success) }
                .onFailure { _events.send(AuthEvent.Failure(errorMapper.toMessage(it))) }
            _state.update { it.copy(isLoading = false) }
        }
    }
}
