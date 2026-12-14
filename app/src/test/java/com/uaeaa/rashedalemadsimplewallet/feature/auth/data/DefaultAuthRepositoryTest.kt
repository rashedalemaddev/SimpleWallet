package com.uaeaa.rashedalemadsimplewallet.feature.auth.data

import com.uaeaa.rashedalemadsimplewallet.core.result.Outcome
import com.uaeaa.rashedalemadsimplewallet.feature.auth.data.remote.AuthRemoteDataSource
import com.uaeaa.rashedalemadsimplewallet.feature.auth.data.remote.InvalidCredentialsException
import com.uaeaa.rashedalemadsimplewallet.feature.auth.data.remote.UserDto
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.Credentials
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.LoginError
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.User
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class DefaultAuthRepositoryTest {

    private val credentials = Credentials("user@example.com", "secret1")

    @Test
    fun `accepted credentials map to the user`() = runTest {
        val repository = DefaultAuthRepository(remoteReturning { UserDto("user@example.com") })

        assertEquals(Outcome.Success(User("user@example.com")), repository.login(credentials))
    }

    @Test
    fun `rejected credentials map to InvalidCredentials`() = runTest {
        val repository = DefaultAuthRepository(remoteReturning { throw InvalidCredentialsException() })

        assertEquals(Outcome.Failure(LoginError.InvalidCredentials), repository.login(credentials))
    }

    @Test
    fun `service failure maps to Unexpected`() = runTest {
        val repository = DefaultAuthRepository(remoteReturning { throw IOException("offline") })

        assertEquals(Outcome.Failure(LoginError.Unexpected), repository.login(credentials))
    }

    private fun remoteReturning(response: () -> UserDto) = object : AuthRemoteDataSource {
        override suspend fun login(email: String, password: String): UserDto = response()
    }
}
