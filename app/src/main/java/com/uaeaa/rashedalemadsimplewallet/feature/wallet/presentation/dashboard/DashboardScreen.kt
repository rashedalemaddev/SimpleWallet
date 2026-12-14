package com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.uaeaa.rashedalemadsimplewallet.R
import com.uaeaa.rashedalemadsimplewallet.app.theme.WalletTheme
import com.uaeaa.rashedalemadsimplewallet.core.ui.StateContent
import com.uaeaa.rashedalemadsimplewallet.core.ui.UiState
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.component.AccountSummary
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.component.WalletTopBar
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.model.AccountUiModel

@Composable
fun DashboardRoute(
    viewModel: DashboardViewModel,
    onAccountClick: (accountId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DashboardScreen(
        state = state,
        onAccountClick = onAccountClick,
        onRetry = viewModel::onRetry,
        onLogoutClick = viewModel::onLogoutClick,
        modifier = modifier,
    )
}

@Composable
fun DashboardScreen(
    state: UiState<List<AccountUiModel>>,
    onAccountClick: (accountId: String) -> Unit,
    onRetry: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            WalletTopBar(
                title = stringResource(R.string.dashboard_title),
                actions = {
                    TextButton(onClick = onLogoutClick) { Text(stringResource(R.string.action_logout)) }
                },
            )
        },
    ) { padding ->
        StateContent(
            state = state,
            emptyMessageRes = R.string.dashboard_empty,
            onRetry = onRetry,
            modifier = Modifier.padding(padding),
        ) { accounts ->
            AccountList(accounts = accounts, onAccountClick = onAccountClick)
        }
    }
}

@Composable
private fun AccountList(
    accounts: List<AccountUiModel>,
    onAccountClick: (accountId: String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(accounts, key = { it.id }) { account ->
            Card(
                onClick = { onAccountClick(account.id) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                AccountSummary(account = account, modifier = Modifier.padding(16.dp))
            }
        }
    }
}

private val previewAccounts = listOf(
    AccountUiModel(id = "usd", name = "USD Account", balance = "$12,450.00"),
    AccountUiModel(id = "eur", name = "EUR Account", balance = "€4,820.00"),
    AccountUiModel(id = "sgd", name = "SGD Account", balance = "S$8,250.00"),
)

@Preview(showBackground = true)
@Composable
private fun DashboardSuccessPreview() = DashboardPreview(UiState.Success(previewAccounts))

@Preview(showBackground = true)
@Composable
private fun DashboardLoadingPreview() = DashboardPreview(UiState.Loading)

@Preview(showBackground = true)
@Composable
private fun DashboardEmptyPreview() = DashboardPreview(UiState.Empty)

@Preview(showBackground = true)
@Composable
private fun DashboardErrorPreview() = DashboardPreview(UiState.Error(R.string.wallet_error_unexpected))

@Composable
private fun DashboardPreview(state: UiState<List<AccountUiModel>>) {
    WalletTheme {
        DashboardScreen(state = state, onAccountClick = {}, onRetry = {}, onLogoutClick = {})
    }
}
