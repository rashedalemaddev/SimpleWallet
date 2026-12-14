package com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation

import androidx.annotation.StringRes
import com.uaeaa.rashedalemadsimplewallet.R
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.WalletError

@StringRes
fun WalletError.toMessageRes(): Int = when (this) {
    WalletError.AccountNotFound -> R.string.wallet_error_account_not_found
    WalletError.Unexpected -> R.string.wallet_error_unexpected
}
