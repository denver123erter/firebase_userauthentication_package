package com.example.authmodule.data.datasource

import com.example.authmodule.data.model.User
import com.example.authmodule.util.Resource
import com.google.firebase.FirebaseException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val usersCollection = firestore.collection("users")

    suspend fun getUserProfile(uid: String): Resource<User?> {
        return try {
            val document = usersCollection.document(uid).get().await()
            if (document.exists()) {
                val user = document.toObject(User::class.java)
                Resource.Success(user)
            } else {
                Resource.Success(null)
            }
        } catch (e: Exception) {
            Resource.Error(e, mapExceptionToMessage(e))
        }
    }

    suspend fun createUserProfile(user: User): Resource<Unit> {
        return try {
            usersCollection.document(user.uid).set(user).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e, mapExceptionToMessage(e))
        }
    }

    suspend fun updateUserProfile(user: User): Resource<Unit> {
        return try {
            usersCollection.document(user.uid).set(user).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e, mapExceptionToMessage(e))
        }
    }

    private fun mapExceptionToMessage(e: Exception): String {
        return when (e) {
            is FirebaseException -> e.localizedMessage ?: "Firestore error occurred."
            is IOException -> "Network/IO connection error."
            else -> e.localizedMessage ?: "Unknown error saving profile."
        }
    }
}
