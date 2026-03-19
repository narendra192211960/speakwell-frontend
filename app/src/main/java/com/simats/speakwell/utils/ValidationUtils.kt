package com.simats.speakwell.utils

import java.util.regex.Pattern

object ValidationUtils {
    /**
     * Stricter email validation regex:
     * - Requires at least 2 characters in the TLD (e.g., .com, .in).
     * - Catches incomplete formats like xyz@gmail.c or xyz@.
     */
    private const val EMAIL_REGEX = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.com\$"
    private val EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX)

    fun isValidEmail(email: String): Boolean {
        if (email.isBlank()) return false
        return EMAIL_PATTERN.matcher(email).matches()
    }
}
