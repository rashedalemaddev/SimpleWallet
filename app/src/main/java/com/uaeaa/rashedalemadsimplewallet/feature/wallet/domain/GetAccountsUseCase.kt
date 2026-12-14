package com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain

import com.uaeaa.rashedalemadsimplewallet.core.result.Outcome

class GetAccountsUseCase(private val walletRepository: WalletRepository) {
    suspend operator fun invoke(): Outcome<List<Account>, WalletError> = walletRepository.getAccounts()
}
