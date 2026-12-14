package com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.uaeaa.rashedalemadsimplewallet.core.format.MoneyFormatter
import com.uaeaa.rashedalemadsimplewallet.core.ui.UiState
import com.uaeaa.rashedalemadsimplewallet.core.ui.toUiState
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.LogoutUseCase
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.GetAccountsUseCase
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.WalletError
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.model.AccountUiModel
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.model.toUiModel
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.toMessageRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val getAccounts: GetAccountsUseCase,
    private val logout: LogoutUseCase,
    private val moneyFormatter: MoneyFormatter,
) : ViewModel() {

    private val state = MutableStateFlow<UiState<List<AccountUiModel>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<AccountUiModel>>> = state.asStateFlow()

    init {
        loadAccounts()
    }

    fun onRetry() = loadAccounts()

    fun onLogoutClick() = logout()

    private fun loadAccounts() {
        state.value = UiState.Loading
        viewModelScope.launch {
            state.value = getAccounts().toUiState(
                isEmpty = { it.isEmpty() },
                errorMessageRes = WalletError::toMessageRes,
            ) { accounts -> accounts.map { it.toUiModel(moneyFormatter) } }
        }
    }

    companion object {
        fun factory(
            getAccounts: GetAccountsUseCase,
            logout: LogoutUseCase,
            moneyFormatter: MoneyFormatter,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { DashboardViewModel(getAccounts, logout, moneyFormatter) }
        }
    }
}
