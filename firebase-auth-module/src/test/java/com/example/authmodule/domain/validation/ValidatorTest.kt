package com.example.authmodule.domain.validation

import org.junit.Assert.*
import org.junit.Test

class ValidatorTest {

    @Test
    fun testValidateName() {
        // Valid names
        assertTrue(Validator.validateName("John Doe").isValid)
        assertTrue(Validator.validateName("A b").isValid) // 3 characters
        assertTrue(Validator.validateName("a".repeat(50)).isValid) // 50 characters

        // Invalid names
        assertFalse(Validator.validateName(null).isValid)
        assertFalse(Validator.validateName("").isValid)
        assertFalse(Validator.validateName("   ").isValid)
        assertFalse(Validator.validateName("Jo").isValid) // Too short (2 chars)
        assertFalse(Validator.validateName("a".repeat(51)).isValid) // Too long (51 chars)
    }

    @Test
    fun testValidateEmail() {
        // Valid emails
        assertTrue(Validator.validateEmail("test@example.com").isValid)
        assertTrue(Validator.validateEmail("user.name+tag@domain.co.uk").isValid)

        // Invalid emails
        assertFalse(Validator.validateEmail(null).isValid)
        assertFalse(Validator.validateEmail("").isValid)
        assertFalse(Validator.validateEmail("plainaddress").isValid)
        assertFalse(Validator.validateEmail("@no-local-part.com").isValid)
        assertFalse(Validator.validateEmail("test@domain").isValid) // Missing TLD
    }

    @Test
    fun testValidatePhone() {
        // Valid phones (10 - 15 digits)
        assertTrue(Validator.validatePhone("1234567890").isValid) // 10 digits
        assertTrue(Validator.validatePhone("+1 (234) 567-8901").isValid) // contains 10 digits
        assertTrue(Validator.validatePhone("123456789012345").isValid) // 15 digits

        // Invalid phones
        assertFalse(Validator.validatePhone(null).isValid)
        assertFalse(Validator.validatePhone("").isValid)
        assertFalse(Validator.validatePhone("123456789").isValid) // 9 digits (too short)
        assertFalse(Validator.validatePhone("1234567890123456").isValid) // 16 digits (too long)
    }

    @Test
    fun testValidatePassword() {
        // Valid passwords: min 8 chars, 1 upper, 1 lower, 1 digit, 1 special
        assertTrue(Validator.validatePassword("P@ssword1").isValid)
        assertTrue(Validator.validatePassword("Abcdefg1!").isValid)

        // Invalid passwords
        assertFalse(Validator.validatePassword(null).isValid)
        assertFalse(Validator.validatePassword("").isValid)
        assertFalse(Validator.validatePassword("Short1!").isValid) // Too short (7 chars)
        assertFalse(Validator.validatePassword("lowercase1!").isValid) // Missing uppercase
        assertFalse(Validator.validatePassword("UPPERCASE1!").isValid) // Missing lowercase
        assertFalse(Validator.validatePassword("NoDigits!!").isValid) // Missing digit
        assertFalse(Validator.validatePassword("NoSpecial1").isValid) // Missing special char
    }

    @Test
    fun testValidateConfirmPassword() {
        // Matching
        assertTrue(Validator.validateConfirmPassword("P@ssword1", "P@ssword1").isValid)

        // Not matching
        assertFalse(Validator.validateConfirmPassword("P@ssword1", "P@ssword2").isValid)
        assertFalse(Validator.validateConfirmPassword("P@ssword1", null).isValid)
        assertFalse(Validator.validateConfirmPassword("P@ssword1", "").isValid)
    }
}
