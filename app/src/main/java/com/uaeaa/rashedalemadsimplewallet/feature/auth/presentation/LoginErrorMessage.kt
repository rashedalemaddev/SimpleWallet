package com.uaeaa.rashedalemadsimplewallet.feature.auth.presentation

import androidx.annotation.StringRes
import com.uaeaa.rashedalemadsimplewallet.R
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.LoginError

@StringRes
fun LoginError.toMessageRes(): Int = when (this) {
    LoginError.EmptyEmail -> R.string.login_error_empty_email
    LoginError.InvalidEmailFormat -> R.string.login_error_invalid_email
    LoginError.EmptyPassword -> R.string.login_error_empty_password
    LoginError.InvalidCredentials -> R.string.login_error_invalid_credentials
    LoginError.Unexpected -> R.string.login_error_unexpected
}
