package com.swbasmx.mogmocompose.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.swbasmx.mogmocompose.data.Repository
import com.swbasmx.mogmocompose.ui.screens.AccountDetailScreen
import com.swbasmx.mogmocompose.ui.screens.AddAccountScreen
import com.swbasmx.mogmocompose.ui.screens.HomeScreen
import com.swbasmx.mogmocompose.ui.screens.OnboardingScreen
import com.swbasmx.mogmocompose.ui.screens.SettingsScreen
import com.swbasmx.mogmocompose.ui.viewmodel.AccountDetailViewModel
import com.swbasmx.mogmocompose.ui.viewmodel.AddAccountViewModel
import com.swbasmx.mogmocompose.ui.viewmodel.HomeViewModel
import com.swbasmx.mogmocompose.ui.viewmodel.SettingsViewModel

object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val ADD_ACCOUNT = "add_account"
    const val ACCOUNT_DETAIL = "account/{id}"
    const val SETTINGS = "settings"
    fun accountDetail(id: Long) = "account/$id"
}

@Composable
fun MogmoNavHost(repository: Repository, settingsVm: SettingsViewModel) {
    val navController = rememberNavController()
    val onboardingDone by settingsVm.onboardingDone.collectAsState()
    val start = if (onboardingDone) Routes.HOME else Routes.ONBOARDING

    NavHost(navController = navController, startDestination = start) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(onFinish = {
                settingsVm.setOnboardingDone()
                navController.navigate(Routes.HOME) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
            })
        }
        composable(Routes.HOME) {
            val vm: HomeViewModel = viewModel(factory = HomeViewModel.factory(repository))
            HomeScreen(
                viewModel = vm,
                onAddAccount = { navController.navigate(Routes.ADD_ACCOUNT) },
                onAccountClick = { navController.navigate(Routes.accountDetail(it)) },
                onSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(Routes.ADD_ACCOUNT) {
            val vm: AddAccountViewModel = viewModel(factory = AddAccountViewModel.factory(repository))
            AddAccountScreen(viewModel = vm, onDone = { navController.popBackStack() })
        }
        composable(
            Routes.ACCOUNT_DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStack ->
            val id = backStack.arguments?.getLong("id") ?: 0L
            val vm: AccountDetailViewModel = viewModel(factory = AccountDetailViewModel.factory(repository, id))
            AccountDetailScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(viewModel = settingsVm, onBack = { navController.popBackStack() })
        }
    }
}