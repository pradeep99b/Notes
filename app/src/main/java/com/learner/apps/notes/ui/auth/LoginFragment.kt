package com.learner.apps.notes.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.learner.apps.notes.R
import com.learner.apps.notes.databinding.FragmentLoginBinding
import com.learner.apps.notes.local.TokenManager
import com.learner.apps.notes.models.UserRequest
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val authViewModel by viewModels<AuthViewModel>()

    @Inject
    lateinit var tokenManager: TokenManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                tokenManager.tokenFlow.collect { token ->
                    if (token != null && findNavController().currentDestination?.id == R.id.loginFragment) {
                        findNavController().navigate(R.id.action_loginFragment_to_mainFragment)
                    }
                }
            }
        }

        binding.buttonLogin.setOnClickListener {
            val validationResult = validateUserResponse()
            if (validationResult.first) {
                authViewModel.loginUser(getUserRequest())
            } else {
                binding.textError.text = validationResult.second
            }
        }

        binding.buttonSignUp.setOnClickListener {
            findNavController().popBackStack()
        }

        bindObservers()
    }

    private fun bindObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                authViewModel.uiState.collect { state ->
                    binding.progressBar.isVisible = state is AuthState.Loading
                    when (state) {
                        is AuthState.Success -> {
                            // Navigation is handled by tokenFlow collector in onViewCreated
                        }
                        is AuthState.Error -> {
                            binding.textError.text = state.message
                        }
                        else -> {}
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun validateUserResponse(): Pair<Boolean, String> {
        val userRequest = getUserRequest()
        return authViewModel.validateUserCredentials(
            userRequest.username,
            userRequest.email,
            userRequest.password,
            AuthViewModel.AuthMode.LOGIN
        )
    }

    private fun getUserRequest(): UserRequest {
        val emailAddress = binding.textEmail.text.toString()
        val password = binding.textPassword.text.toString()
        return UserRequest("", emailAddress, password)
    }
}
