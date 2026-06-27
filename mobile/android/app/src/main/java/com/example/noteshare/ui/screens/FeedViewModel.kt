package com.example.noteshare.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteshare.core.network.ApiErrorMapper
import com.example.noteshare.core.network.ConnectivityObserver
import com.example.noteshare.domain.model.Note
import com.example.noteshare.domain.repository.AuthRepository
import com.example.noteshare.domain.usecase.notes.DeleteNoteUseCase
import com.example.noteshare.domain.usecase.notes.GetNotesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface NotesUiState {
    data object Loading : NotesUiState
    data class Success(val notes: List<Note>) : NotesUiState
    data class Error(val message: String) : NotesUiState
}

data class FeedUiState(
    val notes: NotesUiState = NotesUiState.Loading,
    val isRefreshing: Boolean = false
)

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val getNotes: GetNotesUseCase,
    private val deleteNote: DeleteNoteUseCase,
    private val authRepository: AuthRepository,
    private val errorMapper: ApiErrorMapper,
    private val notesRepository: com.example.noteshare.domain.repository.NotesRepository,
    connectivity: ConnectivityObserver
) : ViewModel() {

    private val _state = MutableStateFlow(FeedUiState())
    val state: StateFlow<FeedUiState> = _state.asStateFlow()

    val pendingCount: StateFlow<Int> = notesRepository.pendingCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val isOnline: StateFlow<Boolean> = connectivity.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun load() {
        viewModelScope.launch {
            val firstLoad = _state.value.notes is NotesUiState.Loading
            if (!firstLoad) _state.update { it.copy(isRefreshing = true) }

            getNotes()
                .onSuccess { list ->
                    _state.update {
                        it.copy(notes = NotesUiState.Success(list), isRefreshing = false)
                    }
                }
                .onFailure { ex ->
                    _state.update {
                        it.copy(
                            notes = NotesUiState.Error(errorMapper.toMessage(ex)),
                            isRefreshing = false
                        )
                    }
                }
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            deleteNote(id).onSuccess { load() }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}
