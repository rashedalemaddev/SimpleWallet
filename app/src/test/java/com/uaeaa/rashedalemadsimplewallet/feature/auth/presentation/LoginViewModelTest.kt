package com.uaeaa.rashedalemadsimplewallet.feature.auth.presentation

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import com.uaeaa.rashedalemadsimplewallet.core.result.Outcome
import com.uaeaa.rashedalemadsimplewallet.feature.auth.data.InMemorySessionRepository
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.CredentialsValidator
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.LoginError
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.LoginUseCase
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.User
import com.uaeaa.rashedalemadsimplewallet.testutil.FakeAuthRepository
import com.uaeaa.rashedalemadsimplewallet.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository = FakeAuthRepository()
    private val sessionRepository = InMemorySessionRepository()
    private val viewModel = LoginViewModel(
        LoginUseCase(CredentialsValidator(), authRepository, sessionRepository),
    )

    @Test
    fun `successful login shows loading, starts a session and clears the password field`() = runTest {
        authRepository.result = Outcome.Success(User("user@example.com"))
        enterCredentials("user@example.com", "secret1")

        viewModel.onLoginClick()
        assertTrue(viewModel.uiState.value.isLoading)

        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertEquals("", viewModel.password.text.toString())
        assertEquals(User("user@example.com"), sessionRepository.currentUser.value)
    }

    @Test
    fun `invalid credentials show an error and keep the session empty`() = runTest {
        authRepository.result = Outcome.Failure(LoginError.InvalidCredentials)
        enterCredentials("user@example.com", "wrong")

        viewModel.onLoginClick()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(LoginError.InvalidCredentials, state.error)
        assertNull(sessionRepository.currentUser.value)
    }

    @Test
    fun `unexpected failure shows the Unexpected error`() = runTest {
        authRepository.result = Outcome.Failure(LoginError.Unexpected)
        enterCredentials("user@example.com", "secret1")

        viewModel.onLoginClick()
        advanceUntilIdle()

        assertEquals(LoginError.Unexpected, viewModel.uiState.value.error)
    }

    @Test
    fun `empty fields show a validation error`() = runTest {
        viewModel.onLoginClick()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(LoginError.EmptyEmail, state.error)
        assertTrue(state.isEmailError)
        assertTrue(authRepository.receivedCredentials.isEmpty())
    }

    @Test
    fun `editing the email clears the error`() = runTest {
        viewModel.onLoginClick()
        advanceUntilIdle()

        viewModel.onEmailChange("u")

        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun `editing the password clears the error`() = runTest {
        viewModel.onEmailChange("user@example.com")
        viewModel.onLoginClick()
        advanceUntilIdle()
        assertEquals(LoginError.EmptyPassword, viewModel.uiState.value.error)

        viewModel.onPasswordChange()

        assertNull(viewModel.uiState.value.error)
    }

    private fun enterCredentials(email: String, password: String) {
        viewModel.onEmailChange(email)
        viewModel.password.setTextAndPlaceCursorAtEnd(password)
    }
}
