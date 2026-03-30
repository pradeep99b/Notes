package com.learner.apps.notes.repository

import com.learner.apps.notes.NetworkResult
import com.learner.apps.notes.models.UserRequest
import com.learner.apps.notes.models.UserResponse
import dagger.hilt.android.HiltAndroidApp

interface UserRepository {

    suspend fun registerUser(userRequest: UserRequest): NetworkResult<UserResponse>

    suspend fun loginUser(userRequest: UserRequest): NetworkResult<UserResponse>
}


// When building repository, we should consider following specific technical requirements:
//
// - Abstraction via Interfaces: Define a UserRepository or NoteRepository as an interface in the
// Domain layer. This ensures the ViewModel depends on an abstraction rather than a concrete
// implementation (Retrofit or Room). (Offline support)
//
// - Single Responsibility Principle (SRP): The repository should only handle data logic.
// It should not contain business rules (Use Cases) or UI logic (Context, Strings, or Toasts).
//
// - Statelessness: Repositories should not hold state. They should return data through suspend
// functions or Flow/LiveData. Storing user data or tokens inside a repository variable is a "leaky"
// design; use a separate TokenManager or DataStore for that.
//
// - Source of Truth Management (Mediator): The repository must coordinate between multiple data
// sources. For example, it should check the local Room database first, and only if data is missing
// or stale, trigger a network call via Retrofit.
//
// - Threading Control: Always force data operations onto a background thread. Use
// withContext(Dispatchers.IO) within the repository implementation so the ViewModel doesn't have to
// worry about blocking the Main thread.
//
// - Mapping Data Models: Keep the API/Network Models (like UserResponse) separate from Domain
// Models. The repository should map the JSON-friendly DTOs (Data Transfer Objects) into clean
// Kotlin objects before passing them to the ViewModel.
//
// - Error Transformation: Convert low-level technical errors (like 404 Not Found or
// SocketTimeoutException) into high-level, sealed results
// (like NetworkResult.Error("Check your connection")) that the UI can easily interpret.
//
// - Dependency Injection (DI): All data sources (API services, DAOs) should be injected into the
// repository constructor (via Hilt/Dagger). Never instantiate Retrofit or Room directly inside the
// repository class.