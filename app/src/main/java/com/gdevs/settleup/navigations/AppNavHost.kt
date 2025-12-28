package com.gdevs.settleup.navigations

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gdevs.settleup.screens.HomeScreen
import com.gdevs.settleup.screens.NameEntryScreen
import com.gdevs.settleup.screens.PaymentEntryScreen
import com.gdevs.settleup.screens.SettlementScreen
import com.gdevs.settleup.viewmodel.SettleUpViewModel

@Composable
fun AppNavHost(modifier: Modifier) {
    val navController = rememberNavController()
    val viewModel: SettleUpViewModel = viewModel()

    NavHost(navController = navController, startDestination = "home") {
        composable(route = "home") {
            HomeScreen(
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
                viewModel = viewModel
            )
        }
    }
}