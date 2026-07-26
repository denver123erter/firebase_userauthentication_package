package com.example.authmodule.ui.verifyemail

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
import com.example.authmodule.databinding.FragmentVerifyEmailBinding
import com.example.authmodule.util.UiState
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class VerifyEmailFragment : Fragment() {

    private var _binding: FragmentVerifyEmailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: VerifyEmailViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVerifyEmailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnCheckVerification.setOnClickListener {
            viewModel.checkEmailVerification()
        }

        binding.btnResendEmail.setOnClickListener {
            viewModel.resendVerificationEmail()
        }

        binding.tvLogout.setOnClickListener {
            viewModel.logout()
        }

        setupObservers()
    }

    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.verifyEmailState.collectLatest { state ->
                binding.progressBar.isVisible = state is UiState.Loading
                binding.btnCheckVerification.isEnabled = state !is UiState.Loading
                binding.btnResendEmail.isEnabled = state !is UiState.Loading

                when (state) {
                    is UiState.Success -> {
                        Snackbar.make(binding.root, "Verification action successful", Snackbar.LENGTH_SHORT).show()
                    }
                    is UiState.Error -> {
                        Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                    }
                    else -> {}
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.navigationEvent.collectLatest { event ->
                when (event) {
                    is VerifyEmailNavigationEvent.NavigateToHome -> {
                        findNavController().navigate(R.id.action_verifyEmailFragment_to_homeFragment)
                    }
                    is VerifyEmailNavigationEvent.NavigateToLogin -> {
                        findNavController().navigate(R.id.action_verifyEmailFragment_to_loginFragment)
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
