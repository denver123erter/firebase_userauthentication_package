package com.example.authmodule.ui.register

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.authmodule.R
import com.example.authmodule.databinding.FragmentRegisterBinding
import com.example.authmodule.util.UiState
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RegisterViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnRegister.setOnClickListener {
            viewModel.register(
                name = binding.etName.text.toString(),
                email = binding.etEmail.text.toString(),
                phone = binding.etPhone.text.toString(),
                password = binding.etPassword.text.toString(),
                confirmPass = binding.etConfirmPassword.text.toString()
            )
        }

        binding.tvLogin.setOnClickListener {
            findNavController().navigateUp()
        }

        setupObservers()
    }

    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.registerState.collectLatest { state ->
                binding.progressBar.isVisible = state is UiState.Loading
                binding.btnRegister.isEnabled = state !is UiState.Loading

                if (state is UiState.Error) {
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.nameError.collectLatest { binding.tilName.error = it }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.emailError.collectLatest { binding.tilEmail.error = it }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.phoneError.collectLatest { binding.tilPhone.error = it }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.passwordError.collectLatest { binding.tilPassword.error = it }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.confirmPasswordError.collectLatest { binding.tilConfirmPassword.error = it }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.navigationEvent.collectLatest { event ->
                when (event) {
                    is RegisterNavigationEvent.NavigateToVerifyEmail -> {
                        findNavController().navigate(R.id.action_registerFragment_to_verifyEmailFragment)
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
