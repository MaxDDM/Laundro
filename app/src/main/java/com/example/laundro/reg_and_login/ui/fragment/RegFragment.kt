package com.example.laundro.reg_and_login.ui.fragment

import android.content.res.ColorStateList
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.fragment.app.Fragment
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.laundro.R
import com.example.laundro.databinding.RegisterFragmentBinding
import com.example.laundro.reg_and_login.ui.utils.GoogleSignInClient
import com.example.laundro.reg_and_login.ui.utils.HideButtonProcessor
import com.example.laundro.reg_and_login.ui.utils.Resource
import com.example.laundro.reg_and_login.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class RegFragment : Fragment(), KoinComponent {
    private val viewModel: AuthViewModel by viewModel()
    private val googleSignInClient: GoogleSignInClient by inject()
    private var _binding: RegisterFragmentBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = RegisterFragmentBinding.inflate(inflater, container, false)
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
                binding.passwordInputLayout.hint = "Придумай пароль"
            }
        }

        binding.repeatPasswordEditText.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.repeatPasswordInputLayout.hint = "Пароль"
            } else if (binding.repeatPasswordEditText.text.isNullOrEmpty()) {
                binding.repeatPasswordInputLayout.hint = "Повтори пароль"
            }
        }

        binding.passwordHideBtn.setOnClickListener {
            HideButtonProcessor.processHideButton(binding.passwordEditText, binding.passwordHideBtn)
        }

        binding.repeatPasswordHideBtn.setOnClickListener {
            HideButtonProcessor.processHideButton(binding.repeatPasswordEditText, binding.repeatPasswordHideBtn)
        }

        binding.agreementCheckbox.text = prepareCheckBox(getString(R.string.agreement), "Политикой конфиденциальности")
        binding.agreementCheckbox.movementMethod = LinkMovementMethod.getInstance()

        binding.emailEditText.doAfterTextChanged { validateInputs() }
        binding.passwordEditText.doAfterTextChanged { validateInputs() }
        binding.repeatPasswordEditText.doAfterTextChanged { validateInputs() }

        binding.agreementCheckbox.setOnCheckedChangeListener { _, _ ->
            validateInputs()
        }

        binding.googleReg.setOnClickListener {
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
                            findNavController().navigate(R.id.action_regFragment_to_mainFragment)
                        }
                        is Resource.Error -> {
                            Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }

        binding.regBtn.setOnClickListener {
            if (viewModel.getCurrentUser() == null) {
                viewModel.register(
                    binding.emailEditText.text.toString(),
                    binding.passwordEditText.text.toString()
                ).observe(viewLifecycleOwner) { state ->
                    when (state) {
                        is Resource.Loading -> {
                            Toast.makeText(
                                requireContext(),
                                "Идёт процесс регистрации",
                                Toast.LENGTH_LONG
                            ).show()
                        }

                        is Resource.Success -> {
                            isEmailVerified()
                        }

                        is Resource.Error -> {
                            Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG)
                                .show()
                        }
                    }
                }
            } else {
                isEmailVerified()
            }
        }

        binding.backBtn.setOnClickListener { findNavController().navigateUp() }
    }

    private fun prepareCheckBox(fullText: String, targetPhrase: String) : SpannableString {
        val spannable = SpannableString(fullText)

        val startIndex = fullText.indexOf(targetPhrase)
        val endIndex = startIndex + targetPhrase.length

        if (startIndex != -1) {
            val clickableSpan = object : ClickableSpan() {
                override fun onClick(widget: View) {
                    widget.cancelPendingInputEvents()

                    // Переход на фрагмент политики конфиденциальности
                }

                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    ds.isUnderlineText = true
                    ds.color = ContextCompat.getColor(requireContext(), R.color.gray)
                }
            }

            spannable.setSpan(clickableSpan, startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        return spannable
    }

    private fun validateInputs() {
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString()
        val repeatPassword = binding.repeatPasswordEditText.text.toString()
        val isChecked = binding.agreementCheckbox.isChecked

        val isEmailValid = email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
        val isPasswordNotEmpty = password.isNotEmpty()

        val doPasswordsMatch = password == repeatPassword && password.isNotEmpty()

        binding.regBtn.isEnabled = isEmailValid && isPasswordNotEmpty && doPasswordsMatch && isChecked

        if (binding.regBtn.isEnabled) {
            binding.regBtn.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), R.color.lilac)
            )
        } else {
            binding.regBtn.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), R.color.gray_middle)
            )
        }
    }

    private fun isEmailVerified() {
        viewModel.isEmailVerified().observe(viewLifecycleOwner) { state ->
            when(state) {
                is Resource.Success -> {
                    if (state.data == true) {
                        findNavController().navigate(R.id.action_regFragment_to_mainFragment)
                    } else {
                        findNavController().navigate(R.id.action_regFragment_to_emailVerifyFragment)
                    }
                }

                is Resource.Error -> {
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                }

                else -> {}
            }
        }
    }
}