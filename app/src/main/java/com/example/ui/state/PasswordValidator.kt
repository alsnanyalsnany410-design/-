package com.example.ui.state

/**
 * Validates and sanitizes the new 6-digit numeric password requirement for SMART SOLAR.
 * Never logs or stores passwords.
 */
object PasswordValidator {
    const val REQUIRED_LENGTH = 6
    private val SIX_DIGITS_REGEX = Regex("^[0-9]{6}$")

    /**
     * Keeps only ASCII digits 0..9 and caps the length at 6 characters.
     */
    fun sanitizePinInput(raw: String): String =
        raw.filter { it in '0'..'9' }.take(REQUIRED_LENGTH)

    /**
     * Returns null when valid, or a clear Arabic validation message otherwise.
     */
    fun validateSixDigitPin(pin: String): String? = when {
        pin.isEmpty() -> "يرجى إدخال كلمة المرور المكونة من 6 أرقام."
        pin.any { it !in '0'..'9' } -> "كلمة المرور يجب أن تحتوي على أرقام فقط من 0 إلى 9 (بدون حروف أو رموز)."
        pin.length < REQUIRED_LENGTH -> "كلمة المرور يجب أن تتكون من 6 أرقام بالضبط (تم إدخال ${pin.length})."
        pin.length > REQUIRED_LENGTH -> "كلمة المرور يجب ألا تزيد عن 6 أرقام."
        !SIX_DIGITS_REGEX.matches(pin) -> "كلمة المرور غير صالحة. أدخل 6 أرقام فقط مثل: 123456."
        else -> null
    }

    fun isValidSixDigitPin(pin: String): Boolean = SIX_DIGITS_REGEX.matches(pin)
}
