package com.example.noteshare.presentation.screens.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteshare.core.network.ApiErrorMapper
import com.example.noteshare.domain.usecase.auth.RegisterUseCase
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

data class RegisterUiState(
    val username: FormFieldState = FormFieldState(),  // exibido como "NOME COMPLETO" no design
    val email: FormFieldState = FormFieldState(),
    val password: FormFieldState = FormFieldState(),
    val curso: String? = null,  // TODO: backend ainda não persiste curso
    val isLoading: Boolean = false
) {
    // 0..4 — usado pela barra de força no UI
    val passwordStrength: Int
        get() {
            val p = password.value
            var s = 0
            if (p.length >= 6) s++
            if (p.length >= 10) s++
            if (p.any(Char::isDigit)) s++
            if (p.any { !it.isLetterOrDigit() }) s++
            return s.coerceIn(0, 4)
        }
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
    private val errorMapper: ApiErrorMapper
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    private val _events = Channel<AuthEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onUsernameChange(v: String) { _state.update { it.copy(username = FormFieldState(v)) } }
    fun onEmailChange(v: String) { _state.update { it.copy(email = FormFieldState(v)) } }
    fun onPasswordChange(v: String) { _state.update { it.copy(password = FormFieldState(v)) } }
    fun onCursoChange(v: String?) { _state.update { it.copy(curso = v) } }

    fun submit() {
        val s = _state.value
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            registerUseCase(s.email.value, s.username.value, s.password.value)
                .onSuccess { _events.send(AuthEvent.Success) }
                .onFailure { _events.send(AuthEvent.Failure(errorMapper.toMessage(it))) }
            _state.update { it.copy(isLoading = false) }
        }
    }
}
