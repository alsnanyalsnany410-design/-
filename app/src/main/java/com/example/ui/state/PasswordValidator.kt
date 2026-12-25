package com.example.ui.state

/**
 * Validates passwords for SMART SOLAR registration and login.
 * Registration requires at least 8 characters (digits, English letters, and symbols allowed).
 * Login accepts any non-empty password so legacy accounts continue working.
 * Never logs, trims, mutates, or stores passwords.
 */
object PasswordValidator {
    const val MIN_REGISTRATION_LENGTH = 8

    /**
     * Validates a password for registration (minimum 8 characters).
     * Allows digits, English letters, symbols, and any characters without modifying input.
     * Returns null when valid, or a clear Arabic validation message otherwise.
     */
    fun validateRegistrationPassword(password: String): String? = when {
        password.isEmpty() -> "يرجى إدخال كلمة المرور."
        password.isBlank() -> "كلمة المرور يجب ألا تكون مسافات فقط."
        password.length < MIN_REGISTRATION_LENGTH ->
            "كلمة المرور يجب ألا تقل عن 8 أحرف (تم إدخال ${password.length})."
        else -> null
    }

    /**
     * Ensures password confirmation matches the entered password exactly.
     */
    fun validatePasswordConfirmation(password: String, confirmPassword: String): String? = when {
        confirmPassword.isEmpty() -> "يرجى تأكيد كلمة المرور."
        password != confirmPassword -> "كلمتا المرور غير متطابقتين."
        else -> null
    }

    /**
     * Validates a login password WITHOUT enforcing the 8-character registration minimum,
     * so legacy accounts with shorter passwords continue working as accepted by PHP.
     */
    fun validateLoginPassword(password: String): String? =
        if (password.isBlank()) "يرجى إدخال كلمة المرور." else null

    fun isValidRegistrationPassword(password: String): Boolean =
        password.isNotBlank() && password.length >= MIN_REGISTRATION_LENGTH
}
