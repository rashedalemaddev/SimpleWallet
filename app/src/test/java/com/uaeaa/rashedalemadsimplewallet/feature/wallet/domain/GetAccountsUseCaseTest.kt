package com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain

import com.uaeaa.rashedalemadsimplewallet.core.result.Outcome
import com.uaeaa.rashedalemadsimplewallet.testutil.FakeWalletRepository
import com.uaeaa.rashedalemadsimplewallet.testutil.TestData
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetAccountsUseCaseTest {

    private val repository = FakeWalletRepository()
    private val getAccounts = GetAccountsUseCase(repository)

    @Test
    fun `returns accounts from the repository`() = runTest {
        repository.accounts = listOf(TestData.usdAccount, TestData.eurAccount)

        assertEquals(Outcome.Success(listOf(TestData.usdAccount, TestData.eurAccount)), getAccounts())
    }

    @Test
    fun `propagates repository errors`() = runTest {
        repository.error = WalletError.Unexpected

        assertEquals(Outcome.Failure(WalletError.Unexpected), getAccounts())
    }
}
