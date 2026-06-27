package com.example.noteshare.domain.usecase.notes

import com.example.noteshare.domain.model.Note
import com.example.noteshare.domain.repository.NotesRepository
import javax.inject.Inject

class GetNotesUseCase @Inject constructor(
    private val repository: NotesRepository
) {
    suspend operator fun invoke(): Result<List<Note>> = runCatching {
        repository.list()
    }
}
