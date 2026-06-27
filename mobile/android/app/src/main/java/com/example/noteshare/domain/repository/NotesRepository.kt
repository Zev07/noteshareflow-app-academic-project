package com.example.noteshare.domain.repository

import com.example.noteshare.domain.model.Note
import kotlinx.coroutines.flow.Flow

interface NotesRepository {
    suspend fun list(page: Int = 0, size: Int = 20): List<Note>
    suspend fun create(title: String, content: String?, isPublic: Boolean = false): Note
    suspend fun listPublic(page: Int = 0, size: Int = 20): List<Note>
    suspend fun delete(id: Long)
    suspend fun listTrash(): List<Note>
    suspend fun restore(id: Long): Note
    suspend fun deletePermanently(id: Long)
    suspend fun getById(id: Long): Note
    suspend fun update(id: Long, title: String, content: String?, isPublic: Boolean = false): Note
    suspend fun search(query: String, page: Int = 0, size: Int = 20): List<Note>
    suspend fun attachCategory(noteId: Long, categoryId: Long)
    suspend fun detachCategory(noteId: Long, categoryId: Long)
    fun pendingCount(): Flow<Int>
}
