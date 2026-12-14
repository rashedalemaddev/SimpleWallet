package com.uaeaa.rashedalemadsimplewallet.feature.auth.data.remote

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Simulates an authentication service; it accepts only the documented demo test account. */
class MockAuthRemoteDataSource(
    private val dispatcher: CoroutineDispatcher,
) : AuthRemoteDataSource {

    override suspend fun login(email: String, password: String): UserDto = withContext(dispatcher) {
        delay(RESPONSE_DELAY_MS)
        if (email.equals(DEMO_EMAIL, ignoreCase = true) && password == DEMO_PASSWORD) {
            UserDto(email = DEMO_EMAIL)
        } else {
            throw InvalidCredentialsException()
        }
    }

    private companion object {
        const val RESPONSE_DELAY_MS = 800L

        // Test credentials for this mock only, also listed in the README. Not real credentials.
        const val DEMO_EMAIL = "demo@example.com"
        const val DEMO_PASSWORD = "password123"
    }
}
