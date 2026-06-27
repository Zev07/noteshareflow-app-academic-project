package com.example.noteshare.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteshare.core.network.ApiErrorMapper
import com.example.noteshare.domain.model.Category
import com.example.noteshare.domain.repository.CategoriesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoriesUiState(
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val dialogName: String = "",
    val dialogColor: String = "#F4E04D",
    val dialogNameError: String? = null,
    val editingCategory: Category? = null,
    val showDialog: Boolean = false,
    val isSaving: Boolean = false
)

sealed interface CategoriesEvent {
    data class Success(val message: String) : CategoriesEvent
    data class Failure(val message: String) : CategoriesEvent
}

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val repo: CategoriesRepository,
    private val errorMapper: ApiErrorMapper
) : ViewModel() {

    private val _state = MutableStateFlow(CategoriesUiState())
    val state: StateFlow<CategoriesUiState> = _state.asStateFlow()

    private val _events = Channel<CategoriesEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, loadError = null) }
            runCatching { repo.list() }
                .onSuccess { list ->
                    _state.update { it.copy(categories = list, isLoading = false) }
                }
                .onFailure { ex ->
                    _state.update { it.copy(isLoading = false, loadError = errorMapper.toMessage(ex)) }
                }
        }
    }

    fun openNewDialog() {
        _state.update {
            it.copy(
                showDialog = true,
                editingCategory = null,
                dialogName = "",
                dialogColor = "#F4E04D",
                dialogNameError = null
            )
        }
    }

    fun openEditDialog(category: Category) {
        _state.update {
            it.copy(
                showDialog = true,
                editingCategory = category,
                dialogName = category.name,
                dialogColor = category.color ?: "#F4E04D",
                dialogNameError = null
            )
        }
    }

    fun dismissDialog() {
        _state.update { it.copy(showDialog = false) }
    }

    fun onDialogNameChange(v: String) {
        _state.update { it.copy(dialogName = v, dialogNameError = null) }
    }

    fun onDialogColorChange(v: String) {
        _state.update { it.copy(dialogColor = v) }
    }

    fun saveCategory() {
        val s = _state.value
        if (s.dialogName.isBlank()) {
            _state.update { it.copy(dialogNameError = "Nome é obrigatório") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            val editing = s.editingCategory
            val result = runCatching {
                if (editing != null) {
                    repo.update(editing.id, s.dialogName.trim(), s.dialogColor)
                } else {
                    repo.create(s.dialogName.trim(), s.dialogColor)
                }
            }
            result
                .onSuccess {
                    _state.update { it.copy(isSaving = false, showDialog = false) }
                    val msg = if (editing != null) "Categoria atualizada" else "Categoria criada"
                    _events.send(CategoriesEvent.Success(msg))
                    load()
                }
                .onFailure { ex ->
                    _state.update { it.copy(isSaving = false) }
                    _events.send(CategoriesEvent.Failure(errorMapper.toMessage(ex)))
                }
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            runCatching { repo.delete(id) }
                .onSuccess {
                    _events.send(CategoriesEvent.Success("Categoria excluída"))
                    load()
                }
                .onFailure { _events.send(CategoriesEvent.Failure(errorMapper.toMessage(it))) }
        }
    }
}
