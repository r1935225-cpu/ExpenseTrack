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

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("expense_tracker_prefs", Context.MODE_PRIVATE)
    private val gson  = Gson()

    var userName      by mutableStateOf(prefs.getString("user_name",    "Shubham") ?: "Shubham")
    var totalBalance  by mutableStateOf(prefs.getInt("total_balance",   42580))
    var monthlyIncome by mutableStateOf(prefs.getInt("monthly_income",  68000))
    var monthlyBudget by mutableStateOf(prefs.getInt("monthly_budget",  40000))

    val expenses = mutableStateListOf<Expense>()

    // returns current date like "29 May, 02:30 PM"
    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        return sdf.format(Date())
    }

    init {
        val json = prefs.getString("expenses_list", null)
        if (json != null) {
            try {
                val type = object : TypeToken<List<Expense>>() {}.type
                val saved: List<Expense> = gson.fromJson(json, type)
                expenses.addAll(saved)
            } catch (e: Exception) { loadDefaults() }
        } else { loadDefaults() }
    }

    private fun loadDefaults() {
        expenses.addAll(listOf(
            Expense("🍕", "Swiggy Order",     "- ₹349",    "29 May, 01:30 PM", "Food",     false),
            Expense("💼", "Salary Credit",    "+ ₹68,000", "01 May, 09:00 AM", "Income",   true),
            Expense("⚡", "Electricity Bill", "- ₹1,240",  "30 Apr, 11:00 AM", "Bills",    false),
            Expense("🛍️", "Amazon Shopping",  "- ₹2,100",  "28 Apr, 03:00 PM", "Shopping", false)
        ))
        saveExpensesToPrefs()
    }

    fun updateProfile(name: String, balance: Int, income: Int, budget: Int) {
        userName = name; totalBalance = balance
        monthlyIncome = income; monthlyBudget = budget
        prefs.edit()
            .putString("user_name",     name)
            .putInt("total_balance",    balance)
            .putInt("monthly_income",   income)
            .putInt("monthly_budget",   budget)
            .apply()
    }

    fun addExpense(title: String, amount: String, category: String, note: String) {
        val amt = amount.toIntOrNull() ?: 0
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

    // new — add income/money
    fun addIncome(title: String, amount: String) {
        val amt = amount.toIntOrNull() ?: 0
        totalBalance  += amt
        monthlyIncome += amt
        prefs.edit()
            .putInt("total_balance",   totalBalance)
            .putInt("monthly_income",  monthlyIncome)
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