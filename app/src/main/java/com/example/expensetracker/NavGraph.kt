package com.example.expensetracker

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun NavGraph(expenseViewModel: ExpenseViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "main") {

        // main = bottom nav screen (Home, Transaction, Analytics, Account)
        composable("main") {
            MainScreen(
                expenseViewModel  = expenseViewModel,
                onAddExpenseClick = { navController.navigate("add_expense") },
                onAddMoneyClick   = { navController.navigate("add_money") }
            )
        }

        // add expense full screen
        composable("add_expense") {
            AddExpenseScreen(
                viewModel   = expenseViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // add money full screen
        composable("add_money") {
            AddMoneyScreen(
                viewModel   = expenseViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}