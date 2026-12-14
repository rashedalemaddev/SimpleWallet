package com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.model

import com.uaeaa.rashedalemadsimplewallet.core.format.MoneyFormatter
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.Account

data class AccountUiModel(
    val id: String,
    val name: String,
    val balance: String,
)

fun Account.toUiModel(moneyFormatter: MoneyFormatter) = AccountUiModel(
    id = id,
    name = name,
    balance = moneyFormatter.format(balance),
)
