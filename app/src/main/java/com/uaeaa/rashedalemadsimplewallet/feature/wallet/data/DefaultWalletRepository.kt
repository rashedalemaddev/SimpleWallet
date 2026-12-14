package com.uaeaa.rashedalemadsimplewallet.feature.wallet.data

import com.uaeaa.rashedalemadsimplewallet.core.result.Outcome
import com.uaeaa.rashedalemadsimplewallet.core.result.outcomeOf
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.data.mapper.toDomain
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.data.remote.AccountNotFoundException
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.data.remote.WalletRemoteDataSource
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.Account
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.Transaction
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.WalletError
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.WalletRepository
import java.time.Instant

class DefaultWalletRepository(
    private val remoteDataSource: WalletRemoteDataSource,
) : WalletRepository {

    override suspend fun getAccounts(): Outcome<List<Account>, WalletError> =
        outcomeOf(::toWalletError) { remoteDataSource.getAccounts().map { it.toDomain() } }

    override suspend fun getAccount(accountId: String): Outcome<Account, WalletError> =
        outcomeOf(::toWalletError) { remoteDataSource.getAccount(accountId).toDomain() }

    override suspend fun getTransactions(
        accountId: String,
        from: Instant,
    ): Outcome<List<Transaction>, WalletError> =
        outcomeOf(::toWalletError) {
            remoteDataSource.getTransactions(accountId, from.toEpochMilli()).map { it.toDomain() }
        }

    private fun toWalletError(exception: Exception): WalletError = when (exception) {
        is AccountNotFoundException -> WalletError.AccountNotFound
        else -> WalletError.Unexpected
    }
}
