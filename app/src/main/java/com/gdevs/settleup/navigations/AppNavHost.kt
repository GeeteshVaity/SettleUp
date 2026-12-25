package com.gdevs.settleup.navigations

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gdevs.settleup.screens.HomeScreen
import com.gdevs.settleup.screens.GroupDetailScreen
import com.gdevs.settleup.screens.NameEntryScreen
import com.gdevs.settleup.screens.PaymentEntryScreen
import com.gdevs.settleup.screens.SettingsScreen
import com.gdevs.settleup.screens.AboutDeveloperScreen
import com.gdevs.settleup.screens.SettlementScreen
import com.gdevs.settleup.viewmodel.SettleUpViewModel

@Composable
fun AppNavHost(modifier: Modifier) {
    val navController = rememberNavController()
    val viewModel: SettleUpViewModel = viewModel()

    NavHost(navController = navController, startDestination = "home", modifier = modifier) {
        composable(route = "home") {
            HomeScreen(
                viewModel = viewModel,
                navController = navController
            )
        }
        composable(route = "groupDetail") {
            GroupDetailScreen(
                viewModel = viewModel,
                navController = navController
            )
        }
        composable(route = "nameEntry") {
            NameEntryScreen(
                viewModel = viewModel,
                navController = navController
            )
        }
        composable(route = "paymentEntry") {
            PaymentEntryScreen(
                viewModel = viewModel,
                navController = navController
            )
        }

        composable(route = "settlement") {
            SettlementScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(route = "settings") {
            SettingsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onOpenAbout = { navController.navigate("aboutDeveloper") }
            )
        }
        composable(route = "aboutDeveloper") {
            AboutDeveloperScreen(onBack = { navController.popBackStack() })
        }
    }
}