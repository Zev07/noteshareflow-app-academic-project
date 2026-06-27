package com.example.noteshare.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteshare.core.network.ApiErrorMapper
import com.example.noteshare.domain.model.Note
import com.example.noteshare.domain.repository.NotesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TrashUiState(
    val notes: List<Note> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class TrashViewModel @Inject constructor(
    private val repo: NotesRepository,
    private val errorMapper: ApiErrorMapper
) : ViewModel() {

    private val _state = MutableStateFlow(TrashUiState())
    val state: StateFlow<TrashUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching { repo.listTrash() }
                .onSuccess { list -> _state.update { it.copy(notes = list, isLoading = false) } }
                .onFailure { ex -> _state.update { it.copy(isLoading = false, error = errorMapper.toMessage(ex)) } }
        }
    }

    fun restore(id: Long) {
        viewModelScope.launch {
            runCatching { repo.restore(id) }.onSuccess { load() }
        }
    }

    fun deleteForever(id: Long) {
        viewModelScope.launch {
            runCatching { repo.deletePermanently(id) }.onSuccess { load() }
        }
    }
}
