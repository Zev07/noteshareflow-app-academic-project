package com.example.noteshare.ui.screens

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteshare.core.network.ApiErrorMapper
import com.example.noteshare.domain.model.Category
import com.example.noteshare.domain.repository.CategoriesRepository
import com.example.noteshare.domain.repository.NotesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EditNoteUiState(
    val title: String = "",
    val content: String = "",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val titleError: String? = null,
    val loadError: String? = null,
    val availableCategories: List<Category> = emptyList(),
    val selectedCategoryIds: Set<Long> = emptySet(),
    val originalCategoryIds: Set<Long> = emptySet(),
    val isPublic: Boolean = false
)

sealed interface EditNoteEvent {
    data object Saved : EditNoteEvent
    data class Failure(val message: String) : EditNoteEvent
}

@HiltViewModel
class EditNoteViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repo: NotesRepository,
    private val categoriesRepo: CategoriesRepository,
    private val errorMapper: ApiErrorMapper
) : ViewModel() {

    private val noteId: Long = checkNotNull(savedStateHandle["noteId"])

    private val _state = MutableStateFlow(EditNoteUiState())
    val state: StateFlow<EditNoteUiState> = _state.asStateFlow()

    private val _events = Channel<EditNoteEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadNote()
        loadCategories()
    }

    private fun loadNote() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, loadError = null) }
            runCatching { repo.getById(noteId) }
                .onSuccess { note ->
                    val noteCatIds = note.categories.map { it.id }.toSet()
                    _state.update {
                        it.copy(
                            title = note.title,
                            content = note.content ?: "",
                            isLoading = false,
                            selectedCategoryIds = noteCatIds,
                            originalCategoryIds = noteCatIds,
                            isPublic = note.isPublic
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
            runCatching {
                repo.update(noteId, s.title.trim(), s.content.takeIf { it.isNotBlank() }, s.isPublic)
            }
                .onSuccess {
                    val toAttach = s.selectedCategoryIds - s.originalCategoryIds
                    val toDetach = s.originalCategoryIds - s.selectedCategoryIds
                    for (catId in toAttach) {
                        runCatching { repo.attachCategory(noteId, catId) }
                    }
                    for (catId in toDetach) {
                        runCatching { repo.detachCategory(noteId, catId) }
                    }
                    _events.send(EditNoteEvent.Saved)
                }
                .onFailure { _events.send(EditNoteEvent.Failure(errorMapper.toMessage(it))) }
            _state.update { it.copy(isSaving = false) }
        }
    }
}
