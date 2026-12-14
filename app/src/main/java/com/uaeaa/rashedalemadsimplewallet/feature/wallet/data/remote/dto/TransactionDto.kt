package com.uaeaa.rashedalemadsimplewallet.feature.wallet.data.remote.dto

data class TransactionDto(
    val id: String,
    val timestampMillis: Long,
    val description: String,
    val amount: String,
    val type: String,
    val currencyCode: String,
    val balanceAfter: String,
)
