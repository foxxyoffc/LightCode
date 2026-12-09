package com.foxxy.lightcode.domain.logic

object Validation {
    private val usernameRegex = Regex("^[A-Za-z0-9_]{3,20}$")
    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun usernameError(username: String): String? = when {
        username.isBlank() -> "USERNAME_EMPTY"
        !usernameRegex.matches(username) -> "USERNAME_FORMAT"
        else -> null
    }

    fun emailError(email: String): String? = when {
        email.isBlank() -> "EMAIL_EMPTY"
        !emailRegex.matches(email) -> "EMAIL_FORMAT"
        else -> null
    }

    fun passwordError(password: String): String? = when {
        password.length < 8 -> "PASSWORD_SHORT"
        password.none { it.isDigit() } -> "PASSWORD_NO_DIGIT"
        password.none { it.isLetter() } -> "PASSWORD_NO_LETTER"
        else -> null
    }

    fun passwordStrength(password: String): Int {
        var score = 0
        if (password.length >= 8) score++
        if (password.length >= 12) score++
        if (password.any { it.isDigit() }) score++
        if (password.any { it.isLowerCase() } && password.any { it.isUpperCase() }) score++
        if (password.any { !it.isLetterOrDigit() }) score++
        return score.coerceIn(0, 5)
    }
}
