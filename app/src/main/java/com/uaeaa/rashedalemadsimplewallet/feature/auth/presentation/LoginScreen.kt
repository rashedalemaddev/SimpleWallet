package com.uaeaa.rashedalemadsimplewallet.feature.auth.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.uaeaa.rashedalemadsimplewallet.R
import com.uaeaa.rashedalemadsimplewallet.app.theme.WalletTheme
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.LoginError
import kotlinx.coroutines.flow.drop

@Composable
fun LoginRoute(
    viewModel: LoginViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LoginScreen(
        state = state,
        passwordState = viewModel.password,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLoginClick = viewModel::onLoginClick,
        modifier = modifier,
    )
}

@Composable
fun LoginScreen(
    state: LoginUiState,
    passwordState: TextFieldState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnPasswordChange by rememberUpdatedState(onPasswordChange)
    LaunchedEffect(passwordState) {
        snapshotFlow { passwordState.text.toString() }
            .drop(1)
            .collect { currentOnPasswordChange() }
    }
    Scaffold(modifier = modifier) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            Text(
                text = stringResource(R.string.login_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            OutlinedTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = { Text(stringResource(R.string.login_email_label)) },
                isError = state.isEmailError,
                enabled = !state.isLoading,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            PasswordField(
                state = passwordState,
                isError = state.isPasswordError,
                enabled = !state.isLoading,
                onDone = onLoginClick,
            )
            state.error?.let { error ->
                Text(
                    text = stringResource(error.toMessageRes()),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Button(
                onClick = onLoginClick,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.login_button))
                }
            }
        }
    }
}

/**
 * Secure password field: copy and cut are always blocked. The eye toggle only switches the
 * obscuration; its saved state is a boolean, never the password.
 */
@Composable
private fun PasswordField(
    state: TextFieldState,
    isError: Boolean,
    enabled: Boolean,
    onDone: () -> Unit,
) {
    var isPasswordVisible by rememberSaveable { mutableStateOf(false) }
    OutlinedSecureTextField(
        state = state,
        label = { Text(stringResource(R.string.login_password_label)) },
        isError = isError,
        enabled = enabled,
        textObfuscationMode = if (isPasswordVisible) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
        trailingIcon = {
            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                Icon(
                    painter = painterResource(
                        if (isPasswordVisible) R.drawable.ic_visibility_off else R.drawable.ic_visibility,
                    ),
                    contentDescription = stringResource(
                        if (isPasswordVisible) R.string.login_hide_password else R.string.login_show_password,
                    ),
                )
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            autoCorrectEnabled = false,
        ),
        onKeyboardAction = { onDone() },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenEmptyPreview() {
    LoginScreenPreview(LoginUiState())
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenLoadingPreview() {
    LoginScreenPreview(LoginUiState(email = "user@example.com", isLoading = true))
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenErrorPreview() {
    LoginScreenPreview(
        LoginUiState(email = "user@example.com", error = LoginError.InvalidCredentials),
    )
}

@Composable
private fun LoginScreenPreview(state: LoginUiState) {
    WalletTheme {
        LoginScreen(
            state = state,
            passwordState = remember { TextFieldState() },
            onEmailChange = {},
            onPasswordChange = {},
            onLoginClick = {},
        )
    }
}
