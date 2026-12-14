package com.uaeaa.rashedalemadsimplewallet.app.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.uaeaa.rashedalemadsimplewallet.app.AppContainer
import com.uaeaa.rashedalemadsimplewallet.feature.auth.presentation.LoginRoute
import com.uaeaa.rashedalemadsimplewallet.feature.auth.presentation.LoginViewModel
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.dashboard.DashboardRoute
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.dashboard.DashboardViewModel
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.statement.StatementRoute
import com.uaeaa.rashedalemadsimplewallet.feature.wallet.presentation.statement.StatementViewModel

private object Routes {
    const val LOGIN = "login"
    const val DASHBOARD = "dashboard"
    const val STATEMENT = "statement/{${StatementViewModel.ACCOUNT_ID_ARG}}"

    fun statement(accountId: String) = "statement/${Uri.encode(accountId)}"
}

@Composable
fun WalletNavHost(
    container: AppContainer,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val currentUser by container.sessionRepository.currentUser.collectAsStateWithLifecycle()
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route

    SecureWindowEffect(secure = currentRoute != null && currentRoute != Routes.LOGIN)
    FollowSession(navController = navController, isSignedIn = currentUser != null)

    NavHost(navController = navController, startDestination = Routes.LOGIN, modifier = modifier) {
        composable(Routes.LOGIN) {
            LoginRoute(viewModel = viewModel(factory = LoginViewModel.factory(container.loginUseCase)))
        }
        composable(Routes.DASHBOARD) {
            DashboardRoute(
                viewModel = viewModel(
                    factory = DashboardViewModel.factory(
                        container.getAccountsUseCase,
                        container.logoutUseCase,
                        container.moneyFormatter,
                    ),
                ),
                onAccountClick = { accountId ->
                    navController.navigate(Routes.statement(accountId)) { launchSingleTop = true }
                },
            )
        }
        composable(
            route = Routes.STATEMENT,
            arguments = listOf(navArgument(StatementViewModel.ACCOUNT_ID_ARG) { type = NavType.StringType }),
        ) {
            StatementRoute(
                viewModel = viewModel(
                    factory = StatementViewModel.factory(
                        container.getAccountStatementUseCase,
                        container.moneyFormatter,
                        container.dateFormatter,
                    ),
                ),
                onBackClick = { navController.popBackStack(Routes.DASHBOARD, inclusive = false) },
            )
        }
    }
}

/**
 * Keeps navigation in step with the session: signing in opens the dashboard, and signing out
 * (or a back stack restored without a session) returns to login with the back stack cleared.
 */
@Composable
private fun FollowSession(navController: NavHostController, isSignedIn: Boolean) {
    LaunchedEffect(navController, isSignedIn) {
        val onLogin = navController.currentDestination?.route == Routes.LOGIN
        val target = when {
            isSignedIn && onLogin -> Routes.DASHBOARD
            !isSignedIn && !onLogin -> Routes.LOGIN
            else -> return@LaunchedEffect
        }
        navController.navigate(target) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }
}
