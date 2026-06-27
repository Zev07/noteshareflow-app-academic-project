package com.example.noteshare.presentation.screens.auth.forgot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteshare.core.network.ApiErrorMapper
import com.example.noteshare.domain.repository.AuthRepository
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

enum class ForgotStep { EMAIL, CODE, NEW_PASSWORD, SUCCESS }

data class ForgotPasswordUiState(
    val step: ForgotStep = ForgotStep.EMAIL,
    val email: FormFieldState = FormFieldState(),
    val code: FormFieldState = FormFieldState(),       // o "código" é o token UUID do backend
    val newPassword: FormFieldState = FormFieldState(),
    val confirmPassword: FormFieldState = FormFieldState(),
    val isLoading: Boolean = false
) {
    val passwordStrength: Int
        get() {
            val p = newPassword.value
            var s = 0
            if (p.length >= 6) s++
            if (p.length >= 10) s++
            if (p.any(Char::isDigit)) s++
            if (p.any { !it.isLetterOrDigit() }) s++
            return s.coerceIn(0, 4)
        }
}

sealed interface ForgotEvent {
    data class Failure(val message: String) : ForgotEvent
}

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val errorMapper: ApiErrorMapper
) : ViewModel() {

    private val _state = MutableStateFlow(ForgotPasswordUiState())
    val state: StateFlow<ForgotPasswordUiState> = _state.asStateFlow()

    private val _events = Channel<ForgotEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onEmailChange(v: String) { _state.update { it.copy(email = FormFieldState(v)) } }
    fun onCodeChange(v: String) { _state.update { it.copy(code = FormFieldState(v)) } }
    fun onNewPasswordChange(v: String) { _state.update { it.copy(newPassword = FormFieldState(v)) } }
    fun onConfirmPasswordChange(v: String) { _state.update { it.copy(confirmPassword = FormFieldState(v)) } }

    /** Etapa 1: pede o token (backend gera UUID e loga no console). */
    fun submitEmail() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            runCatching { authRepository.forgotPassword(_state.value.email.value) }
                .onSuccess { _state.update { it.copy(isLoading = false, step = ForgotStep.CODE) } }
                .onFailure { ex ->
                    _state.update { it.copy(isLoading = false) }
                    _events.send(ForgotEvent.Failure(errorMapper.toMessage(ex)))
                }
        }
    }

    /** Etapa 2: só validação local — quem confirma o token é o reset. Avança pra etapa 3. */
    fun submitCode() {
        if (_state.value.code.value.isBlank()) return
        _state.update { it.copy(step = ForgotStep.NEW_PASSWORD) }
    }

    /** Etapa 3: confirma a redefinição no backend. */
    fun submitNewPassword() {
        val s = _state.value
        if (s.newPassword.value.length < 8 || s.newPassword.value != s.confirmPassword.value) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            runCatching { authRepository.resetPassword(s.code.value, s.newPassword.value) }
                .onSuccess { _state.update { it.copy(isLoading = false, step = ForgotStep.SUCCESS) } }
                .onFailure { ex ->
                    _state.update { it.copy(isLoading = false) }
                    _events.send(ForgotEvent.Failure(errorMapper.toMessage(ex)))
                }
        }
    }
}
