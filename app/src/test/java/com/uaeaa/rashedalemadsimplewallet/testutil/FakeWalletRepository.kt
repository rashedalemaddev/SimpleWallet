package com.uaeaa.rashedalemadsimplewallet.testutil

import com.uaeaa.rashedalemadsimplewallet.core.result.Outcome
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.Account
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.Transaction
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.WalletError
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.WalletRepository
import java.time.Instant

/** In-memory [WalletRepository] that honours the "at or after from" contract and records each from. */
class FakeWalletRepository(
    var accounts: List<Account> = emptyList(),
    var transactions: List<Transaction> = emptyList(),
    var error: WalletError? = null,
) : WalletRepository {

    val requestedFrom = mutableListOf<Instant>()

    override suspend fun getAccounts(): Outcome<List<Account>, WalletError> =
        error?.let { Outcome.Failure(it) } ?: Outcome.Success(accounts)

    override suspend fun getAccount(accountId: String): Outcome<Account, WalletError> {
        error?.let { return Outcome.Failure(it) }
        val account = accounts.find { it.id == accountId } ?: return Outcome.Failure(WalletError.AccountNotFound)
        return Outcome.Success(account)
    }

    override suspend fun getTransactions(
        accountId: String,
        from: Instant,
    ): Outcome<List<Transaction>, WalletError> {
        requestedFrom += from
        error?.let { return Outcome.Failure(it) }
        return Outcome.Success(transactions.filter { !it.timestamp.isBefore(from) })
    }
}
