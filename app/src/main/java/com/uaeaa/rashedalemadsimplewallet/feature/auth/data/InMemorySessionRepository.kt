package com.uaeaa.rashedalemadsimplewallet.feature.auth.data

import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.SessionRepository
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Keeps the session in memory only, so it ends with the process and nothing is persisted. */
class InMemorySessionRepository : SessionRepository {

    private val user = MutableStateFlow<User?>(null)

    override val currentUser: StateFlow<User?> = user.asStateFlow()

    override fun start(user: User) {
        this.user.value = user
    }

    override fun clear() {
        user.value = null
    }
}
