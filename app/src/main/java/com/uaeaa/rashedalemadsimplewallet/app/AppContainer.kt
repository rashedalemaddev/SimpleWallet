package com.uaeaa.rashedalemadsimplewallet.app

import com.uaeaa.rashedalemadsimplewallet.core.format.DateFormatter
import com.uaeaa.rashedalemadsimplewallet.core.format.MoneyFormatter
import com.uaeaa.rashedalemadsimplewallet.feature.auth.data.DefaultAuthRepository
import com.uaeaa.rashedalemadsimplewallet.feature.auth.data.InMemorySessionRepository
import com.uaeaa.rashedalemadsimplewallet.feature.auth.data.remote.MockAuthRemoteDataSource
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.CredentialsValidator
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.LoginUseCase
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.LogoutUseCase
import com.uaeaa.rashedalemadsimplewallet.feature.auth.domain.SessionRepository
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.data.DefaultWalletRepository
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.data.remote.MockWalletRemoteDataSource
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.GetAccountStatementUseCase
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.domain.GetAccountsUseCase
import kotlinx.coroutines.Dispatchers
import java.time.Clock
import java.util.Locale

/**
 * Manual dependency injection: creates the app-wide object graph once.
 * Replacing a mock data source with a real one only changes this class.
 */
class AppContainer {

    private val clock: Clock = Clock.systemDefaultZone()
    private val ioDispatcher = Dispatchers.IO
    private val locale: Locale = Locale.getDefault()

    val moneyFormatter = MoneyFormatter(locale)
    val dateFormatter = DateFormatter(clock.zone, locale)

    val sessionRepository: SessionRepository = InMemorySessionRepository()
    private val authRepository = DefaultAuthRepository(MockAuthRemoteDataSource(ioDispatcher))
    private val walletRepository = DefaultWalletRepository(MockWalletRemoteDataSource(clock, ioDispatcher))

    val loginUseCase = LoginUseCase(CredentialsValidator(), authRepository, sessionRepository)
    val logoutUseCase = LogoutUseCase(sessionRepository)
    val getAccountsUseCase = GetAccountsUseCase(walletRepository)
    val getAccountStatementUseCase = GetAccountStatementUseCase(walletRepository, clock)
}
