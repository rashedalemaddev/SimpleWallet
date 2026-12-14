package com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.statement

import androidx.lifecycle.SavedStateHandle
import com.uaeaa.rashedalemadsimplewallet.R
import com.uaeaa.rashedalemadsimplewallet.core.format.DateFormatter
import com.uaeaa.rashedalemadsimplewallet.core.format.MoneyFormatter
import com.uaeaa.rashedalemadsimplewallet.core.ui.UiState
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.GetAccountStatementUseCase
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.TransactionType
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.WalletError
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.model.AccountUiModel
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.model.StatementUiModel
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.model.TransactionUiModel
import com.uaeaa.rashedalemadsimplewallet.testutil.FakeWalletRepository
import com.uaeaa.rashedalemadsimplewallet.testutil.MainDispatcherRule
import com.uaeaa.rashedalemadsimplewallet.testutil.TestData
import com.uaeaa.rashedalemadsimplewallet.testutil.TestData.transaction
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class StatementViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeWalletRepository(accounts = listOf(TestData.usdAccount))

    private fun createViewModel(accountId: String = "usd") = StatementViewModel(
        savedStateHandle = SavedStateHandle(mapOf(StatementViewModel.ACCOUNT_ID_ARG to accountId)),
        getAccountStatement = GetAccountStatementUseCase(repository, TestData.clock),
        moneyFormatter = MoneyFormatter(Locale.US),
        dateFormatter = DateFormatter(TestData.clock.zone, Locale.US),
    )

    @Test
    fun `loads the statement as formatted rows, newest first`() = runTest {
        repository.transactions = listOf(
            transaction(
                id = "older",
                timestamp = Instant.parse("2026-07-28T06:00:00Z"),
                type = TransactionType.DEPOSIT,
                amount = "500.00",
                balanceAfter = "12570.00",
            ),
            transaction(
                id = "newer",
                timestamp = Instant.parse("2026-07-31T10:05:00Z"),
                amount = "120.00",
                balanceAfter = "12450.00",
            ),
        )
        val viewModel = createViewModel()
        assertEquals(UiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()

        val expected = StatementUiModel(
            account = AccountUiModel(id = "usd", name = "USD Account", balance = "$12,450.00"),
            transactions = listOf(
                TransactionUiModel(
                    id = "newer",
                    date = "31 Jul 2026",
                    time = "14:05",
                    description = "Transaction newer",
                    typeLabelRes = R.string.transaction_type_payment,
                    amount = "-$120.00",
                    isCredit = false,
                    balanceAfter = "$12,450.00",
                ),
                TransactionUiModel(
                    id = "older",
                    date = "28 Jul 2026",
                    time = "10:00",
                    description = "Transaction older",
                    typeLabelRes = R.string.transaction_type_deposit,
                    amount = "+$500.00",
                    isCredit = true,
                    balanceAfter = "$12,570.00",
                ),
            ),
        )
        assertEquals(UiState.Success(expected), viewModel.uiState.value)
    }

    @Test
    fun `no transactions in the window shows Empty`() = runTest {
        repository.transactions = listOf(transaction("old", TestData.statementStart.minusSeconds(1)))
        val viewModel = createViewModel()

        advanceUntilIdle()

        assertEquals(UiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `unknown account shows the not found error`() = runTest {
        val viewModel = createViewModel(accountId = "missing")

        advanceUntilIdle()

        assertEquals(UiState.Error(R.string.wallet_error_account_not_found), viewModel.uiState.value)
    }

    @Test
    fun `retry after a failure loads the statement`() = runTest {
        repository.error = WalletError.Unexpected
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertEquals(UiState.Error(R.string.wallet_error_unexpected), viewModel.uiState.value)

        repository.error = null
        repository.transactions = listOf(transaction("recent", TestData.statementStart))
        viewModel.onRetry()
        assertEquals(UiState.Loading, viewModel.uiState.value)
        advanceUntilIdle()

        assertEquals(listOf("recent"), (viewModel.uiState.value as UiState.Success).data.transactions.map { it.id })
    }
}
