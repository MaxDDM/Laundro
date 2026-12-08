package com.example.laundro.reg_and_login.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.laundro.R
import com.example.laundro.databinding.EmailVerifyFragmentBinding
import com.example.laundro.databinding.LoginFragmentBinding
import com.example.laundro.reg_and_login.ui.utils.Resource
import com.example.laundro.reg_and_login.ui.viewmodel.AuthViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import kotlin.getValue

class EmailVerifyFragment : DialogFragment(R.layout.email_verify_fragment) {
    private val viewModel: AuthViewModel by viewModel()
    private var _binding: EmailVerifyFragmentBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = EmailVerifyFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sendEmail()

        binding.repeatBtn.setOnClickListener {
            sendEmail()
        }

        binding.closeBtn.setOnClickListener { findNavController().navigateUp() }
    }

    private fun sendEmail() {
        viewModel.sendVerificationEmail().observe(viewLifecycleOwner) { state ->
            when (state) {
                is Resource.Loading -> {
                    Toast.makeText(requireContext(), "Идёт процесс отправки", Toast.LENGTH_LONG).show()
                }

                is Resource.Success -> {
                    Toast.makeText(requireContext(), "Письмо отправлено", Toast.LENGTH_LONG).show()
                }
                is Resource.Error -> {
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}