package com.uaeaa.rashedalemadsimplewallet.feature.wallet.data.remote.dto

/** Account as a backend would send it: amounts as decimal strings, currency as an ISO 4217 code. */
data class AccountDto(
    val id: String,
    val name: String,
    val balance: String,
    val currencyCode: String,
)
