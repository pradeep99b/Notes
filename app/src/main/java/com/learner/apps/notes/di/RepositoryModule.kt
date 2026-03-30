package com.learner.apps.notes.di

import com.learner.apps.notes.repository.NoteRepository
import com.learner.apps.notes.repository.NoteRepositoryImpl
import com.learner.apps.notes.repository.NotionRepository
import com.learner.apps.notes.repository.NotionRepositoryImpl
import com.learner.apps.notes.repository.UserRepository
import com.learner.apps.notes.repository.UserRepositoryImpl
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
    abstract fun bindUserRepository(userRepositoryImpl: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    abstract fun bindNotionRepository(notionRepositoryImpl: NotionRepositoryImpl): NotionRepository

    @Binds
    @Singleton
    abstract fun bindNoteRepository(noteRepositoryImpl: NoteRepositoryImpl): NoteRepository
}
