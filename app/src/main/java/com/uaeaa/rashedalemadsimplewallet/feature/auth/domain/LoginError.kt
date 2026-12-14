package com.uaeaa.rashedalemadsimplewallet.feature.auth.domain

sealed interface LoginError {
    data object EmptyEmail : LoginError
    data object InvalidEmailFormat : LoginError
    data object EmptyPassword : LoginError
    data object InvalidCredentials : LoginError
    data object Unexpected : LoginError
}
