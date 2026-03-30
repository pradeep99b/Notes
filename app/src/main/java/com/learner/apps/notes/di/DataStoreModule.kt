package com.learner.apps.notes.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import com.learner.apps.notes.local.UserPreferencesSerializer
import com.learner.apps.notes.proto.UserPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    private val Context.userPreferencesStore: DataStore<UserPreferences> by dataStore(
        fileName = "user_prefs.pb",
        serializer = UserPreferencesSerializer
    )

    @Singleton
    @Provides
    fun provideUserPreferencesStore(@ApplicationContext context: Context): DataStore<UserPreferences> {
        return context.userPreferencesStore
    }
}
