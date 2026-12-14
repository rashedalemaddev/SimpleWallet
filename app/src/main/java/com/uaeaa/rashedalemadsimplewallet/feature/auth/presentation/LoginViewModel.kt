package com.uaeaa.rashedalemadsimplewallet.feature.auth.presentation

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.uaeaa.rashedalemadsimplewallet.core.result.Outcome
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.Credentials
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.LoginUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val login: LoginUseCase,
) : ViewModel() {

    private val state = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = state.asStateFlow()

    /**
     * Backs the secure password field. Deliberately not saved to SavedStateHandle,
     * so the password never ends up in the saved instance state.
     */
    val password = TextFieldState()

    fun onEmailChange(email: String) {
        state.update { it.copy(email = email, error = null) }
    }

    fun onPasswordChange() {
        state.update { it.copy(error = null) }
    }

    fun onLoginClick() {
        val current = state.value
        if (current.isLoading) return
        state.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            when (val outcome = login(Credentials(current.email, password.text.toString()))) {
                is Outcome.Success -> {
                    password.clearText()
                    state.update { it.copy(isLoading = false) }
                }
                is Outcome.Failure -> state.update { it.copy(isLoading = false, error = outcome.error) }
            }
        }
    }

    companion object {
        fun factory(loginUseCase: LoginUseCase): ViewModelProvider.Factory = viewModelFactory {
            initializer { LoginViewModel(loginUseCase) }
        }
    }
}
