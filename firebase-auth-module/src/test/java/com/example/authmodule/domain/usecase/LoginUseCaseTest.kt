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
class LoginUseCaseTest {

    @Mock
    private lateinit var authRepository: AuthRepository

    private lateinit var loginUseCase: LoginUseCase

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        loginUseCase = LoginUseCase(authRepository)
    }

    @Test
    fun login_success() = runTest {
        val user = User(uid = "123", email = "test@example.com", name = "Test User")
        `when`(authRepository.login("test@example.com", "P@ssword1"))
            .thenReturn(Resource.Success(user))

        val result = loginUseCase("test@example.com", "P@ssword1")

        assertTrue(result is Resource.Success)
        assertEquals(user, (result as Resource.Success).data)
    }

    @Test
    fun login_failure() = runTest {
        val exception = Exception("Wrong credentials")
        `when`(authRepository.login("test@example.com", "P@ssword1"))
            .thenReturn(Resource.Error(exception, "Wrong password or invalid credentials."))

        val result = loginUseCase("test@example.com", "P@ssword1")

        assertTrue(result is Resource.Error)
        assertEquals("Wrong password or invalid credentials.", (result as Resource.Error).message)
    }
}
