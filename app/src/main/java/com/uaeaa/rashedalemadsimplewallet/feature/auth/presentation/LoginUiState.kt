package com.uaeaa.rashedalemadsimplewallet.feature.auth.presentation

import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.LoginError

/** The password is not part of this state: it lives only in [LoginViewModel.password]. */
data class LoginUiState(
    val email: String = "",
    val isLoading: Boolean = false,
    val error: LoginError? = null,
) {
    val isEmailError: Boolean
        get() = error == LoginError.EmptyEmail || error == LoginError.InvalidEmailFormat

    val isPasswordError: Boolean
        get() = error == LoginError.EmptyPassword
}
