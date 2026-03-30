package com.learner.apps.notes.ui.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.common.flogger.FluentLogger
import com.learner.apps.notes.NetworkResult
import com.learner.apps.notes.local.TokenManager
import com.learner.apps.notes.models.UserRequest
import com.learner.apps.notes.models.UserResponse
import com.learner.apps.notes.repository.UserRepository
import com.learner.apps.notes.utils.Helper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.regex.Pattern
import javax.inject.Inject

sealed class AuthState {
    object Initial : AuthState()
    object Loading : AuthState()
    data class Success(val userResponse: UserResponse) : AuthState()
    data class Error(val message: String) : AuthState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val logger = FluentLogger.forEnclosingClass()

    private val PASSWORD_PATTERN: Pattern = Pattern.compile(
        "^" +
                "(?=.*[@#$%^&+=])" +  // at least 1 special character
                "(?=\\S+$)" +  // no white spaces
                ".{5,}" +  // at least 5 characters
                "$"
    )

    private val _uiState = MutableStateFlow<AuthState>(AuthState.Initial)
    val uiState: StateFlow<AuthState> = _uiState.asStateFlow()

    fun registerUser(userRequest: UserRequest) {
        viewModelScope.launch {
            _uiState.value = AuthState.Loading
            val hashedRequest =
                userRequest.copy(password = Helper.hashPassword(userRequest.password))
            when (val response = userRepository.registerUser(hashedRequest)) {
                is NetworkResult.Success -> {
                    response.data?.let {
                        tokenManager.saveUserAuthData(it.token, it.user.username, it.user.email, it.user.Id)
                        _uiState.value = AuthState.Success(it)
                        logger.atInfo().log("User registered successfully: %s", it.user.username)
                    } ?: run {
                        logger.atSevere().log("Registration success but empty response body")
                        _uiState.value = AuthState.Error("Something went wrong. Please try again.")
                    }
                }
                is NetworkResult.Error -> {
                    logger.atWarning().log("Registration failed: %s", response.message)
                    _uiState.value = AuthState.Error("Registration failed. Please try again later.")
                }
                is NetworkResult.Loading -> {
                    _uiState.value = AuthState.Loading
                }
            }
        }
    }

    fun loginUser(userRequest: UserRequest) {
        viewModelScope.launch {
            _uiState.value = AuthState.Loading
            val hashedRequest =
                userRequest.copy(password = Helper.hashPassword(userRequest.password))
            when (val response = userRepository.loginUser(hashedRequest)) {
                is NetworkResult.Success -> {
                    response.data?.let {
                        tokenManager.saveUserAuthData(it.token, it.user.username, it.user.email, it.user.Id)
                        _uiState.value = AuthState.Success(it)
                        logger.atInfo().log("User logged in successfully: %s", it.user.username)
                    } ?: run {
                        logger.atSevere().log("Login success but empty response body")
                        _uiState.value = AuthState.Error("Something went wrong. Please try again.")
                    }
                }
                is NetworkResult.Error -> {
                    logger.atWarning().log("Login failed: %s", response.message)
                    _uiState.value = AuthState.Error("Login failed. Check your credentials.")
                }
                is NetworkResult.Loading -> {
                    _uiState.value = AuthState.Loading
                }
            }
        }
    }

    fun validateUserCredentials(
        userName: String,
        email: String,
        password: String,
        entryPoint: AuthMode
    ): Pair<Boolean, String> {
        var result = Pair(true, "")
        if (email.isEmpty() || password.isEmpty() || (entryPoint == AuthMode.REGISTER && userName.isEmpty())) {
            result = Pair(false, "Please provide the credentials")
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            result = Pair(false, "Email is invalid")
        } else if (!PASSWORD_PATTERN.matcher(password).matches()) {
            result = Pair(false, "Password should be greater than 5 characters and contain" +
                    " at least one special character")
        }
        
        if (!result.first) {
            logger.atInfo().log("Credential validation failed: %s", result.second)
        }
        return result
    }

    enum class AuthMode {
        REGISTER,
        LOGIN
    }
}
