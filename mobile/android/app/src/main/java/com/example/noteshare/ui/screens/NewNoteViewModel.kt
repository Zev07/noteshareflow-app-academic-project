package com.example.noteshare.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteshare.core.network.ApiErrorMapper
import com.example.noteshare.domain.model.Category
import com.example.noteshare.domain.repository.CategoriesRepository
import com.example.noteshare.domain.repository.NotesRepository
import com.example.noteshare.domain.usecase.notes.CreateNoteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NewNoteUiState(
    val title: String = "",
    val content: String = "",
    val isSaving: Boolean = false,
    val titleError: String? = null,
    val availableCategories: List<Category> = emptyList(),
    val selectedCategoryIds: Set<Long> = emptySet(),
    val isPublic: Boolean = false
)

sealed interface NewNoteEvent {
    data object Saved : NewNoteEvent
    data class Failure(val message: String) : NewNoteEvent
}

@HiltViewModel
class NewNoteViewModel @Inject constructor(
    private val createNote: CreateNoteUseCase,
    private val notesRepo: NotesRepository,
    private val categoriesRepo: CategoriesRepository,
    private val errorMapper: ApiErrorMapper
) : ViewModel() {

    private val _state = MutableStateFlow(NewNoteUiState())
    val state: StateFlow<NewNoteUiState> = _state.asStateFlow()

    private val _events = Channel<NewNoteEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            runCatching { categoriesRepo.list() }
                .onSuccess { cats ->
                    _state.update { it.copy(availableCategories = cats) }
                }
        }
    }

    fun onTitleChange(v: String) {
        _state.update { it.copy(title = v, titleError = null) }
    }

    fun onContentChange(v: String) {
        _state.update { it.copy(content = v) }
    }

    fun togglePublic() {
        _state.update { it.copy(isPublic = !it.isPublic) }
    }

    fun toggleCategory(categoryId: Long) {
        _state.update { s ->
            val updated = if (categoryId in s.selectedCategoryIds)
                s.selectedCategoryIds - categoryId
            else
                s.selectedCategoryIds + categoryId
            s.copy(selectedCategoryIds = updated)
        }
    }

    fun save() {
        val s = _state.value
        if (s.title.isBlank()) {
            _state.update { it.copy(titleError = "Título é obrigatório") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            createNote(s.title, s.content, s.isPublic)
                .onSuccess { note ->
                    for (catId in s.selectedCategoryIds) {
                        runCatching { notesRepo.attachCategory(note.id, catId) }
                    }
                    _events.send(NewNoteEvent.Saved)
                }
                .onFailure { _events.send(NewNoteEvent.Failure(errorMapper.toMessage(it))) }
            _state.update { it.copy(isSaving = false) }
        }
    }
}
