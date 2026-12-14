package com.uaeaa.rashedalemadsimplewallet.testutil

import com.uaeaa.rashedalemadsimplewallet.core.result.Outcome
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.AuthRepository
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.Credentials
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.LoginError
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.User

class FakeAuthRepository(
    var result: Outcome<User, LoginError> = Outcome.Success(User("demo@example.com")),
) : AuthRepository {

    val receivedCredentials = mutableListOf<Credentials>()

    override suspend fun login(credentials: Credentials): Outcome<User, LoginError> {
        receivedCredentials += credentials
        return result
    }
}
