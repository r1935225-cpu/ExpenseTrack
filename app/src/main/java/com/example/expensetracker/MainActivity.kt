package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels

class MainActivity : ComponentActivity() {

    private val expenseViewModel: ExpenseViewModel by viewModels {
        ExpenseViewModel.factory(application)  //  uses our custom factory
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NavGraph(expenseViewModel = expenseViewModel)
        }
    }
}