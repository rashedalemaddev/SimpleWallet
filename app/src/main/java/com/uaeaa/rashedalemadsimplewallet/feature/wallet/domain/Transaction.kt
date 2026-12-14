package com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain

import com.uaeaa.rashedalemadsimplewallet.core.model.Money
import java.time.Instant

/** A posted transaction. [amount] is always positive; [type] tells whether it is a credit or a debit. */
data class Transaction(
    val id: String,
    val timestamp: Instant,
    val description: String,
    val amount: Money,
    val type: TransactionType,
    val balanceAfter: Money,
)
