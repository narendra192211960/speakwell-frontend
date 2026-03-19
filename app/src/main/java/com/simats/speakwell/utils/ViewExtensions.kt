package com.simats.speakwell.utils

import android.annotation.SuppressLint
import android.text.InputType
import android.view.MotionEvent
import android.widget.EditText
import com.simats.speakwell.R

@SuppressLint("ClickableViewAccessibility")
fun EditText.setupPasswordToggle() {
    var isPasswordVisible = false

    this.setOnTouchListener { _, event ->
        val drawableEnd = 2
        if (event.action == MotionEvent.ACTION_UP) {
            val rightDrawable = compoundDrawablesRelative[drawableEnd] ?: compoundDrawables[drawableEnd]
            if (rightDrawable != null && event.rawX >= (right - rightDrawable.bounds.width() - paddingEnd - 20)) { // 20px extra touch target
                isPasswordVisible = !isPasswordVisible

                // Save cursor position
                val cursorPosition = selectionStart

                // Update input type and icon
                if (isPasswordVisible) {
                    inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, R.drawable.ic_visibility, 0)
                } else {
                    inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                    setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, R.drawable.ic_visibility_off, 0)
                }

                // Restore cursor position
                if (cursorPosition >= 0) {
                    setSelection(cursorPosition)
                }
                
                // Ensure standard font
                typeface = android.graphics.Typeface.DEFAULT
                
                return@setOnTouchListener true
            }
        }
        false
    }
}
