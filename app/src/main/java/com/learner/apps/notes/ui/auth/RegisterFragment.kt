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
import com.learner.apps.notes.databinding.FragmentRegisterBinding
import com.learner.apps.notes.local.TokenManager
import com.learner.apps.notes.models.UserRequest
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val authViewModel by viewModels<AuthViewModel>()

    @Inject
    internal lateinit var tokenManager: TokenManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                tokenManager.tokenFlow.collect { token ->
                    if (token != null && findNavController().currentDestination?.id == R.id.registerFragment) {
                        findNavController().navigate(R.id.action_registerFragment_to_mainFragment)
                    }
                }
            }
        }

        binding.buttonSignUp.setOnClickListener {
            val validationResult = validateUserResponse()
            if (validationResult.first) {
                val userRequest = getUserRequest()
                authViewModel.registerUser(
                    UserRequest(
                        userRequest.username,
                        userRequest.email,
                        userRequest.password
                    )
                )
            } else {
                binding.textError.text = validationResult.second
            }
        }
        binding.buttonLogin.setOnClickListener {
            if (findNavController().currentDestination?.id == R.id.registerFragment) {
                findNavController().navigate(R.id.action_registerFragment_to_loginFragment)
            }
        }
        bindObserver()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun bindObserver() {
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

    private fun validateUserResponse(): Pair<Boolean, String> {
        val userRequest = getUserRequest()
        return authViewModel.validateUserCredentials(
            userRequest.username,
            userRequest.email,
            userRequest.password,
            AuthViewModel.AuthMode.REGISTER
        )
    }

    private fun getUserRequest(): UserRequest {
        val emailAddress = binding.textEmail.text.toString()
        val password = binding.textPassword.text.toString()
        val username = binding.textUsername.text.toString()
        return UserRequest(username, emailAddress, password)
    }
}
