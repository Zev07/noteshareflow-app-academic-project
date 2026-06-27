package com.example.noteshare.domain.usecase.notes

import com.example.noteshare.domain.model.Note
import com.example.noteshare.domain.repository.NotesRepository
import javax.inject.Inject

class CreateNoteUseCase @Inject constructor(
    private val repository: NotesRepository
) {
    suspend operator fun invoke(title: String, content: String?, isPublic: Boolean = false): Result<Note> = runCatching {
        require(title.isNotBlank()) { "Título é obrigatório" }
        require(title.length <= 200) { "Título deve ter no máximo 200 caracteres" }
        repository.create(title.trim(), content?.takeIf { it.isNotBlank() }, isPublic)
    }
}
