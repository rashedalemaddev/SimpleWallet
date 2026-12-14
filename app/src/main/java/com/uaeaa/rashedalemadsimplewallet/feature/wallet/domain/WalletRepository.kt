package com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain

import com.uaeaa.rashedalemadsimplewallet.core.result.Outcome
import java.time.Instant

interface WalletRepository {
    suspend fun getAccounts(): Outcome<List<Account>, WalletError>

    suspend fun getAccount(accountId: String): Outcome<Account, WalletError>

    /** Returns the account's transactions made at or after [from], in no guaranteed order. */
    suspend fun getTransactions(accountId: String, from: Instant): Outcome<List<Transaction>, WalletError>
}
