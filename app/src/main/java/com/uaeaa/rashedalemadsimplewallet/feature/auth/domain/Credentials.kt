package com.uaeaa.rashedalemadsimplewallet.feature.auth.domain

data class Credentials(
    val email: String,
    val password: String,
) {
    override fun toString(): String = "Credentials(email=$email, password=****)"
}
