package com.example.expensetracker

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun NavGraph(expenseViewModel: ExpenseViewModel) {
    val navController = rememberNavController()


    val startDestination = if (expenseViewModel.isFirstLaunch) "onboarding" else "main"

    NavHost(navController = navController, startDestination = startDestination) {


        composable("onboarding") {
            OnboardingScreen(
                viewModel  = expenseViewModel,
                onComplete = {
                    navController.navigate("main") {

                        popUpTo("onboarding") { inclusive = true }
                    }
                }
            )
        }

        // main — bottom nav screen
        composable("main") {
            MainScreen(
                expenseViewModel  = expenseViewModel,
                onAddExpenseClick = { navController.navigate("add_expense") },
                onAddMoneyClick   = { navController.navigate("add_money") }
            )
        }

        composable("add_expense") {
            AddExpenseScreen(
                viewModel   = expenseViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("add_money") {
            AddMoneyScreen(
                viewModel   = expenseViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}