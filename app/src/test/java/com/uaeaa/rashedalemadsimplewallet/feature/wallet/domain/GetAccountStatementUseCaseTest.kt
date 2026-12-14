package com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain

import com.uaeaa.rashedalemadsimplewallet.core.result.Outcome
import com.uaeaa.rashedalemadsimplewallet.testutil.FakeWalletRepository
import com.uaeaa.rashedalemadsimplewallet.testutil.TestData
import com.uaeaa.rashedalemadsimplewallet.testutil.TestData.transaction
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration

class GetAccountStatementUseCaseTest {

    private val repository = FakeWalletRepository(accounts = listOf(TestData.usdAccount))
    private val getStatement = GetAccountStatementUseCase(repository, TestData.clock)

    @Test
    fun `requests transactions from the start of the day 30 days ago in the clock zone`() = runTest {
        getStatement("usd")

        assertEquals(listOf(TestData.statementStart), repository.requestedFrom)
    }

    @Test
    fun `includes a transaction exactly on the day 30 boundary`() = runTest {
        repository.transactions = listOf(transaction("boundary", TestData.statementStart))

        assertEquals(listOf("boundary"), transactionIds(getStatement("usd")))
    }

    @Test
    fun `excludes transactions older than 30 days`() = runTest {
        repository.transactions = listOf(
            transaction("recent", TestData.statementStart.plus(Duration.ofDays(1))),
            transaction("older", TestData.statementStart.minusSeconds(1)),
        )

        assertEquals(listOf("recent"), transactionIds(getStatement("usd")))
    }

    @Test
    fun `orders transactions newest first`() = runTest {
        val start = TestData.statementStart
        repository.transactions = listOf(
            transaction("middle", start.plus(Duration.ofDays(10))),
            transaction("oldest", start.plus(Duration.ofDays(1))),
            transaction("newest", start.plus(Duration.ofDays(29))),
        )

        assertEquals(listOf("newest", "middle", "oldest"), transactionIds(getStatement("usd")))
    }

    @Test
    fun `returns an empty statement when there are no recent transactions`() = runTest {
        val outcome = getStatement("usd")

        assertEquals(Outcome.Success(AccountStatement(TestData.usdAccount, emptyList())), outcome)
    }

    @Test
    fun `unknown account fails without requesting transactions`() = runTest {
        val outcome = getStatement("missing")

        assertEquals(Outcome.Failure(WalletError.AccountNotFound), outcome)
        assertTrue(repository.requestedFrom.isEmpty())
    }

    private fun transactionIds(outcome: Outcome<AccountStatement, WalletError>): List<String> =
        (outcome as Outcome.Success).value.transactions.map { it.id }
}
