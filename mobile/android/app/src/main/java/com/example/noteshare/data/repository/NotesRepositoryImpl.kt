package com.example.noteshare.data.repository

import com.example.noteshare.core.network.ConnectivityObserver
import com.example.noteshare.data.local.PendingNoteDao
import com.example.noteshare.data.local.PendingNoteEntity
import com.example.noteshare.data.remote.NotesApi
import com.example.noteshare.data.remote.dto.NoteRequestDto
import com.example.noteshare.data.remote.dto.NoteResponseDto
import com.example.noteshare.data.sync.SyncManager
import com.example.noteshare.domain.model.Category
import com.example.noteshare.domain.model.Note
import com.example.noteshare.domain.repository.NotesRepository
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import javax.inject.Inject

/**
 * Implementação do repositório de notas com suporte a offline.
 * - Online: operações vão direto para a API REST
 * - Offline: notas são salvas no Room (banco local) e sincronizadas quando a rede voltar
 * - Notas pendentes têm ID negativo para diferenciá-las das remotas
 */
class NotesRepositoryImpl @Inject constructor(
    private val api: NotesApi,              // Retrofit API para o servidor
    private val pendingDao: PendingNoteDao, // DAO Room para notas pendentes (offline)
    private val connectivity: ConnectivityObserver, // Observador de estado da rede
    private val syncManager: SyncManager   // Gerenciador de WorkManager para sync em background
) : NotesRepository {

    override suspend fun list(page: Int, size: Int): List<Note> {
        val remote = api.list(page = page, size = size).content.map { it.toDomain() }
        if (page == 0) {
            val pending = pendingDao.getAll().map { it.toDomain() }
            return pending + remote
        }
        return remote
    }

    override suspend fun create(title: String, content: String?, isPublic: Boolean): Note {
        return if (connectivity.isOnline) {
            try {
                api.create(NoteRequestDto(title = title, content = content, isPublic = isPublic)).toDomain()
            } catch (_: Exception) {
                saveOffline(title, content)
            }
        } else {
            saveOffline(title, content)
        }
    }

    override suspend fun listPublic(page: Int, size: Int): List<Note> =
        api.listPublic(page = page, size = size).content.map { it.toDomain() }

    private suspend fun saveOffline(title: String, content: String?): Note {
        val entity = PendingNoteEntity(title = title, content = content)
        val localId = pendingDao.insert(entity)
        syncManager.enqueueSync()
        return Note(
            id = -localId,
            title = title,
            content = content,
            authorName = "",
            createdAt = Instant.now(),
            updatedAt = null,
            isPending = true
        )
    }

    override suspend fun delete(id: Long) {
        if (id < 0) {
            pendingDao.deleteByIds(listOf(-id))
        } else {
            api.delete(id)
        }
    }

    override suspend fun listTrash(): List<Note> =
        api.trash().map { it.toDomain() }

    override suspend fun restore(id: Long): Note =
        api.restore(id).toDomain()

    override suspend fun deletePermanently(id: Long) {
        api.deletePermanent(id)
    }

    override suspend fun getById(id: Long): Note =
        api.getById(id).toDomain()

    override suspend fun update(id: Long, title: String, content: String?, isPublic: Boolean): Note =
        api.update(id, NoteRequestDto(title = title, content = content, isPublic = isPublic)).toDomain()

    override suspend fun search(query: String, page: Int, size: Int): List<Note> =
        api.search(query = query, page = page, size = size).content.map { it.toDomain() }

    override suspend fun attachCategory(noteId: Long, categoryId: Long) {
        api.attachCategory(noteId, categoryId)
    }

    override suspend fun detachCategory(noteId: Long, categoryId: Long) {
        api.detachCategory(noteId, categoryId)
    }

    override fun pendingCount(): Flow<Int> = pendingDao.countFlow()

    private fun NoteResponseDto.toDomain(): Note = Note(
        id = id,
        title = title,
        content = content,
        authorName = authorName,
        createdAt = parseInstant(createdAt),
        updatedAt = updatedAt?.let { parseInstant(it) },
        categories = categories.map { Category(it.id, it.name, it.color) },
        isPublic = isPublic ?: false
    )

    private fun PendingNoteEntity.toDomain(): Note = Note(
        id = -localId,
        title = title,
        content = content,
        authorName = "",
        createdAt = Instant.ofEpochMilli(createdAt),
        updatedAt = null,
        isPending = true
    )

    private fun parseInstant(raw: String): Instant = try {
        LocalDateTime.parse(raw).toInstant(ZoneOffset.UTC)
    } catch (_: Exception) {
        Instant.now()
    }
}
