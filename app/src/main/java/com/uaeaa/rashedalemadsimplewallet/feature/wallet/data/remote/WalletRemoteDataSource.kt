package com.uaeaa.rashedalemadsimplewallet.feature.wallet.data.remote

import com.uaeaa.rashedalemadsimplewallet.feature.wallet.data.remote.dto.AccountDto
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.data.remote.dto.TransactionDto

interface WalletRemoteDataSource {
    suspend fun getAccounts(): List<AccountDto>

    /** @throws AccountNotFoundException when no account has [accountId]. */
    suspend fun getAccount(accountId: String): AccountDto

    /**
     * Returns transactions made at or after [fromEpochMillis].
     * @throws AccountNotFoundException when no account has [accountId].
     */
    suspend fun getTransactions(accountId: String, fromEpochMillis: Long): List<TransactionDto>
}

class AccountNotFoundException(accountId: String) : Exception("Account not found: $accountId")
