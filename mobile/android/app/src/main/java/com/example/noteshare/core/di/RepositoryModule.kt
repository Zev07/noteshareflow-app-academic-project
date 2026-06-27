package com.example.noteshare.core.di

import com.example.noteshare.data.repository.AuthRepositoryImpl
import com.example.noteshare.data.repository.CategoriesRepositoryImpl
import com.example.noteshare.data.repository.NotesRepositoryImpl
import com.example.noteshare.data.repository.UsersRepositoryImpl
import com.example.noteshare.domain.repository.AuthRepository
import com.example.noteshare.domain.repository.CategoriesRepository
import com.example.noteshare.domain.repository.NotesRepository
import com.example.noteshare.domain.repository.UsersRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindNotesRepository(impl: NotesRepositoryImpl): NotesRepository

    @Binds
    @Singleton
    abstract fun bindUsersRepository(impl: UsersRepositoryImpl): UsersRepository

    @Binds
    @Singleton
    abstract fun bindCategoriesRepository(impl: CategoriesRepositoryImpl): CategoriesRepository
}
