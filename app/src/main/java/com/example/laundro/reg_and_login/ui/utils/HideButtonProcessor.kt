package com.example.laundro.reg_and_login.ui.utils

import android.widget.ImageButton
import com.example.laundro.R
import com.google.android.material.textfield.TextInputEditText

class HideButtonProcessor {
    companion object {
        fun processHideButton(editText: TextInputEditText, button: ImageButton) {
            if (editText.inputType == (android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
                editText.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                button.setImageResource(R.drawable.ic_hide)
            } else {
                editText.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                button.setImageResource(R.drawable.ic_hide_pressed)
            }

            editText.setSelection(editText.text?.length ?: 0)
        }
    }
}