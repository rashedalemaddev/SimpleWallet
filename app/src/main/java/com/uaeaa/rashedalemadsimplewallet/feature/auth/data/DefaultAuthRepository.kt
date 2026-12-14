package com.uaeaa.rashedalemadsimplewallet.feature.auth.data

import com.uaeaa.rashedalemadsimplewallet.core.result.Outcome
import com.uaeaa.rashedalemadsimplewallet.core.result.outcomeOf
import com.uaeaa.rashedalemadsimplewallet.feature.auth.data.remote.AuthRemoteDataSource
import com.uaeaa.rashedalemadsimplewallet.feature.auth.data.remote.InvalidCredentialsException
import com.uaeaa.rashedalemadsimplewallet.feature.auth.data.remote.UserDto
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.AuthRepository
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.Credentials
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.LoginError
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.User

class DefaultAuthRepository(
    private val remoteDataSource: AuthRemoteDataSource,
) : AuthRepository {

    override suspend fun login(credentials: Credentials): Outcome<User, LoginError> =
        outcomeOf(mapError = ::toLoginError) {
            remoteDataSource.login(credentials.email, credentials.password).toDomain()
        }

    private fun toLoginError(exception: Exception): LoginError = when (exception) {
        is InvalidCredentialsException -> LoginError.InvalidCredentials
        else -> LoginError.Unexpected
    }

    private fun UserDto.toDomain() = User(email = email)
}
