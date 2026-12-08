package com.example.laundro.reg_and_login.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.laundro.R
import com.example.laundro.databinding.StartFragmentBinding
import com.example.laundro.reg_and_login.ui.utils.Resource
import com.example.laundro.reg_and_login.ui.viewmodel.AuthViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import kotlin.getValue

class StartFragment : Fragment() {
    private val viewModel: AuthViewModel by viewModel()
    private lateinit var binding: StartFragmentBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = StartFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.isUserAuthorized().observe(viewLifecycleOwner) { state ->
            if(state is Resource.Success && state.data == true) {
                findNavController().navigate(R.id.action_startFragment_to_mainFragment)
            }
        }

        binding.loginBtn.setOnClickListener {
            findNavController().navigate(R.id.action_startFragment_to_loginFragment)
        }

        binding.regBtn.setOnClickListener {
            findNavController().navigate(R.id.action_startFragment_to_regFragment)
        }

        binding.noRegBtn.setOnClickListener {
            findNavController().navigate(R.id.action_startFragment_to_mainFragment)
            //уточнить, что без реги
        }
    }
}