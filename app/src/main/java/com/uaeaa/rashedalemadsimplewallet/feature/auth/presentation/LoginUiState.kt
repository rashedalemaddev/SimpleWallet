package com.uaeaa.rashedalemadsimplewallet.feature.auth.presentation

import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.LoginError

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: LoginError? = null,
) {
    val isEmailError: Boolean
        get() = error == LoginError.EmptyEmail || error == LoginError.InvalidEmailFormat

    val isPasswordError: Boolean
        get() = error == LoginError.EmptyPassword
}
