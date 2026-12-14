package com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.statement

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.model.StatementUiModel
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.model.TransactionUiModel

@Composable
fun StatementRoute(
    viewModel: StatementViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    StatementScreen(
        state = state,
        onBackClick = onBackClick,
        onRetry = viewModel::onRetry,
        modifier = modifier,
    )
}

@Composable
fun StatementScreen(
    state: UiState<StatementUiModel>,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            WalletTopBar(title = stringResource(R.string.statement_title), onBackClick = onBackClick)
        },
    ) { padding ->
        StateContent(
            state = state,
            emptyMessageRes = R.string.statement_empty,
            onRetry = onRetry,
            modifier = Modifier.padding(padding),
        ) { statement ->
            Statement(statement)
        }
    }
}

@Composable
private fun Statement(statement: StatementUiModel) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item(key = "header") {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AccountSummary(account = statement.account)
                Text(
                    text = stringResource(R.string.statement_period),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            HorizontalDivider()
        }
        items(statement.transactions, key = { it.id }) { transaction ->
            TransactionRow(transaction)
            HorizontalDivider()
        }
    }
}

@Composable
private fun TransactionRow(transaction: TransactionUiModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = transaction.date, style = MaterialTheme.typography.labelLarge)
            Text(text = transaction.description, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = stringResource(
                    R.string.statement_type_and_time,
                    stringResource(transaction.typeLabelRes),
                    transaction.time,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = transaction.amount,
                style = MaterialTheme.typography.titleMedium,
                color = if (transaction.isCredit) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
            Text(
                text = stringResource(R.string.balance_value, transaction.balanceAfter),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private val previewStatement = StatementUiModel(
    account = AccountUiModel(id = "usd", name = "USD Account", balance = "$12,450.00"),
    transactions = listOf(
        TransactionUiModel(
            id = "usd-1",
            date = "01 Aug 2026",
            time = "14:05",
            description = "Grocery store",
            typeLabelRes = R.string.transaction_type_payment,
            amount = "-$120.00",
            isCredit = false,
            balanceAfter = "$12,450.00",
        ),
        TransactionUiModel(
            id = "usd-2",
            date = "29 Jul 2026",
            time = "09:30",
            description = "Cash deposit",
            typeLabelRes = R.string.transaction_type_deposit,
            amount = "+$500.00",
            isCredit = true,
            balanceAfter = "$12,570.00",
        ),
    ),
)

@Preview(showBackground = true)
@Composable
private fun StatementSuccessPreview() = StatementPreview(UiState.Success(previewStatement))

@Preview(showBackground = true)
@Composable
private fun StatementLoadingPreview() = StatementPreview(UiState.Loading)

@Preview(showBackground = true)
@Composable
private fun StatementEmptyPreview() = StatementPreview(UiState.Empty)

@Preview(showBackground = true)
@Composable
private fun StatementErrorPreview() = StatementPreview(UiState.Error(R.string.wallet_error_unexpected))

@Composable
private fun StatementPreview(state: UiState<StatementUiModel>) {
    WalletTheme {
        StatementScreen(state = state, onBackClick = {}, onRetry = {})
    }
}
