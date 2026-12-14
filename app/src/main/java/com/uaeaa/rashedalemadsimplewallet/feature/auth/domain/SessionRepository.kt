package com.uaeaa.rashedalemadsimplewallet.feature.auth.domain

import kotlinx.coroutines.flow.StateFlow

interface SessionRepository {
    /** The signed-in user, or null when there is no session. */
    val currentUser: StateFlow<User?>

    fun start(user: User)

    fun clear()
}
