package com.example.laundro.add_cloth.ui.fragment

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.doOnLayout
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.laundro.R
import com.example.laundro.databinding.AddClothFragmentBinding
import com.example.laundro.databinding.StartFragmentBinding
import com.example.laundro.reg_and_login.ui.utils.Resource
import kotlin.math.roundToInt

class AddClothFragment : Fragment() {
    private lateinit var binding: AddClothFragmentBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = AddClothFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val content = binding.scrollView.getChildAt(0)

        binding.scrollView.viewTreeObserver.addOnScrollChangedListener {
            updateIndicator(content)
        }

        binding.scrollThumb.doOnLayout {
            updateIndicator(content)
        }

        binding.scrollView.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            updateIndicator(content)
        }

        content.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            updateIndicator(content)
        }

        binding.closeBtn.setOnClickListener { findNavController().navigateUp() }

        var photoUri: Uri? = null
        binding.addClothPhotoBtn.setOnClickListener {
            val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                if (uri != null) {
                    photoUri = uri
                }
            }

            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }

    fun updateIndicator(content: View) {
        val viewportHeight = binding.scrollView.height - binding.scrollView.paddingTop - binding.scrollView.paddingBottom

        val scrollRange = (content.height - viewportHeight).coerceAtLeast(0)

        val indicatorTravel =
            (binding.scrollView.height - binding.scrollThumb.height).coerceAtLeast(0)

        if (scrollRange == 0) {
            binding.scrollThumb.visibility = View.INVISIBLE
            binding.scrollThumb.translationY = 0f
            return
        }

        binding.scrollThumb.visibility = View.VISIBLE

        val progress = (binding.scrollView.scrollY.toFloat() / scrollRange)
            .coerceIn(0f, 1f)

        binding.scrollThumb.translationY = progress * indicatorTravel
    }
}