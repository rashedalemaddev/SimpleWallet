package com.uaeaa.rashedalemadsimplewallet.core.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.uaeaa.rashedalemadsimplewallet.R

/** Renders the Loading, Empty and Error states the same way on every screen; [content] renders Success. */
@Composable
fun <T> StateContent(
    state: UiState<T>,
    @StringRes emptyMessageRes: Int,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    when (state) {
        UiState.Loading -> CenteredBox(modifier) { CircularProgressIndicator() }
        UiState.Empty -> CenteredBox(modifier) { Message(emptyMessageRes) }
        is UiState.Error -> CenteredBox(modifier) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Message(state.messageRes)
                Button(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
            }
        }
        is UiState.Success -> Box(modifier) { content(state.data) }
    }
}

@Composable
private fun CenteredBox(modifier: Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun Message(@StringRes messageRes: Int) {
    Text(
        text = stringResource(messageRes),
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
    )
}
