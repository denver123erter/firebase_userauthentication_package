package com.example.authmodule.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val photoUrl: String = "",
    val createdAt: Long = 0,
    val lastLogin: Long = 0,
    val isActive: Boolean = true,
    val isEmailVerified: Boolean = false
)
