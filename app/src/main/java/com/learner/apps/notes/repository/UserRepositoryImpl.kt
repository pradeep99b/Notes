package com.learner.apps.notes.repository

import com.google.firebase.auth.FirebaseAuth
import com.learner.apps.notes.NetworkResult
import com.learner.apps.notes.models.User
import com.learner.apps.notes.models.UserRequest
import com.learner.apps.notes.models.UserResponse
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) : UserRepository {

    override suspend fun registerUser(userRequest: UserRequest): NetworkResult<UserResponse> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(userRequest.email, userRequest.password).await()
            val firebaseUser = result.user
            if (firebaseUser != null) {
                val user = User(
                    createdAt = "",
                    V = 0,
                    Id = firebaseUser.uid,
                    email = firebaseUser.email ?: "",
                    username = userRequest.username,
                    updatedAt = ""
                )
                // In Firebase, we get a token via getIdToken
                val token = firebaseUser.getIdToken(false).await().token ?: ""
                NetworkResult.Success(UserResponse(user, token))
            } else {
                NetworkResult.Error("Registration failed")
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "An unknown error occurred")
        }
    }

    override suspend fun loginUser(userRequest: UserRequest): NetworkResult<UserResponse> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(userRequest.email, userRequest.password).await()
            val firebaseUser = result.user
            if (firebaseUser != null) {
                val user = User(
                    createdAt = "",
                    V = 0,
                    Id = firebaseUser.uid,
                    email = firebaseUser.email ?: "",
                    username = "", // Firebase doesn't store username by default
                    updatedAt = ""
                )
                val token = firebaseUser.getIdToken(false).await().token ?: ""
                NetworkResult.Success(UserResponse(user, token))
            } else {
                NetworkResult.Error("Login failed")
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "An unknown error occurred")
        }
    }
}
