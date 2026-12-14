package com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain

import com.uaeaa.rashedalemadsimplewallet.core.model.Money

data class Account(
    val id: String,
    val name: String,
    val balance: Money,
)
