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
import java.text.SimpleDateFormat
import java.util.*

data class Expense(
    val emoji: String,
    val title: String,
    val amount: String,
    val date: String,
    val category: String,
    val isCredit: Boolean = false
)

data class SavingsGoal(
    val id: String        = System.currentTimeMillis().toString(),
    val title: String     = "",
    val emoji: String     = "🎯",
    val targetAmount: Int = 0,
    val savedAmount: Int  = 0
)

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("expense_tracker_prefs", Context.MODE_PRIVATE)
    private val gson  = Gson()

    // first launch check — true = onboarding screen dikhao
    var isFirstLaunch by mutableStateOf(prefs.getBoolean("is_first_launch", true))

    var userName      by mutableStateOf(prefs.getString("user_name",    "") ?: "")
    var totalBalance  by mutableStateOf(prefs.getInt("total_balance",   0))
    var monthlyIncome by mutableStateOf(prefs.getInt("monthly_income",  0))
    var monthlyBudget by mutableStateOf(prefs.getInt("monthly_budget",  0))

    val expenses = mutableStateListOf<Expense>()
    val goals    = mutableStateListOf<SavingsGoal>()

    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        return sdf.format(Date())
    }

    init {
        // load expenses
        val json = prefs.getString("expenses_list", null)
        if (json != null) {
            try {
                val type = object : TypeToken<List<Expense>>() {}.type
                expenses.addAll(gson.fromJson<List<Expense>>(json, type))
            } catch (e: Exception) { }
        }

        // load goals
        val goalsJson = prefs.getString("goals_list", null)
        if (goalsJson != null) {
            try {
                val type = object : TypeToken<List<SavingsGoal>>() {}.type
                goals.addAll(gson.fromJson<List<SavingsGoal>>(goalsJson, type))
            } catch (e: Exception) { }
        }
    }

    // called when user finishes onboarding
    fun completeOnboarding(name: String, balance: Int, income: Int, budget: Int) {
        userName      = name
        totalBalance  = balance
        monthlyIncome = income
        monthlyBudget = budget
        isFirstLaunch = false
        prefs.edit()
            .putString("user_name",       name)
            .putInt("total_balance",      balance)
            .putInt("monthly_income",     income)
            .putInt("monthly_budget",     budget)
            .putBoolean("is_first_launch", false)
            .apply()
    }

    fun updateProfile(name: String, balance: Int, income: Int, budget: Int) {
        userName      = name
        totalBalance  = balance
        monthlyIncome = income
        monthlyBudget = budget
        prefs.edit()
            .putString("user_name",    name)
            .putInt("total_balance",   balance)
            .putInt("monthly_income",  income)
            .putInt("monthly_budget",  budget)
            .apply()
    }

    fun addExpense(title: String, amount: String, category: String, note: String) {
        val amt = amount.toIntOrNull() ?: 0
        // balance automatically updates — screen redraws because mutableStateOf
        totalBalance -= amt
        prefs.edit().putInt("total_balance", totalBalance).apply()
        expenses.add(0, Expense(
            emoji    = getCategoryEmoji(category),
            title    = title,
            amount   = "- ₹$amount",
            date     = getCurrentDate(),
            category = category,
            isCredit = false
        ))
        saveExpensesToPrefs()
    }

    fun addIncome(title: String, amount: String) {
        val amt = amount.toIntOrNull() ?: 0
        totalBalance  += amt
        monthlyIncome += amt
        prefs.edit()
            .putInt("total_balance",  totalBalance)
            .putInt("monthly_income", monthlyIncome)
            .apply()
        expenses.add(0, Expense(
            emoji    = "💰",
            title    = title,
            amount   = "+ ₹$amount",
            date     = getCurrentDate(),
            category = "Income",
            isCredit = true
        ))
        saveExpensesToPrefs()
    }

    fun deleteExpense(expense: Expense) {
        if (!expense.isCredit) {
            val amt = expense.amount.replace("- ₹","").replace(",","").toIntOrNull() ?: 0
            totalBalance += amt
            prefs.edit().putInt("total_balance", totalBalance).apply()
        }
        expenses.remove(expense)
        saveExpensesToPrefs()
    }

    // ── Goals Functions ────────────────────────────────────────────────────────
    fun addGoal(title: String, emoji: String, targetAmount: Int) {
        goals.add(SavingsGoal(
            id           = System.currentTimeMillis().toString(),
            title        = title,
            emoji        = emoji,
            targetAmount = targetAmount,
            savedAmount  = 0
        ))
        saveGoalsToPrefs()
    }

    fun addMoneyToGoal(goalId: String, amount: Int) {
        val index = goals.indexOfFirst { it.id == goalId }
        if (index != -1 && amount > 0) {
            val goal       = goals[index]
            val newSaved   = (goal.savedAmount + amount).coerceAtMost(goal.targetAmount)
            val actualDeducted = newSaved - goal.savedAmount
            goals[index]   = goal.copy(savedAmount = newSaved)
            // deduct from balance — you are setting aside money
            totalBalance  -= actualDeducted
            prefs.edit().putInt("total_balance", totalBalance).apply()
            saveGoalsToPrefs()
        }
    }

    fun deleteGoal(goalId: String) {
        val goal = goals.find { it.id == goalId }
        if (goal != null) {
            // refund saved amount back to balance
            totalBalance += goal.savedAmount
            prefs.edit().putInt("total_balance", totalBalance).apply()
            goals.removeIf { it.id == goalId }
            saveGoalsToPrefs()
        }
    }

    private fun saveGoalsToPrefs() {
        prefs.edit().putString("goals_list", gson.toJson(goals.toList())).apply()
    }

    private fun saveExpensesToPrefs() {
        prefs.edit().putString("expenses_list", gson.toJson(expenses.toList())).apply()
    }

    private fun getCategoryEmoji(category: String) = when (category) {
        "Food"     -> "🍕"
        "Travel"   -> "🚌"
        "Shopping" -> "🛍️"
        "Health"   -> "💊"
        "Fun"      -> "🎬"
        "Bills"    -> "⚡"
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