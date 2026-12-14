package com.uaeaa.rashedalemadsimplewallet.feature.wallet.data.mapper

import com.uaeaa.rashedalemadsimplewallet.core.model.Money
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.data.remote.dto.AccountDto
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.data.remote.dto.TransactionDto
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.Account
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.Transaction
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.TransactionType
import java.math.BigDecimal
import java.time.Instant
import java.util.Currency

fun AccountDto.toDomain(): Account = Account(
    id = id,
    name = name,
    balance = money(balance, currencyCode),
)

fun TransactionDto.toDomain(): Transaction = Transaction(
    id = id,
    timestamp = Instant.ofEpochMilli(timestampMillis),
    description = description,
    amount = money(amount, currencyCode),
    type = TransactionType.valueOf(type),
    balanceAfter = money(balanceAfter, currencyCode),
)

private fun money(amount: String, currencyCode: String) =
    Money(BigDecimal(amount), Currency.getInstance(currencyCode))
