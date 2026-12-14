package com.uaeaa.rashedalemadsimplewallet.feature.auth.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CredentialsValidatorTest {

    private val validator = CredentialsValidator()

    @Test
    fun `empty email returns EmptyEmail`() {
        assertEquals(LoginError.EmptyEmail, validator.validate(Credentials(email = "", password = "secret1")))
    }

    @Test
    fun `blank email returns EmptyEmail`() {
        assertEquals(LoginError.EmptyEmail, validator.validate(Credentials(email = "   ", password = "secret1")))
    }

    @Test
    fun `empty password returns EmptyPassword`() {
        assertEquals(
            LoginError.EmptyPassword,
            validator.validate(Credentials(email = "user@example.com", password = "")),
        )
    }

    @Test
    fun `invalid email format returns InvalidEmailFormat`() {
        listOf("user", "user@", "@example.com", "user@example", "user example@mail.com").forEach { email ->
            assertEquals(
                "for $email",
                LoginError.InvalidEmailFormat,
                validator.validate(Credentials(email = email, password = "secret1")),
            )
        }
    }

    @Test
    fun `valid input returns no error`() {
        assertNull(validator.validate(Credentials(email = "user@example.com", password = "secret1")))
    }
}
