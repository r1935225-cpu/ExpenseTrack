package com.example.expensetracker

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun NavGraph(expenseViewModel: ExpenseViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                viewModel = expenseViewModel,
                onAddClick = { navController.navigate("add_expense") },
                onProfileClick = { navController.navigate("profile") },
                onStatsClick = { navController.navigate("statistics") }
            )
        }
        composable("add_expense") {
            AddExpenseScreen(
                viewModel = expenseViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable("profile") {
            ProfileScreen(
                viewModel = expenseViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable("statistics") {
            StatisticsScreen(
                viewModel = expenseViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}