package com.example.noteshare.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

// Banco de dados local Room — armazena notas pendentes criadas sem internet
@Database(entities = [PendingNoteEntity::class], version = 1, exportSchema = false)
abstract class NoteShareDatabase : RoomDatabase() {
    abstract fun pendingNoteDao(): PendingNoteDao
}
