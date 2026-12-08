package com.example.laundro.main.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.laundro.R
import com.example.laundro.databinding.MainFragmentBinding
import com.example.laundro.databinding.StartFragmentBinding
import com.example.laundro.reg_and_login.ui.utils.Resource

class MainFragment : Fragment() {
    private lateinit var binding: MainFragmentBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = MainFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.addClothBtn1.setOnClickListener { findNavController().navigate(R.id.action_mainFragment_to_addClothFragment) }

        binding.bottomNavigationView.itemIconTintList = null
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNavigationView) { view, insets ->
            view.setPadding(0, 0, 0, 0)
            insets
        }
    }
}