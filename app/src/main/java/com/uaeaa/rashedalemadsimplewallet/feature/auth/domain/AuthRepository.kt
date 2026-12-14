package com.uaeaa.rashedalemadsimplewallet.feature.auth.domain

import com.uaeaa.rashedalemadsimplewallet.core.result.Outcome

interface AuthRepository {
    suspend fun login(credentials: Credentials): Outcome<User, LoginError>
}
