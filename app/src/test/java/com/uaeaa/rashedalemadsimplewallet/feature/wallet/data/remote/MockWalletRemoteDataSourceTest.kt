package com.uaeaa.rashedalemadsimplewallet.feature.wallet.data.remote

import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.TransactionType
import com.uaeaa.rashedalemadsimplewallet.testutil.TestData
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class MockWalletRemoteDataSourceTest {

    private val testScope = TestScope()
    private val dataSource = MockWalletRemoteDataSource(
        clock = TestData.clock,
        dispatcher = StandardTestDispatcher(testScope.testScheduler),
    )
    private val from = TestData.statementStart.toEpochMilli()

    @Test
    fun `getTransactions returns only transactions at or after from`() = testScope.runTest {
        val all = dataSource.getTransactions("usd", fromEpochMillis = 0)
        val filtered = dataSource.getTransactions("usd", from)

        assertTrue(filtered.all { it.timestampMillis >= from })
        assertEquals(all.filter { it.timestampMillis >= from }, filtered)
        assertTrue("mock data should include older transactions", filtered.size < all.size)
    }

    @Test
    fun `account with only old transactions returns none for the window`() = testScope.runTest {
        assertTrue(dataSource.getTransactions("sgd", from).isEmpty())
    }

    @Test
    fun `balance after matches the previous balance and the amount`() = testScope.runTest {
        dataSource.getAccounts().forEach { account ->
            val newestFirst = dataSource.getTransactions(account.id, fromEpochMillis = 0)
                .sortedByDescending { it.timestampMillis }

            assertEquals(BigDecimal(account.balance), BigDecimal(newestFirst.first().balanceAfter))
            newestFirst.zipWithNext().forEach { (newer, older) ->
                val amount = BigDecimal(newer.amount)
                val change = if (TransactionType.valueOf(newer.type).isCredit) amount else amount.negate()
                assertEquals(BigDecimal(older.balanceAfter) + change, BigDecimal(newer.balanceAfter))
            }
        }
    }

    @Test(expected = AccountNotFoundException::class)
    fun `unknown account throws AccountNotFoundException`() = testScope.runTest {
        dataSource.getTransactions("missing", from)
    }
}
