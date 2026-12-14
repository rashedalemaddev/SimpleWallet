package com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.statement

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.uaeaa.rashedalemadsimplewallet.core.format.DateFormatter
import com.uaeaa.rashedalemadsimplewallet.core.format.MoneyFormatter
import com.uaeaa.rashedalemadsimplewallet.core.ui.UiState
import com.uaeaa.rashedalemadsimplewallet.core.ui.toUiState
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.GetAccountStatementUseCase
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.WalletError
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.model.StatementUiModel
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.model.toUiModel
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.toMessageRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StatementViewModel(
    savedStateHandle: SavedStateHandle,
    private val getAccountStatement: GetAccountStatementUseCase,
    private val moneyFormatter: MoneyFormatter,
    private val dateFormatter: DateFormatter,
) : ViewModel() {

    private val accountId: String = checkNotNull(savedStateHandle[ACCOUNT_ID_ARG])

    private val state = MutableStateFlow<UiState<StatementUiModel>>(UiState.Loading)
    val uiState: StateFlow<UiState<StatementUiModel>> = state.asStateFlow()

    init {
        loadStatement()
    }

    fun onRetry() = loadStatement()

    private fun loadStatement() {
        state.value = UiState.Loading
        viewModelScope.launch {
            state.value = getAccountStatement(accountId).toUiState(
                isEmpty = { it.transactions.isEmpty() },
                errorMessageRes = WalletError::toMessageRes,
            ) { statement -> statement.toUiModel(moneyFormatter, dateFormatter) }
        }
    }

    companion object {
        const val ACCOUNT_ID_ARG = "accountId"

        fun factory(
            getAccountStatement: GetAccountStatementUseCase,
            moneyFormatter: MoneyFormatter,
            dateFormatter: DateFormatter,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                StatementViewModel(createSavedStateHandle(), getAccountStatement, moneyFormatter, dateFormatter)
            }
        }
    }
}
