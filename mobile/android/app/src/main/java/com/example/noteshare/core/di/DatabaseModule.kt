package com.example.noteshare.core.di

import android.content.Context
import androidx.room.Room
import androidx.work.WorkManager
import com.example.noteshare.data.local.NoteShareDatabase
import com.example.noteshare.data.local.PendingNoteDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NoteShareDatabase =
        Room.databaseBuilder(context, NoteShareDatabase::class.java, "noteshare.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun providePendingNoteDao(db: NoteShareDatabase): PendingNoteDao =
        db.pendingNoteDao()

    @Provides
    @Singleton
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager =
        WorkManager.getInstance(context)
}
