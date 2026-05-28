package com.example.expensetracker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

val Purple = Color(0xFF6650A4)

fun getGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good morning,"
        hour < 17 -> "Good afternoon,"
        else      -> "Good evening,"
    }
}

@Composable
fun HomeScreen(
    viewModel: ExpenseViewModel,
    onAddClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    Box(modifier = Modifier.fillMaxSize()) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
        ) {
            HeaderSection(
                viewModel = viewModel,
                onProfileClick = onProfileClick
            )
            Spacer(modifier = Modifier.height(12.dp))
            BalanceCards(viewModel = viewModel)
            Spacer(modifier = Modifier.height(12.dp))
            BudgetProgressSection(viewModel = viewModel)
            Spacer(modifier = Modifier.height(16.dp))
            RecentTransactions(
                expenses = viewModel.expenses,
                onDelete = { expense -> viewModel.deleteExpense(expense) }
            )
        }

        FloatingActionButton(
            onClick = onAddClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = Purple
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Expense",
                tint = Color.White
            )
        }
    }
}

@Composable
fun HeaderSection(
    viewModel: ExpenseViewModel,
    onProfileClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Purple)
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = getGreeting(),
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 13.sp
                    )
                    Text(
                        text = "${viewModel.userName} 👋",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = Color.White,
                    modifier = Modifier
                        .size(28.dp)
                        .clickable { onProfileClick() }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Total Balance",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 13.sp
            )
            Text(
                text = "₹${viewModel.totalBalance}",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun BalanceCards(viewModel: ExpenseViewModel) {

    val totalExpenses = viewModel.expenses
        .filter { !it.isCredit }
        .sumOf { expense ->
            expense.amount
                .replace("- ₹", "")
                .replace(",", "")
                .toIntOrNull() ?: 0
        }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(text = "Income", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "₹${viewModel.monthlyIncome}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CAF50)
                )
            }
        }
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(text = "Expenses", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "₹$totalExpenses",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF44336)
                )
            }
        }
    }
}

@Composable
fun BudgetProgressSection(viewModel: ExpenseViewModel) {

    val totalExpenses = viewModel.expenses
        .filter { !it.isCredit }
        .sumOf { expense ->
            expense.amount
                .replace("- ₹", "")
                .replace(",", "")
                .toIntOrNull() ?: 0
        }

    val budget    = viewModel.monthlyBudget
    val progress  = (totalExpenses.toFloat() / budget.toFloat()).coerceIn(0f, 1f)
    val remaining = (budget - totalExpenses).coerceAtLeast(0)
    val percent   = (progress * 100).toInt()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Monthly Budget", fontSize = 13.sp, color = Color.Gray)
                Text(
                    text = "₹$totalExpenses / ₹$budget",
                    fontSize = 13.sp,
                    color = Purple,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = if (percent >= 90) Color.Red else Purple,
                trackColor = Color(0xFFEEEEEE)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$percent% used · ₹$remaining remaining",
                fontSize = 11.sp,
                color = if (percent >= 90) Color.Red else Color.Gray
            )
        }
    }
}

@Composable
fun RecentTransactions(
    expenses: List<Expense>,
    onDelete: (Expense) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = "Recent Transactions",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))
        expenses.forEach { expense ->
            TransactionItem(
                emoji    = expense.emoji,
                title    = expense.title,
                date     = expense.date,
                amount   = expense.amount,
                isCredit = expense.isCredit,
                onDelete = { onDelete(expense) }
            )
        }
    }
}

@Composable
fun TransactionItem(
    emoji: String,
    title: String,
    date: String,
    amount: String,
    isCredit: Boolean,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(text = emoji, fontSize = 22.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text(text = date, fontSize = 11.sp, color = Color.Gray)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = amount,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isCredit) Color(0xFF4CAF50) else Color(0xFFF44336)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "🗑️",
                    fontSize = 16.sp,
                    modifier = Modifier.clickable { onDelete() }
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
}