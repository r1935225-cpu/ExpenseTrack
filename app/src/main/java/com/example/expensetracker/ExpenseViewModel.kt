package com.example.expensetracker

import android.app.Application
import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class Expense(
    val emoji: String,
    val title: String,
    val amount: String,
    val date: String,
    val category: String,
    val isCredit: Boolean = false
)

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences(
        "expense_tracker_prefs",
        Context.MODE_PRIVATE
    )

    private val gson = Gson()

    var userName      by mutableStateOf(prefs.getString("user_name", "Rahul") ?: "Rahul")
    var totalBalance  by mutableStateOf(prefs.getInt("total_balance", 42580))
    var monthlyIncome by mutableStateOf(prefs.getInt("monthly_income", 68000))
    var monthlyBudget by mutableStateOf(prefs.getInt("monthly_budget", 40000))

    val expenses = mutableStateListOf<Expense>()

    init {
        val json = prefs.getString("expenses_list", null)
        if (json != null) {
            try {
                val type = object : TypeToken<List<Expense>>() {}.type
                val saved: List<Expense> = gson.fromJson(json, type)
                expenses.addAll(saved)
            } catch (e: Exception) {
                loadDefaults()
            }
        } else {
            loadDefaults()
        }
    }

    private fun loadDefaults() {
        expenses.addAll(listOf(
            Expense("🍕", "Swiggy Order",     "- ₹349",    "Today, 1:30 PM",   "Food",  false),
            Expense("💼", "Salary Credit",    "+ ₹68,000", "May 1, 9:00 AM",   "Other", true),
            Expense("⚡", "Electricity Bill", "- ₹1,240",  "Apr 30, 11:00 AM", "Other", false)
        ))
        saveExpensesToPrefs()
    }

    fun updateProfile(name: String, balance: Int, income: Int, budget: Int) {
        userName      = name
        totalBalance  = balance
        monthlyIncome = income
        monthlyBudget = budget
        prefs.edit()
            .putString("user_name",     name)
            .putInt("total_balance",    balance)
            .putInt("monthly_income",   income)
            .putInt("monthly_budget",   budget)
            .apply()
    }

    fun addExpense(title: String, amount: String, category: String, note: String) {
        val amountInt = amount.toIntOrNull() ?: 0
        totalBalance -= amountInt
        prefs.edit().putInt("total_balance", totalBalance).apply()

        expenses.add(0, Expense(
            emoji    = getCategoryEmoji(category),
            title    = title,
            amount   = "- ₹$amount",
            date     = "Just now",
            category = category,
            isCredit = false
        ))
        saveExpensesToPrefs()
    }

    fun deleteExpense(expense: Expense) {
        if (!expense.isCredit) {
            val amountInt = expense.amount
                .replace("- ₹", "")
                .replace(",", "")
                .toIntOrNull() ?: 0
            totalBalance += amountInt
            prefs.edit().putInt("total_balance", totalBalance).apply()
        }
        expenses.remove(expense)
        saveExpensesToPrefs()
    }

    private fun saveExpensesToPrefs() {
        prefs.edit()
            .putString("expenses_list", gson.toJson(expenses.toList()))
            .apply()
    }

    private fun getCategoryEmoji(category: String) = when (category) {
        "Food"     -> "🍕"
        "Travel"   -> "🚌"
        "Shopping" -> "🛍️"
        "Health"   -> "💊"
        "Fun"      -> "🎬"
        else       -> "💸"
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    @Suppress("UNCHECKED_CAST")
                    return ExpenseViewModel(application) as T
                }
            }
        }
    }
}