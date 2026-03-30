package com.learner.apps.notes.api

import com.learner.apps.notes.models.UserRequest
import com.learner.apps.notes.models.UserResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface UserAPI {
    @POST("/users/signup")
    suspend fun signUp(@Body userRequest: UserRequest): Response<UserResponse>

    @POST("/users/signin")
    suspend fun signIn( @Body userRequest: UserRequest): Response<UserResponse>
}