package com.learner.apps.notes.di

import com.learner.apps.notes.api.NoteAPI
import com.learner.apps.notes.api.NotionAPI
import com.learner.apps.notes.api.UserAPI
import com.learner.apps.notes.utils.constants.BASE_URL
import com.learner.apps.notes.utils.constants.NOTION_BASE_URL
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class NetworkModule {

    @Singleton
    @Provides
    @Named("NotesRetrofit")
    fun providesRetrofit(): Retrofit {
        return Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl(BASE_URL).build()
    }

    @Singleton
    @Provides
    @Named("NotionRetrofit")
    fun providesNotionRetrofit(): Retrofit {
        return Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl(NOTION_BASE_URL).build()
    }

    @Singleton
    @Provides
    fun providesUserAPI(@Named("NotesRetrofit") retrofit: Retrofit): UserAPI {
        return retrofit.create(UserAPI::class.java)
    }

    @Singleton
    @Provides
    fun providesNoteAPI(@Named("NotesRetrofit") retrofit: Retrofit): NoteAPI {
        return retrofit.create(NoteAPI::class.java)
    }

    @Singleton
    @Provides
    fun providesNotionAPI(@Named("NotionRetrofit") retrofit: Retrofit): NotionAPI {
        return retrofit.create(NotionAPI::class.java)
    }
}