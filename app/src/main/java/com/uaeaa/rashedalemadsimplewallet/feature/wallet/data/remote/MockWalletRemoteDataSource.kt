package com.uaeaa.rashedalemadsimplewallet.feature.wallet.data.remote

import com.uaeaa.rashedalemadsimplewallet.feature.wallet.data.remote.dto.AccountDto
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.data.remote.dto.TransactionDto
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.TransactionType
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.time.Clock
import java.time.Duration

/**
 * Simulates a wallet backend. Transactions are dated relative to [clock], so the demo data never
 * goes stale, and some are older than the statement window on purpose. Every account has a
 * running balance that matches its transactions.
 */
class MockWalletRemoteDataSource(
    private val clock: Clock,
    private val dispatcher: CoroutineDispatcher,
) : WalletRemoteDataSource {

    private val transactionsByAccount: Map<String, List<TransactionDto>> by lazy {
        ACCOUNTS.associate { account -> account.id to buildTransactions(account) }
    }

    override suspend fun getAccounts(): List<AccountDto> = respond { ACCOUNTS }

    override suspend fun getAccount(accountId: String): AccountDto = respond { findAccount(accountId) }

    override suspend fun getTransactions(accountId: String, fromEpochMillis: Long): List<TransactionDto> =
        respond {
            findAccount(accountId)
            transactionsByAccount.getValue(accountId).filter { it.timestampMillis >= fromEpochMillis }
        }

    private suspend fun <T> respond(block: () -> T): T = withContext(dispatcher) {
        delay(RESPONSE_DELAY_MS)
        block()
    }

    private fun findAccount(accountId: String): AccountDto =
        ACCOUNTS.find { it.id == accountId } ?: throw AccountNotFoundException(accountId)

    /** Walks back in time from the current balance, so each balance-after is consistent. */
    private fun buildTransactions(account: AccountDto): List<TransactionDto> {
        val now = clock.instant()
        var balanceAfter = BigDecimal(account.balance)
        return SEEDS.getValue(account.id)
            .sortedBy { it.age }
            .mapIndexed { index, seed ->
                val amount = BigDecimal(seed.amount)
                val transaction = TransactionDto(
                    id = "${account.id}-${index + 1}",
                    timestampMillis = now.minus(seed.age).toEpochMilli(),
                    description = seed.description,
                    amount = seed.amount,
                    type = seed.type.name,
                    currencyCode = account.currencyCode,
                    balanceAfter = balanceAfter.toPlainString(),
                )
                balanceAfter = if (seed.type.isCredit) balanceAfter - amount else balanceAfter + amount
                transaction
            }
    }

    private data class Seed(
        val age: Duration,
        val description: String,
        val type: TransactionType,
        val amount: String,
    )

    private companion object {
        const val RESPONSE_DELAY_MS = 600L

        val ACCOUNTS = listOf(
            AccountDto(id = "usd", name = "USD Account", balance = "12450.00", currencyCode = "USD"),
            AccountDto(id = "eur", name = "EUR Account", balance = "4820.00", currencyCode = "EUR"),
            AccountDto(id = "sgd", name = "SGD Account", balance = "8250.00", currencyCode = "SGD"),
        )

        fun daysAgo(days: Long, hours: Long = 0): Duration = Duration.ofDays(days).plusHours(hours)

        /** The SGD account only has transactions outside the statement window, to show the empty state. */
        val SEEDS = mapOf(
            "usd" to listOf(
                Seed(daysAgo(1, hours = 2), "Grocery store", TransactionType.PAYMENT, "120.00"),
                Seed(daysAgo(4), "Cash deposit", TransactionType.DEPOSIT, "500.00"),
                Seed(daysAgo(8, hours = 5), "Electricity bill", TransactionType.PAYMENT, "80.00"),
                Seed(daysAgo(13), "Transfer from savings", TransactionType.TRANSFER_IN, "1000.00"),
                Seed(daysAgo(20, hours = 3), "ATM withdrawal", TransactionType.WITHDRAWAL, "200.00"),
                Seed(daysAgo(27), "Transfer to EUR Account", TransactionType.TRANSFER_OUT, "300.00"),
                Seed(daysAgo(35), "Online subscription", TransactionType.PAYMENT, "15.99"),
                Seed(daysAgo(45), "Salary", TransactionType.DEPOSIT, "3500.00"),
            ),
            "eur" to listOf(
                Seed(daysAgo(2, hours = 1), "Restaurant", TransactionType.PAYMENT, "45.50"),
                Seed(daysAgo(6), "Transfer from USD Account", TransactionType.TRANSFER_IN, "275.00"),
                Seed(daysAgo(15, hours = 4), "Train tickets", TransactionType.PAYMENT, "89.90"),
                Seed(daysAgo(22), "ATM withdrawal", TransactionType.WITHDRAWAL, "100.00"),
                Seed(daysAgo(40), "Refund", TransactionType.DEPOSIT, "60.00"),
            ),
            "sgd" to listOf(
                Seed(daysAgo(33), "Hotel booking", TransactionType.PAYMENT, "420.00"),
                Seed(daysAgo(50), "Opening deposit", TransactionType.DEPOSIT, "8670.00"),
            ),
        )
    }
}
