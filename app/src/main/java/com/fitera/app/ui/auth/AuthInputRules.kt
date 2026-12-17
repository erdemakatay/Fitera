package com.fitera.app.ui.auth

private val EmailPattern = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")


object AuthInputRules {
    const val MinPasswordLength = 8

    fun isValidEmail(email: String): Boolean = EmailPattern.matches(email.trim())

    fun isValidPassword(password: String): Boolean = password.length >= MinPasswordLength
}
