package com.uaeaa.rashedalemadsimplewallet.feature.auth.domain

import com.uaeaa.rashedalemadsimplewallet.core.result.Outcome
import com.uaeaa.rashedalemadsimplewallet.feature.auth.data.InMemorySessionRepository
import com.uaeaa.rashedalemadsimplewallet.testutil.FakeAuthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginUseCaseTest {

    private val authRepository = FakeAuthRepository()
    private val sessionRepository = InMemorySessionRepository()
    private val login = LoginUseCase(CredentialsValidator(), authRepository, sessionRepository)

    @Test
    fun `successful login returns the user and starts a session`() = runTest {
        val user = User("user@example.com")
        authRepository.result = Outcome.Success(user)

        val outcome = login(Credentials("user@example.com", "secret1"))

        assertEquals(Outcome.Success(user), outcome)
        assertEquals(user, sessionRepository.currentUser.value)
    }

    @Test
    fun `invalid credentials return InvalidCredentials and do not start a session`() = runTest {
        authRepository.result = Outcome.Failure(LoginError.InvalidCredentials)

        val outcome = login(Credentials("user@example.com", "wrong"))

        assertEquals(Outcome.Failure(LoginError.InvalidCredentials), outcome)
        assertNull(sessionRepository.currentUser.value)
    }

    @Test
    fun `invalid input fails without calling the repository`() = runTest {
        val outcome = login(Credentials("", "secret1"))

        assertEquals(Outcome.Failure(LoginError.EmptyEmail), outcome)
        assertTrue(authRepository.receivedCredentials.isEmpty())
    }

    @Test
    fun `email is trimmed before authentication`() = runTest {
        login(Credentials("  user@example.com ", "secret1"))

        assertEquals("user@example.com", authRepository.receivedCredentials.single().email)
    }
}
