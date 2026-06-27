package com.example.noteshare.domain.usecase.notes

import com.example.noteshare.domain.repository.NotesRepository
import javax.inject.Inject

class DeleteNoteUseCase @Inject constructor(
    private val repository: NotesRepository
) {
    suspend operator fun invoke(id: Long): Result<Unit> = runCatching {
        repository.delete(id)
    }
}
