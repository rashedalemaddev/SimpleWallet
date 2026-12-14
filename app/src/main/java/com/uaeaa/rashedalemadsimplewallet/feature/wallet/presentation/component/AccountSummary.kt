package com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.uaeaa.rashedalemadsimplewallet.R
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.model.AccountUiModel

@Composable
fun AccountSummary(
    account: AccountUiModel,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = account.name, style = MaterialTheme.typography.titleMedium)
        Text(
            text = stringResource(R.string.balance_value, account.balance),
            style = MaterialTheme.typography.headlineSmall,
        )
    }
}
