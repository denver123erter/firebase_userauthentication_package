package com.example.authmodule.domain.validation

import java.util.regex.Pattern

object Validator {

    // Name: 3 - 50 characters
    fun validateName(name: String?): ValidationResult {
        if (name.isNullOrBlank()) {
            return ValidationResult(false, "Name cannot be empty")
        }
        val trimmed = name.trim()
        if (trimmed.length < 3) {
            return ValidationResult(false, "Name must be at least 3 characters")
        }
        if (trimmed.length > 50) {
            return ValidationResult(false, "Name cannot exceed 50 characters")
        }
        return ValidationResult(true)
    }

    // Email format validation
    private val EMAIL_PATTERN = Pattern.compile(
        "[a-zA-Z0-9\\+\\.\\_\\%\\-\\+]{1,256}" +
                "\\@" +
                "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}" +
                "(" +
                "\\." +
                "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25}" +
                ")+"
    )

    fun validateEmail(email: String?): ValidationResult {
        if (email.isNullOrBlank()) {
            return ValidationResult(false, "Email cannot be empty")
        }
        val trimmed = email.trim()
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            return ValidationResult(false, "Invalid email format")
        }
        return ValidationResult(true)
    }

    // Phone: 10-15 digits
    fun validatePhone(phone: String?): ValidationResult {
        if (phone.isNullOrBlank()) {
            return ValidationResult(false, "Phone number cannot be empty")
        }
        val digits = phone.filter { it.isDigit() }
        if (digits.length < 10 || digits.length > 15) {
            return ValidationResult(false, "Phone number must be between 10 and 15 digits")
        }
        return ValidationResult(true)
    }

    // Password validation rules:
    // - Minimum 8 characters
    // - One uppercase
    // - One lowercase
    // - One number
    // - One special character
    fun validatePassword(password: String?): ValidationResult {
        if (password.isNullOrEmpty()) {
            return ValidationResult(false, "Password cannot be empty")
        }
        if (password.length < 8) {
            return ValidationResult(false, "Password must be at least 8 characters")
        }
        if (!password.any { it.isUpperCase() }) {
            return ValidationResult(false, "Password must contain at least one uppercase letter")
        }
        if (!password.any { it.isLowerCase() }) {
            return ValidationResult(false, "Password must contain at least one lowercase letter")
        }
        if (!password.any { it.isDigit() }) {
            return ValidationResult(false, "Password must contain at least one digit")
        }
        val specialChars = "~!@#$%^&*()-_=+[{]}\\|;:'\",<.>/?`"
        if (!password.any { specialChars.contains(it) }) {
            return ValidationResult(false, "Password must contain at least one special character")
        }
        return ValidationResult(true)
    }

    // Confirm password: must match password
    fun validateConfirmPassword(password: String?, confirmPassword: String?): ValidationResult {
        if (confirmPassword.isNullOrEmpty()) {
            return ValidationResult(false, "Please confirm your password")
        }
        if (password != confirmPassword) {
            return ValidationResult(false, "Passwords do not match")
        }
        return ValidationResult(true)
    }
}

data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null
)
