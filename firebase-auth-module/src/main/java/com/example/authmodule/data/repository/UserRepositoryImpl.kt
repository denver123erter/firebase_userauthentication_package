package com.example.authmodule.data.repository

import com.example.authmodule.data.datasource.FirestoreDataSource
import com.example.authmodule.data.model.User
import com.example.authmodule.util.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val firestoreDataSource: FirestoreDataSource
) : UserRepository {

    override suspend fun getUserProfile(uid: String): Resource<User?> {
        return firestoreDataSource.getUserProfile(uid)
    }

    override suspend fun createUserProfile(user: User): Resource<Unit> {
        return firestoreDataSource.createUserProfile(user)
    }

    override suspend fun updateUserProfile(user: User): Resource<Unit> {
        return firestoreDataSource.updateUserProfile(user)
    }
}
