package com.learner.apps.notes.local

import androidx.datastore.core.DataStore
import com.learner.apps.notes.proto.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TokenManager @Inject constructor(
    private val dataStore: DataStore<UserPreferences>
) {

    val tokenFlow: Flow<String?> = dataStore.data
        .map { preferences ->
            preferences.token.ifEmpty { null }
        }

    val usernameFlow: Flow<String?> = dataStore.data
        .map { preferences ->
            preferences.username.ifEmpty { null }
        }

    val emailFlow: Flow<String?> = dataStore.data
        .map { preferences ->
            preferences.email.ifEmpty { null }
        }

    val userIdFlow: Flow<String?> = dataStore.data
        .map { preferences ->
            preferences.userId.ifEmpty { null }
        }

    suspend fun saveUserAuthData(token: String, username: String, email: String, userId: String) {
        dataStore.updateData { currentPreferences ->
            currentPreferences.toBuilder()
                .setToken(token)
                .setUsername(username)
                .setEmail(email)
                .setUserId(userId)
                .build()
        }
    }

    suspend fun deleteToken() {
        dataStore.updateData { currentPreferences ->
            currentPreferences.toBuilder()
                .clearToken()
                .clearUsername()
                .clearEmail()
                .clearUserId()
                .build()
        }
    }
}
