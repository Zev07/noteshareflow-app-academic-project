package com.example.noteshare.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pending_notes")
data class PendingNoteEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val title: String,
    val content: String?,
    val createdAt: Long = System.currentTimeMillis()
)
