package com.example.mynotes.di

import android.app.Application
import com.example.mynotes.data.datastore.UserPreferenceRepository
import com.example.mynotes.data.local.NoteAppDatabase
import com.example.mynotes.data.repository.NoteRepositoryImpl
import com.example.mynotes.data.repository.UserPreferenceRepositoryImpl
import com.example.mynotes.domain.repository.NoteRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun provideNoteDatabase(appContext: Application): NoteAppDatabase{
        return NoteAppDatabase.getInstance(appContext)
    }

    @Singleton
    @Provides
    fun provideNoteRepo(noteDb: NoteAppDatabase): NoteRepository{
        return NoteRepositoryImpl(noteDb.noteAppDao())
    }

    @Singleton
    @Provides
    fun provideUserPrefRepo(appContext: Application): UserPreferenceRepository{
        return UserPreferenceRepositoryImpl(appContext)
    }
}