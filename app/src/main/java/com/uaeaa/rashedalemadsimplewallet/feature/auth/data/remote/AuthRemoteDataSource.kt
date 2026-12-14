package com.uaeaa.rashedalemadsimplewallet.feature.auth.data.remote

interface AuthRemoteDataSource {
    /** @throws InvalidCredentialsException when the service rejects the credentials. */
    suspend fun login(email: String, password: String): UserDto
}

data class UserDto(val email: String)

class InvalidCredentialsException : Exception("Invalid credentials")
