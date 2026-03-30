package com.learner.apps.notes.models

data class UserResponse(
    val user: User,
    val token: String,
)