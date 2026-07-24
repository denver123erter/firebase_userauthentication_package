package com.example.authmodule.di

import com.example.authmodule.data.datasource.FirebaseAuthDataSource
import com.example.authmodule.data.datasource.FirestoreDataSource
import com.example.authmodule.data.repository.AuthRepository
import com.example.authmodule.data.repository.AuthRepositoryImpl
import com.example.authmodule.data.repository.UserRepository
import com.example.authmodule.data.repository.UserRepositoryImpl
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    @Provides
    @Singleton
    fun provideFirebaseAuthDataSource(firebaseAuth: FirebaseAuth): FirebaseAuthDataSource {
        return FirebaseAuthDataSource(firebaseAuth)
    }

    @Provides
    @Singleton
    fun provideFirestoreDataSource(firestore: FirebaseFirestore): FirestoreDataSource {
        return FirestoreDataSource(firestore)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        authDataSource: FirebaseAuthDataSource,
        firestoreDataSource: FirestoreDataSource
    ): AuthRepository {
        return AuthRepositoryImpl(authDataSource, firestoreDataSource)
    }

    @Provides
    @Singleton
    fun provideUserRepository(
        firestoreDataSource: FirestoreDataSource
    ): UserRepository {
        return UserRepositoryImpl(firestoreDataSource)
    }
}
