package com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain

import com.uaeaa.rashedalemadsimplewallet.core.result.Outcome
import java.time.Clock
import java.time.Instant
import java.time.LocalDate

/**
 * Builds the statement for the last [STATEMENT_DAYS] days: from the start of the day
 * [STATEMENT_DAYS] days ago, in the clock's time zone, until now. Newest transactions first.
 */
class GetAccountStatementUseCase(
    private val walletRepository: WalletRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(accountId: String): Outcome<AccountStatement, WalletError> {
        val account = when (val outcome = walletRepository.getAccount(accountId)) {
            is Outcome.Success -> outcome.value
            is Outcome.Failure -> return outcome
        }
        return when (val outcome = walletRepository.getTransactions(accountId, statementStart())) {
            is Outcome.Success -> Outcome.Success(
                AccountStatement(account, outcome.value.sortedByDescending { it.timestamp }),
            )
            is Outcome.Failure -> outcome
        }
    }

    private fun statementStart(): Instant =
        LocalDate.now(clock)
            .minusDays(STATEMENT_DAYS)
            .atStartOfDay(clock.zone)
            .toInstant()

    companion object {
        const val STATEMENT_DAYS = 30L
    }
}
