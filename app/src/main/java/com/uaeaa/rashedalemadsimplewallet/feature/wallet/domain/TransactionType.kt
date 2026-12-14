package com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain

enum class TransactionType(val isCredit: Boolean) {
    DEPOSIT(isCredit = true),
    TRANSFER_IN(isCredit = true),
    PAYMENT(isCredit = false),
    TRANSFER_OUT(isCredit = false),
    WITHDRAWAL(isCredit = false),
}
