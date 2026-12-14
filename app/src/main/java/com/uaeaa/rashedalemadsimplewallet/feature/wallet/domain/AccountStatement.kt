package com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain

data class AccountStatement(
    val account: Account,
    val transactions: List<Transaction>,
)
