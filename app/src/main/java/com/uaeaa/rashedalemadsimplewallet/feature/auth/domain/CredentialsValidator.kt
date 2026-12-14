package com.uaeaa.rashedalemadsimplewallet.feature.auth.domain

class CredentialsValidator {

    /** Returns the first input problem found, or null when the credentials can be submitted. */
    fun validate(credentials: Credentials): LoginError? = when {
        credentials.email.isBlank() -> LoginError.EmptyEmail
        !EMAIL_PATTERN.matches(credentials.email) -> LoginError.InvalidEmailFormat
        credentials.password.isEmpty() -> LoginError.EmptyPassword
        else -> null
    }

    private companion object {
        val EMAIL_PATTERN = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
