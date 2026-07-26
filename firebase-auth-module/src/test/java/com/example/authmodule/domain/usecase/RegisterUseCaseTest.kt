package com.example.authmodule.domain.usecase

import com.example.authmodule.data.model.User
import com.example.authmodule.data.repository.AuthRepository
import com.example.authmodule.util.Resource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterUseCaseTest {

    @Mock
    private lateinit var authRepository: AuthRepository

    private lateinit var registerUseCase: RegisterUseCase

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        registerUseCase = RegisterUseCase(authRepository)
    }

    @Test
    fun register_success() = runTest {
        val user = User(email = "new@example.com", name = "New User")
        val registeredUser = user.copy(uid = "user_uid")
        `when`(authRepository.register(user, "P@ssword1"))
            .thenReturn(Resource.Success(registeredUser))

        val result = registerUseCase(user, "P@ssword1")

        assertTrue(result is Resource.Success)
        assertEquals(registeredUser, (result as Resource.Success).data)
    }

    @Test
    fun register_failure() = runTest {
        val user = User(email = "existing@example.com", name = "Existing User")
        val exception = Exception("Collision error")
        `when`(authRepository.register(user, "P@ssword1"))
            .thenReturn(Resource.Error(exception, "Email already exists."))

        val result = registerUseCase(user, "P@ssword1")

        assertTrue(result is Resource.Error)
        assertEquals("Email already exists.", (result as Resource.Error).message)
    }
}
