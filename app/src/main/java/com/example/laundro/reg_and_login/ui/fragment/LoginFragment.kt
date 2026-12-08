package com.example.laundro.reg_and_login.ui.fragment

import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.laundro.R
import com.example.laundro.databinding.LoginFragmentBinding
import com.example.laundro.reg_and_login.ui.utils.GoogleSignInClient
import com.example.laundro.reg_and_login.ui.utils.HideButtonProcessor
import com.example.laundro.reg_and_login.ui.utils.Resource
import com.example.laundro.reg_and_login.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.getValue

class LoginFragment : Fragment(), KoinComponent {
    private val viewModel: AuthViewModel by viewModel()
    private val googleSignInClient: GoogleSignInClient by inject()
    private var _binding: LoginFragmentBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = LoginFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.emailEditText.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.emailInputLayout.hint = "Почта"
            } else if(binding.emailEditText.text.isNullOrEmpty()) {
                binding.emailInputLayout.hint = "Адрес электронной почты"
            }
        }

        binding.passwordEditText.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.passwordInputLayout.hint = "Пароль"
            } else if (binding.passwordEditText.text.isNullOrEmpty()) {
                binding.passwordInputLayout.hint = "Введите пароль"
            }
        }

        binding.passwordHideBtn.setOnClickListener {
            HideButtonProcessor.processHideButton(binding.passwordEditText, binding.passwordHideBtn)
        }

        binding.emailEditText.doAfterTextChanged { validateInputs() }
        binding.passwordEditText.doAfterTextChanged { validateInputs() }

        binding.googleLogin.setOnClickListener {
            lifecycleScope.launch {
                val idToken = try {
                    googleSignInClient.getIdToken(requireActivity())
                } catch (e: GetCredentialCancellationException) {
                    return@launch
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), e.message, Toast.LENGTH_LONG).show()
                    return@launch
                }

                viewModel.loginWithGoogle(idToken).observe(viewLifecycleOwner) { state ->
                    when (state) {
                        is Resource.Loading -> {
                            Toast.makeText(requireContext(), "Идёт процесс входа", Toast.LENGTH_LONG).show()
                        }
                        is Resource.Success -> {
                            findNavController().navigate(R.id.action_loginFragment_to_mainFragment)
                        }
                        is Resource.Error -> {
                            Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }

        binding.loginBtn.setOnClickListener {
            viewModel.login(binding.emailEditText.text.toString(), binding.passwordEditText.text.toString()).observe(viewLifecycleOwner) { state ->
                when (state) {
                    is Resource.Loading -> {
                        Toast.makeText(requireContext(), "Идёт процесс проверки данных", Toast.LENGTH_LONG).show()
                    }
                    is Resource.Success -> {
                        findNavController().navigate(R.id.action_loginFragment_to_mainFragment)
                    }
                    is Resource.Error -> {
                        Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        binding.backBtn.setOnClickListener { findNavController().navigateUp() }
    }

    private fun validateInputs() {
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString()

        val isEmailValid = email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
        val isPasswordNotEmpty = password.isNotEmpty()

        binding.loginBtn.isEnabled = isEmailValid && isPasswordNotEmpty

        if (binding.loginBtn.isEnabled) {
            binding.loginBtn.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), R.color.lilac)
            )
        } else {
            binding.loginBtn.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), R.color.gray_middle)
            )
        }
    }
}