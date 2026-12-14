package com.uaeaa.rashedalemadsimplewallet.testutil

import com.uaeaa.rashedalemadsimplewallet.core.model.Money
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.Account
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.Transaction
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.TransactionType
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.util.Currency

/**
 * Shared fixtures. The clock is at 02:00 on 2 Aug 2026 in Dubai (UTC+4), which is still
 * 1 Aug in UTC, so tests notice if the statement window ignores the clock's zone.
 */
object TestData {
    val clock: Clock = Clock.fixed(Instant.parse("2026-08-01T22:00:00Z"), ZoneId.of("Asia/Dubai"))

    /** Start of 3 Jul 2026 in Dubai: 30 days before 2 Aug. */
    val statementStart: Instant = Instant.parse("2026-07-02T20:00:00Z")

    val USD: Currency = Currency.getInstance("USD")

    fun usd(amount: String) = Money(BigDecimal(amount), USD)

    val usdAccount = Account(id = "usd", name = "USD Account", balance = usd("12450.00"))
    val eurAccount = Account(
        id = "eur",
        name = "EUR Account",
        balance = Money(BigDecimal("4820.00"), Currency.getInstance("EUR")),
    )

    fun transaction(
        id: String,
        timestamp: Instant,
        type: TransactionType = TransactionType.PAYMENT,
        amount: String = "10.00",
        balanceAfter: String = "100.00",
    ) = Transaction(
        id = id,
        timestamp = timestamp,
        description = "Transaction $id",
        amount = usd(amount),
        type = type,
        balanceAfter = usd(balanceAfter),
    )
}
