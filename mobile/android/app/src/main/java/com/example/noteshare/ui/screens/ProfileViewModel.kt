package com.example.noteshare.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteshare.core.network.ApiErrorMapper
import com.example.noteshare.domain.model.User
import com.example.noteshare.domain.repository.UsersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class ProfileUiState(
    val user: User? = null,
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val editName: String = "",
    val isSavingName: Boolean = false,
    val oldPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val isChangingPassword: Boolean = false,
    val isUploadingAvatar: Boolean = false
)

sealed interface ProfileEvent {
    data class Success(val message: String) : ProfileEvent
    data class Failure(val message: String) : ProfileEvent
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repo: UsersRepository,
    private val errorMapper: ApiErrorMapper
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    private val _events = Channel<ProfileEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, loadError = null) }
            runCatching { repo.getMe() }
                .onSuccess { user ->
                    _state.update {
                        it.copy(
                            user = user,
                            editName = user.name ?: "",
                            isLoading = false
                        )
                    }
                }
                .onFailure { ex ->
                    _state.update {
                        it.copy(isLoading = false, loadError = errorMapper.toMessage(ex))
                    }
                }
        }
    }

    fun onEditNameChange(v: String) {
        _state.update { it.copy(editName = v) }
    }

    fun saveName() {
        val name = _state.value.editName.trim()
        if (name.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(isSavingName = true) }
            runCatching { repo.updateName(name) }
                .onSuccess { user ->
                    _state.update { it.copy(user = user, editName = user.name ?: "", isSavingName = false) }
                    _events.send(ProfileEvent.Success("Nome atualizado"))
                }
                .onFailure { ex ->
                    _state.update { it.copy(isSavingName = false) }
                    _events.send(ProfileEvent.Failure(errorMapper.toMessage(ex)))
                }
        }
    }

    fun uploadAvatar(file: File) {
        viewModelScope.launch {
            _state.update { it.copy(isUploadingAvatar = true) }
            runCatching { repo.uploadAvatar(file) }
                .onSuccess { user ->
                    _state.update { it.copy(user = user, isUploadingAvatar = false) }
                    _events.send(ProfileEvent.Success("Avatar atualizado"))
                }
                .onFailure { ex ->
                    _state.update { it.copy(isUploadingAvatar = false) }
                    _events.send(ProfileEvent.Failure(errorMapper.toMessage(ex)))
                }
        }
    }

    fun onOldPasswordChange(v: String) {
        _state.update { it.copy(oldPassword = v) }
    }

    fun onNewPasswordChange(v: String) {
        _state.update { it.copy(newPassword = v) }
    }

    fun onConfirmPasswordChange(v: String) {
        _state.update { it.copy(confirmPassword = v) }
    }

    fun changePassword() {
        val s = _state.value
        if (s.oldPassword.isBlank() || s.newPassword.isBlank()) {
            viewModelScope.launch { _events.send(ProfileEvent.Failure("Preencha todos os campos")) }
            return
        }
        if (s.newPassword.length < 8) {
            viewModelScope.launch { _events.send(ProfileEvent.Failure("Nova senha deve ter no mínimo 8 caracteres")) }
            return
        }
        if (s.newPassword != s.confirmPassword) {
            viewModelScope.launch { _events.send(ProfileEvent.Failure("As senhas não coincidem")) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isChangingPassword = true) }
            runCatching { repo.changePassword(s.oldPassword, s.newPassword) }
                .onSuccess {
                    _state.update {
                        it.copy(
                            oldPassword = "",
                            newPassword = "",
                            confirmPassword = "",
                            isChangingPassword = false
                        )
                    }
                    _events.send(ProfileEvent.Success("Senha alterada com sucesso"))
                }
                .onFailure { ex ->
                    _state.update { it.copy(isChangingPassword = false) }
                    _events.send(ProfileEvent.Failure(errorMapper.toMessage(ex)))
                }
        }
    }
}
