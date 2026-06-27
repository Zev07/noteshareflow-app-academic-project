package com.example.noteshare.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingNoteDao {

    @Insert
    suspend fun insert(note: PendingNoteEntity): Long

    @Query("SELECT * FROM pending_notes ORDER BY createdAt ASC")
    suspend fun getAll(): List<PendingNoteEntity>

    @Query("SELECT COUNT(*) FROM pending_notes")
    fun countFlow(): Flow<Int>

    @Query("DELETE FROM pending_notes WHERE localId IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Query("DELETE FROM pending_notes")
    suspend fun deleteAll()
}
