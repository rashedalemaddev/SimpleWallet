package com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain

sealed interface WalletError {
    data object AccountNotFound : WalletError
    data object Unexpected : WalletError
}
