package com.uaeaa.rashedalemadsimplewallet.feature.auth.presentation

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

    fun onEmailChange(email: String) {
        state.update { it.copy(email = email, error = null) }
    }

    fun onPasswordChange(password: String) {
        state.update { it.copy(password = password, error = null) }
    }

    fun onLoginClick() {
        val current = state.value
        if (current.isLoading) return
        state.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            when (val outcome = login(Credentials(current.email, current.password))) {
                is Outcome.Success -> state.update { it.copy(isLoading = false, password = "") }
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
