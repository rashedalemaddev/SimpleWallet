package com.uaeaa.rashedalemadsimplewallet.feature.auth.domain

import com.uaeaa.rashedalemadsimplewallet.core.result.Outcome

class LoginUseCase(
    private val validator: CredentialsValidator,
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(credentials: Credentials): Outcome<User, LoginError> {
        val normalized = credentials.copy(email = credentials.email.trim())
        validator.validate(normalized)?.let { return Outcome.Failure(it) }

        val outcome = authRepository.login(normalized)
        if (outcome is Outcome.Success) sessionRepository.start(outcome.value)
        return outcome
    }
}
