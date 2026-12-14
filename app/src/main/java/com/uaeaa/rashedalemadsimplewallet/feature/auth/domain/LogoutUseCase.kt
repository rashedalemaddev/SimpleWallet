package com.uaeaa.rashedalemadsimplewallet.feature.auth.domain

class LogoutUseCase(private val sessionRepository: SessionRepository) {
    operator fun invoke() = sessionRepository.clear()
}
