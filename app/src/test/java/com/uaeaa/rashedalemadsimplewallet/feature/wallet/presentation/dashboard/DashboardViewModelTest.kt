package com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.dashboard

import com.uaeaa.rashedalemadsimplewallet.R
import com.uaeaa.rashedalemadsimplewallet.core.format.MoneyFormatter
import com.uaeaa.rashedalemadsimplewallet.core.ui.UiState
import com.uaeaa.rashedalemadsimplewallet.feature.auth.data.InMemorySessionRepository
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.LogoutUseCase
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.User
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.GetAccountsUseCase
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.WalletError
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.model.AccountUiModel
import com.uaeaa.rashedalemadsimplewallet.testutil.FakeWalletRepository
import com.uaeaa.rashedalemadsimplewallet.testutil.MainDispatcherRule
import com.uaeaa.rashedalemadsimplewallet.testutil.TestData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeWalletRepository()
    private val sessionRepository = InMemorySessionRepository().apply { start(User("user@example.com")) }

    private fun createViewModel() = DashboardViewModel(
        getAccounts = GetAccountsUseCase(repository),
        logout = LogoutUseCase(sessionRepository),
        moneyFormatter = MoneyFormatter(Locale.US),
    )

    @Test
    fun `loads accounts as formatted items`() = runTest {
        repository.accounts = listOf(TestData.usdAccount, TestData.eurAccount)
        val viewModel = createViewModel()
        assertEquals(UiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()

        assertEquals(
            UiState.Success(
                listOf(
                    AccountUiModel(id = "usd", name = "USD Account", balance = "$12,450.00"),
                    AccountUiModel(id = "eur", name = "EUR Account", balance = "€4,820.00"),
                ),
            ),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `no accounts shows Empty`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(UiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `failure shows Error and retry reloads`() = runTest {
        repository.error = WalletError.Unexpected
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertEquals(UiState.Error(R.string.wallet_error_unexpected), viewModel.uiState.value)

        repository.error = null
        repository.accounts = listOf(TestData.usdAccount)
        viewModel.onRetry()
        assertEquals(UiState.Loading, viewModel.uiState.value)
        advanceUntilIdle()

        assertEquals(1, (viewModel.uiState.value as UiState.Success).data.size)
    }

    @Test
    fun `logout clears the session`() = runTest {
        val viewModel = createViewModel()

        viewModel.onLogoutClick()

        assertNull(sessionRepository.currentUser.value)
    }
}
