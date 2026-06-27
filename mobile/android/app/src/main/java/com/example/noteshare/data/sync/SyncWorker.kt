package com.example.noteshare.data.sync

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.noteshare.data.local.PendingNoteDao
import com.example.noteshare.data.remote.NotesApi
import com.example.noteshare.data.remote.dto.NoteRequestDto
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Worker do WorkManager que sincroniza notas pendentes (criadas offline) com o servidor.
 * Executado automaticamente quando o dispositivo recupera conexão com a internet.
 * Envia todas as notas pendentes em batch via POST /api/notes/sync.
 * Em caso de falha, tenta novamente até 5 vezes com backoff exponencial.
 */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val dao: PendingNoteDao,
    private val api: NotesApi
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val pending = dao.getAll()
        if (pending.isEmpty()) return Result.success()

        return try {
            val requests = pending.map { NoteRequestDto(title = it.title, content = it.content) }
            api.syncNotes(requests)
            dao.deleteByIds(pending.map { it.localId })
            Log.d("SyncWorker", "Synced ${pending.size} notes")
            Result.success()
        } catch (e: Exception) {
            Log.e("SyncWorker", "Sync failed, will retry", e)
            if (runAttemptCount < 5) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val WORK_NAME = "note_sync"
    }
}
