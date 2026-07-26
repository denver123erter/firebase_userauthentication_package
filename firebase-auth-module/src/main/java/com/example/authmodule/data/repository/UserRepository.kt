package com.example.authmodule.data.repository

import com.example.authmodule.data.model.User
import com.example.authmodule.util.Resource

interface UserRepository {
    suspend fun getUserProfile(uid: String): Resource<User?>
    suspend fun createUserProfile(user: User): Resource<Unit>
    suspend fun updateUserProfile(user: User): Resource<Unit>
}
